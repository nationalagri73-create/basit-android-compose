package com.example.speech

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.NutqLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.Executors

data class LanguageVoiceInfo(
    val language: NutqLanguage,
    val isAvailable: Boolean,
    val voiceDisplayName: String,
    val isFemaleSelected: Boolean,
)

/**
 * Reliable, non-blocking Android TextToSpeech engine tuned for crisp female pronunciation
 * across English, Spanish, and Urdu, with automatic post-init queuing, audio focus routing,
 * multi-engine discovery, and pronounceable fallback so speech never silently drops.
 */
class NutqSpeechEngine(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ttsExecutor = Executors.newSingleThreadExecutor()

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var isInitialized = false

    @Volatile
    private var isShuttingDown = false

    @Volatile
    private var engineRetryIndex = 0

    private val selectedVoices = mutableMapOf<NutqLanguage, Voice?>()

    private data class PendingUtterance(
        val key: String,
        val rawText: String,
        val phoneticFallbackAr: String,
        val language: NutqLanguage,
        val pitch: Float,
        val speechRate: Float,
        val retriedWithoutPinnedVoice: Boolean = false,
    )

    @Volatile
    private var queuedBeforeInit: PendingUtterance? = null

    @Volatile
    private var lastUtterance: PendingUtterance? = null

    private var currentAudioFocusRequest: AudioFocusRequest? = null

    private val watchdogRunnable = Runnable {
        val active = _activeUtteranceId.value
        if (active != null) {
            _activeUtteranceId.value = null
            abandonAudioFocus()
        }
    }

    private val _activeUtteranceId = MutableStateFlow<String?>(null)
    val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

    private val _isEngineReady = MutableStateFlow(false)
    val isEngineReady: StateFlow<Boolean> = _isEngineReady.asStateFlow()

    private val _voiceStatusByLang = MutableStateFlow<Map<NutqLanguage, LanguageVoiceInfo>>(emptyMap())
    val voiceStatusByLang: StateFlow<Map<NutqLanguage, LanguageVoiceInfo>> = _voiceStatusByLang.asStateFlow()

    private val _diagnosticMessage = MutableStateFlow<String?>(null)
    val diagnosticMessage: StateFlow<String?> = _diagnosticMessage.asStateFlow()

    init {
        // Post initialization after initial UI frame so composition stays instant and lag-free
        mainHandler.post {
            if (!isShuttingDown) {
                initEngine(enginePackage = null)
            }
        }
    }

    private fun initEngine(enginePackage: String?) {
        if (isShuttingDown) return
        val listener = TextToSpeech.OnInitListener { status ->
            if (isShuttingDown) return@OnInitListener
            if (status == TextToSpeech.SUCCESS) {
                ttsExecutor.execute {
                    configureEngineOnWorker()
                }
            } else {
                val installedEngines = runCatching { tts?.engines.orEmpty() }
                    .getOrDefault(emptyList())
                    .mapNotNull { it.name }
                    .distinct()
                val candidates = (listOf("com.google.android.tts") + installedEngines)
                    .distinct()
                    .filter { it != enginePackage }

                val nextEngine = candidates.getOrNull(engineRetryIndex)
                if (nextEngine != null) {
                    engineRetryIndex++
                    runCatching { tts?.shutdown() }
                    mainHandler.post { initEngine(nextEngine) }
                } else {
                    isInitialized = false
                    _isEngineReady.value = false
                    queuedBeforeInit = null
                    _activeUtteranceId.value = null
                    _diagnosticMessage.value = "محرك النطق غير مثبّت في النظام — افتح «الصوت» لتثبيت حزمة الصوت."
                }
            }
        }
        tts = runCatching {
            if (enginePackage != null) {
                TextToSpeech(appContext, listener, enginePackage)
            } else {
                TextToSpeech(appContext, listener)
            }
        }.getOrNull()
    }

    private fun configureEngineOnWorker() {
        val engine = tts ?: return
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
        }
        attachListener(engine)
        isInitialized = true
        discoverBestFemaleVoices(engine)
        _isEngineReady.value = true

        // Immediately speak any utterance tapped before TTS finished binding
        val pending = queuedBeforeInit
        if (pending != null) {
            queuedBeforeInit = null
            executeSpeakInternal(pending, forcePlainLocale = false)
        }
    }

    private fun attachListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _activeUtteranceId.value = utteranceId
                    mainHandler.removeCallbacks(watchdogRunnable)
                    mainHandler.postDelayed(watchdogRunnable, 12_000L)
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.removeCallbacks(watchdogRunnable)
                    if (_activeUtteranceId.value == utteranceId) {
                        _activeUtteranceId.value = null
                    }
                    abandonAudioFocus()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    handleUtteranceError(utteranceId, -1)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    handleUtteranceError(utteranceId, errorCode)
                }
            },
        )
    }

    private fun handleUtteranceError(utteranceId: String?, errorCode: Int) {
        mainHandler.removeCallbacks(watchdogRunnable)
        val last = lastUtterance
        if (last != null && last.key == utteranceId && !last.retriedWithoutPinnedVoice) {
            selectedVoices[last.language] = null
            val retry = last.copy(retriedWithoutPinnedVoice = true)
            lastUtterance = retry
            ttsExecutor.execute {
                executeSpeakInternal(retry, forcePlainLocale = true)
            }
            return
        }
        if (_activeUtteranceId.value == utteranceId) {
            _activeUtteranceId.value = null
        }
        abandonAudioFocus()
        val langLabel = last?.language?.labelAr ?: "المختارة"
        _diagnosticMessage.value =
            "تعذر نطق $langLabel (رمز $errorCode) — تأكد من تثبيت حزمة الصوت من زر «الصوت»."
    }

    private fun discoverBestFemaleVoices(engine: TextToSpeech) {
        val allVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
        val statusMap = mutableMapOf<NutqLanguage, LanguageVoiceInfo>()

        NutqLanguage.entries.forEach { lang ->
            val targetLocales = (listOf(lang.bcp47Primary) + lang.bcp47Fallbacks)
                .map { Locale.forLanguageTag(it) }

            val matchingVoices = allVoices.filter { voice ->
                voice.locale.language.equals(targetLocales.first().language, ignoreCase = true)
            }
            val offlineCandidates = matchingVoices.filter { !it.isNetworkConnectionRequired }
            val bestVoice = (offlineCandidates.ifEmpty { matchingVoices })
                .maxByOrNull { scoreFemaleVoice(it, targetLocales) }

            selectedVoices[lang] = bestVoice

            val localeReady = targetLocales.any { loc ->
                val res = runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                res >= TextToSpeech.LANG_AVAILABLE
            }

            val label = bestVoice?.let { v ->
                val clean = v.name.substringAfterLast("-x-").ifBlank { v.name }
                "${v.locale.toLanguageTag()} • $clean"
            } ?: if (localeReady) lang.bcp47Primary else "نطق صوتي بديل متاح"

            statusMap[lang] = LanguageVoiceInfo(
                language = lang,
                isAvailable = localeReady || bestVoice != null,
                voiceDisplayName = label,
                isFemaleSelected = bestVoice?.let { isLikelyFemaleVoice(it) } ?: false,
            )
        }
        _voiceStatusByLang.value = statusMap
    }

    private fun scoreFemaleVoice(voice: Voice, preferredLocales: List<Locale>): Int {
        var score = 0
        val nameLower = voice.name.lowercase()
        val localeTag = voice.locale.toLanguageTag().lowercase()

        preferredLocales.forEachIndexed { index, loc ->
            if (localeTag == loc.toLanguageTag().lowercase()) {
                score += (30 - index * 5)
            }
        }
        if (isLikelyFemaleVoice(voice)) score += 100
        if (isLikelyMaleVoice(voice)) score -= 80
        if (!voice.isNetworkConnectionRequired) score += 40
        if (voice.quality >= Voice.QUALITY_HIGH) score += 15
        if (nameLower.contains("local")) score += 10
        return score
    }

    private fun isLikelyFemaleVoice(voice: Voice): Boolean {
        val nameLower = voice.name.lowercase()
        val featuresMatch = runCatching {
            voice.features.orEmpty().any {
                it.contains("female", ignoreCase = true) || it.contains("gender=female", ignoreCase = true)
            }
        }.getOrDefault(false)
        if (featuresMatch) return true

        val femaleMarkers = listOf(
            "female", "woman", "girl",
            "-sfg", "-tpf", "-iob", "-sfb", "-gba", "-gbc", "-tpd",
            "-eea", "-esf", "-eed", "-esc", "-esa",
            "-urb", "-urc", "-f1", "-f2", "_f_", "female_",
        )
        return femaleMarkers.any { nameLower.contains(it) }
    }

    private fun isLikelyMaleVoice(voice: Voice): Boolean {
        val nameLower = voice.name.lowercase()
        if (nameLower.contains("female")) return false
        val maleMarkers = listOf(
            "male", "man", "-iom", "-iol", "-tpc", "-gbd",
            "-eec", "-esd", "-ura", "-m1", "-m2", "_m_",
        )
        return maleMarkers.any { nameLower.contains(it) }
    }

    fun speak(
        utteranceKey: String,
        rawText: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        pitch: Float,
        speechRate: Float,
    ) {
        val pending = PendingUtterance(
            key = utteranceKey,
            rawText = rawText,
            phoneticFallbackAr = phoneticFallbackAr,
            language = language,
            pitch = pitch,
            speechRate = speechRate,
        )
        lastUtterance = pending
        _activeUtteranceId.value = utteranceKey

        if (!isInitialized || tts == null) {
            queuedBeforeInit = pending
            return
        }

        ttsExecutor.execute {
            val mediaVol = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 1 }.getOrDefault(1)
            if (mediaVol == 0) {
                _diagnosticMessage.value = "صوت الوسائط مكتوم في الجهاز! ارفع الصوت لسماع النطق بوضوح."
            }
            executeSpeakInternal(pending, forcePlainLocale = false)
        }
    }

    private fun executeSpeakInternal(item: PendingUtterance, forcePlainLocale: Boolean) {
        val engine = tts ?: run {
            _activeUtteranceId.value = null
            return
        }

        requestAudioFocus()

        val targetLocales = (listOf(item.language.bcp47Primary) + item.language.bcp47Fallbacks)
            .map { Locale.forLanguageTag(it) }

        var spokenText = normalizeForCrispSpeech(item.rawText, item.language)
        var voiceSetOk = false

        if (!forcePlainLocale) {
            val pinned = selectedVoices[item.language]
            if (pinned != null) {
                val res = runCatching { engine.setVoice(pinned) }.getOrDefault(TextToSpeech.ERROR)
                voiceSetOk = (res == TextToSpeech.SUCCESS)
            }
        }

        if (!voiceSetOk) {
            val availableLoc = targetLocales.firstOrNull { loc ->
                val res = runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                res >= TextToSpeech.LANG_AVAILABLE
            }
            if (availableLoc != null) {
                engine.language = availableLoc
            } else {
                val arLocale = Locale.forLanguageTag("ar")
                val hasArabic = runCatching { engine.isLanguageAvailable(arLocale) }
                    .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
                if (hasArabic && item.phoneticFallbackAr.isNotBlank()) {
                    engine.language = arLocale
                    spokenText = item.phoneticFallbackAr
                } else {
                    // Never feed Arabic/Urdu script to a Latin/English TTS engine (which causes silence):
                    // speak Spanish Latin directly, or transliterate Arabic phonetics to speakable Latin syllables.
                    engine.language = Locale.US
                    if (item.language == NutqLanguage.URDU) {
                        spokenText = transliterateArabicToLatinSpeech(
                            item.phoneticFallbackAr.ifBlank { item.rawText },
                        )
                    }
                }
            }
        }

        engine.setPitch(item.pitch.coerceIn(0.95f, 1.35f))
        engine.setSpeechRate(item.speechRate.coerceIn(0.55f, 1.35f))

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, item.key)
            putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val result = engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, params, item.key)
        if (result == TextToSpeech.ERROR) {
            _activeUtteranceId.value = null
            abandonAudioFocus()
            _diagnosticMessage.value = "تعذر تشغيل الصوت — افتح «الصوت» للتحقق من حزم اللغة."
        } else {
            mainHandler.removeCallbacks(watchdogRunnable)
            mainHandler.postDelayed(watchdogRunnable, 12_000L)
        }
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = currentAudioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                .build()
                .also { currentAudioFocusRequest = it }
            runCatching { am.requestAudioFocus(req) }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
                )
            }
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            currentAudioFocusRequest?.let { req ->
                runCatching { am.abandonAudioFocusRequest(req) }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(null) }
        }
    }

    fun clearDiagnostic() {
        _diagnosticMessage.value = null
    }

    fun stop() {
        queuedBeforeInit = null
        mainHandler.removeCallbacks(watchdogRunnable)
        _activeUtteranceId.value = null
        ttsExecutor.execute {
            runCatching { tts?.stop() }
            abandonAudioFocus()
        }
    }

    fun refreshVoices() {
        ttsExecutor.execute {
            tts?.let { discoverBestFemaleVoices(it) }
        }
    }

    fun openInstallTtsDataScreen() {
        val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun shutdown() {
        isShuttingDown = true
        queuedBeforeInit = null
        mainHandler.removeCallbacks(watchdogRunnable)
        _activeUtteranceId.value = null
        ttsExecutor.execute {
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
            abandonAudioFocus()
            tts = null
            isInitialized = false
        }
        ttsExecutor.shutdown()
    }

    private fun normalizeForCrispSpeech(text: String, language: NutqLanguage): String {
        var cleaned = text.trim()
        if (language == NutqLanguage.ENGLISH) {
            cleaned = cleaned
                .replace("fMRI (Functional MRI)", "F M R I, functional M R I")
                .replace("EEG (Electroencephalogram)", "E E G, electroencephalogram")
                .replace("FOMO (Fear of Missing Out)", "FOMO, fear of missing out")
                .replace("Call to Action (CTA)", "Call to action")
                .replace("fMRI", "F M R I")
                .replace("EEG", "E E G")
                .replace("/", ", ")
                .replace("—", ", ")
        } else {
            cleaned = cleaned
                .replace("->", ", ")
                .replace("—", ", ")
        }
        return cleaned
    }

    private fun transliterateArabicToLatinSpeech(text: String): String {
        val map = mapOf(
            'ا' to "a", 'أ' to "a", 'إ' to "i", 'آ' to "aa", 'ى' to "a",
            'ب' to "b", 'پ' to "p", 'ت' to "t", 'ٹ' to "t", 'ث' to "s",
            'ج' to "j", 'چ' to "ch", 'ح' to "h", 'خ' to "kh", 'د' to "d",
            'ڈ' to "d", 'ذ' to "z", 'ر' to "r", 'ڑ' to "r", 'ز' to "z",
            'ژ' to "zh", 'س' to "s", 'ش' to "sh", 'ص' to "s", 'ض' to "d",
            'ط' to "t", 'ظ' to "z", 'ع' to "a", 'غ' to "gh", 'ف' to "f",
            'ق' to "q", 'ک' to "k", 'ك' to "k", 'گ' to "g", 'ل' to "l",
            'م' to "m", 'ن' to "n", 'ں' to "n", 'ه' to "h", 'ہ' to "h",
            'ھ' to "h", 'ة' to "a", 'و' to "o", 'ؤ' to "o", 'ي' to "ee",
            'ی' to "ee", 'ے' to "e", 'ئ' to "y", 'ء' to "",
            'َ' to "a", 'ُ' to "u", 'ِ' to "i", 'ْ' to "", 'ّ' to "",
            'ً' to "an", 'ٌ' to "un", 'ٍ' to "in", 'ـ' to "",
        )
        val out = StringBuilder()
        for (ch in text) {
            val mapped = map[ch]
            if (mapped != null) {
                out.append(mapped)
            } else {
                out.append(ch)
            }
        }
        return out.toString().replace(Regex("\\s+"), " ").trim()
    }
}
