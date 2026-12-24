package com.example.ui

import android.app.Application
import android.media.AudioManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ConnectedSpeechRule
import com.example.data.NeuromarketingCurriculum
import com.example.data.NutqLanguage
import com.example.data.StudyTerm
import com.example.data.StudyTopic
import com.example.data.VoiceSettingsState
import com.example.data.local.NutqDatabase
import com.example.data.local.toDomain
import com.example.data.repository.NutqRepository
import com.example.speech.LanguageVoiceInfo
import com.example.speech.NutqSpeechEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuizQuestionUi(
    val targetTerm: StudyTerm,
    val options: List<StudyTerm>,
    val selectedOptionId: Long? = null,
    val isCorrect: Boolean? = null,
)

data class QuizSessionUi(
    val currentQuestion: QuizQuestionUi? = null,
    val score: Int = 0,
    val answeredCount: Int = 0,
    val streak: Int = 0,
)

data class NutqUiState(
    val topics: List<StudyTopic> = NeuromarketingCurriculum.defaultTopics,
    val activeTopic: StudyTopic? = NeuromarketingCurriculum.defaultTopics.firstOrNull(),
    val allTerms: List<StudyTerm> = NeuromarketingCurriculum.allSeededTerms,
    val activeTopicTerms: List<StudyTerm> = NeuromarketingCurriculum.allSeededTerms.filter {
        it.topicId == NeuromarketingCurriculum.TOPIC_NEUROMARKETING
    },
    val voiceSettings: VoiceSettingsState = VoiceSettingsState(),
    val activeUtteranceId: String? = null,
    val isTtsReady: Boolean = false,
    val voiceStatusByLang: Map<NutqLanguage, LanguageVoiceInfo> = emptyMap(),
    val quiz: QuizSessionUi = QuizSessionUi(),
    val toastMessage: String? = null,
)

class NutqMainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NutqDatabase.getInstance(application)
    private val repository = NutqRepository(
        topicDao = database.topicDao(),
        termDao = database.studyTermDao(),
        prefsDao = database.voicePreferencesDao(),
    )
    private val speechEngine = NutqSpeechEngine(application)
    private val audioManager = application.getSystemService(AudioManager::class.java)

    private val quizFlow = MutableStateFlow(buildInitialQuizSession())
    private val toastFlow = MutableStateFlow<String?>(null)

    private val baseDataFlow = combine(
        repository.topicsWithStats,
        repository.allTerms,
        repository.voicePreferences,
    ) { topics, terms, prefs ->
        Triple(topics, terms, prefs)
    }.distinctUntilChanged()

    private val speechStateFlow = combine(
        speechEngine.activeUtteranceId,
        speechEngine.isEngineReady,
        speechEngine.voiceStatusByLang,
    ) { utteranceId, ready, statusMap ->
        Triple(utteranceId, ready, statusMap)
    }.distinctUntilChanged()

    val uiState: StateFlow<NutqUiState> = combine(
        baseDataFlow,
        speechStateFlow,
        quizFlow,
        toastFlow,
    ) { (dbTopics, dbTerms, prefs), (utteranceId, ttsReady, statusMap), quiz, toast ->
        // Keep immediate curriculum visible seamlessly until Room finishes initial seed write
        val topics = dbTopics.ifEmpty { NeuromarketingCurriculum.defaultTopics }
        val terms = dbTerms.ifEmpty { NeuromarketingCurriculum.allSeededTerms }

        val activeTopic = topics.firstOrNull { it.id == prefs.activeTopicId }
            ?: topics.firstOrNull { it.isSelected }
            ?: topics.firstOrNull()
        val activeTerms = if (activeTopic != null) {
            terms.filter { it.topicId == activeTopic.id }
        } else {
            terms
        }

        NutqUiState(
            topics = topics,
            activeTopic = activeTopic,
            allTerms = terms,
            activeTopicTerms = activeTerms,
            voiceSettings = prefs.toDomain(),
            activeUtteranceId = utteranceId,
            isTtsReady = ttsReady,
            voiceStatusByLang = statusMap,
            quiz = quiz,
            toastMessage = toast,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NutqUiState(quiz = buildInitialQuizSession()),
    )

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.ensureSeeded()
            }
        }
        viewModelScope.launch {
            speechEngine.diagnosticMessage.collect { msg ->
                if (!msg.isNullOrBlank()) {
                    toastFlow.value = msg
                    speechEngine.clearDiagnostic()
                }
            }
        }
    }

    private fun buildInitialQuizSession(): QuizSessionUi {
        val pool = NeuromarketingCurriculum.neuromarketingTerms
        if (pool.size < 2) return QuizSessionUi()
        val target = pool.first()
        val options = (listOf(target) + pool.drop(1).take(3)).shuffled()
        return QuizSessionUi(
            currentQuestion = QuizQuestionUi(
                targetTerm = target,
                options = options,
            ),
        )
    }

    fun getMediaVolumePercent(): Int {
        val max = runCatching { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15 }.getOrDefault(15)
        val cur = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: max }.getOrDefault(max)
        return if (max <= 0) 100 else ((cur * 100f) / max).toInt().coerceIn(0, 100)
    }

    fun selectLanguage(language: NutqLanguage) {
        viewModelScope.launch {
            repository.selectLanguage(language)
        }
    }

    fun setShowAllThreeLanguages(showAll: Boolean) {
        viewModelScope.launch {
            repository.setShowAllThreeLanguages(showAll)
        }
    }

    fun setActiveTopic(topicId: String) {
        viewModelScope.launch {
            repository.setActiveTopic(topicId)
            toastFlow.value = "تم تفعيل الموضوع بنجاح"
            val updatedTerms = uiState.value.allTerms.filter { it.topicId == topicId }
            generateNextQuizQuestion(explicitPool = updatedTerms)
        }
    }

    fun createCustomTopic(titleAr: String, subtitleAr: String) {
        if (titleAr.isBlank()) return
        viewModelScope.launch {
            val newId = repository.createCustomTopic(titleAr, subtitleAr)
            toastFlow.value = "تمت إضافة الموضوع وتفعيله"
            generateNextQuizQuestion(explicitPool = uiState.value.allTerms.filter { it.topicId == newId })
        }
    }

    fun addCustomTerm(
        topicId: String,
        meaningAr: String,
        rule: ConnectedSpeechRule,
        enTerm: String,
        enPhoneticAr: String,
        esTerm: String,
        esPhoneticAr: String,
        urTerm: String,
        urPhoneticAr: String,
    ) {
        if (enTerm.isBlank() || enPhoneticAr.isBlank() || meaningAr.isBlank()) return
        viewModelScope.launch {
            repository.addCustomTerm(
                topicId = topicId,
                meaningAr = meaningAr,
                rule = rule,
                enTerm = enTerm,
                enPhoneticAr = enPhoneticAr,
                esTerm = esTerm,
                esPhoneticAr = esPhoneticAr,
                urTerm = urTerm,
                urPhoneticAr = urPhoneticAr,
            )
            toastFlow.value = "تم حفظ المصطلح باللغات الثلاث"
            generateNextQuizQuestion()
        }
    }

    fun toggleMastered(term: StudyTerm) {
        viewModelScope.launch {
            repository.toggleMastered(term.id, !term.isMastered)
        }
    }

    fun toggleBookmarked(term: StudyTerm) {
        viewModelScope.launch {
            repository.toggleBookmarked(term.id, !term.isBookmarked)
        }
    }

    fun speak(
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean = false,
    ) {
        if (uiState.value.activeUtteranceId == utteranceKey) {
            speechEngine.stop()
            return
        }
        val settings = uiState.value.voiceSettings
        val rate = if (slowMode) settings.slowRate else settings.fastRate
        speechEngine.speak(
            utteranceKey = utteranceKey,
            rawText = text,
            phoneticFallbackAr = phoneticFallbackAr,
            language = language,
            pitch = settings.pitch,
            speechRate = rate,
        )
    }

    fun speakLanguagePhraseCheck(language: NutqLanguage) {
        val (phrase, phoneticAr) = when (language) {
            NutqLanguage.ENGLISH -> "Neuromarketing. Check it out, I'm gonna grab a cup of tea." to "نيورو ماركتنج، تْشِكِتاوت، آيم جانا جراب أ كَبَ-تِي"
            NutqLanguage.SPANISH -> "Neuromárketing. Miedo a perderse algo." to "نيورو ماركيتينج، مييدوَا بيرديرسالْجو"
            NutqLanguage.URDU -> "نیورو مارکیٹنگ، فوری عمل کی دعوت دیں۔" to "نيورو ماركيتِنج، فَوْرى عَمَل كى دَعْوَت دين"
        }
        speak(
            utteranceKey = "voice_studio_${language.code}",
            text = phrase,
            phoneticFallbackAr = phoneticAr,
            language = language,
            slowMode = false,
        )
    }

    fun refreshTtsVoices() {
        speechEngine.refreshVoices()
        toastFlow.value = "تم تحديث حالة حزم الصوت"
    }

    fun stopSpeaking() {
        speechEngine.stop()
    }

    fun updateVoiceTuning(pitch: Float, fastRate: Float, slowRate: Float) {
        viewModelScope.launch {
            repository.updateVoiceTuning(pitch, fastRate, slowRate)
        }
    }

    fun openTtsInstaller() {
        speechEngine.openInstallTtsDataScreen()
    }

    fun generateNextQuizQuestion(explicitPool: List<StudyTerm>? = null) {
        val state = uiState.value
        val pool = (explicitPool ?: state.activeTopicTerms).ifEmpty {
            state.allTerms.ifEmpty { NeuromarketingCurriculum.allSeededTerms }
        }
        if (pool.size < 2) {
            quizFlow.value = quizFlow.value.copy(currentQuestion = null)
            return
        }
        val previousId = quizFlow.value.currentQuestion?.targetTerm?.id
        val candidateTargets = pool.filter { it.id != previousId }.ifEmpty { pool }
        val target = candidateTargets.random()
        val distractors = pool.filter { it.id != target.id }.shuffled().take(3)
        val options = (listOf(target) + distractors).shuffled()

        quizFlow.value = quizFlow.value.copy(
            currentQuestion = QuizQuestionUi(
                targetTerm = target,
                options = options,
            ),
        )
    }

    fun submitQuizAnswer(selectedTermId: Long) {
        val current = quizFlow.value.currentQuestion ?: return
        if (current.selectedOptionId != null) return

        val correct = selectedTermId == current.targetTerm.id
        val oldQuiz = quizFlow.value
        quizFlow.value = oldQuiz.copy(
            currentQuestion = current.copy(
                selectedOptionId = selectedTermId,
                isCorrect = correct,
            ),
            score = if (correct) oldQuiz.score + 1 else oldQuiz.score,
            answeredCount = oldQuiz.answeredCount + 1,
            streak = if (correct) oldQuiz.streak + 1 else 0,
        )

        if (correct && !current.targetTerm.isMastered) {
            viewModelScope.launch {
                repository.toggleMastered(current.targetTerm.id, true)
            }
        }
    }

    fun clearToast() {
        toastFlow.value = null
    }

    override fun onCleared() {
        speechEngine.shutdown()
        super.onCleared()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                NutqMainViewModel(app)
            }
        }
    }
}
