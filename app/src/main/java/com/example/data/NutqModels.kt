package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NutqColors

enum class NutqLanguage(
    val code: String,
    val labelAr: String,
    val nativeLabel: String,
    val scriptGlyph: String,
    val bcp47Primary: String,
    val bcp47Fallbacks: List<String>,
    val accentColor: Color,
    val containerColor: Color,
    val borderColor: Color,
    val isRtlNative: Boolean,
) {
    ENGLISH(
        code = "EN",
        labelAr = "الإنجليزية",
        nativeLabel = "English",
        scriptGlyph = "Aa",
        bcp47Primary = "en-US",
        bcp47Fallbacks = listOf("en-GB", "en-AU", "en"),
        accentColor = NutqColors.EnglishAccent,
        containerColor = NutqColors.EnglishContainer,
        borderColor = NutqColors.EnglishBorder,
        isRtlNative = false,
    ),
    SPANISH(
        code = "ES",
        labelAr = "الإسبانية",
        nativeLabel = "Español",
        scriptGlyph = "Ññ",
        bcp47Primary = "es-ES",
        bcp47Fallbacks = listOf("es-MX", "es-US", "es"),
        accentColor = NutqColors.SpanishAccent,
        containerColor = NutqColors.SpanishContainer,
        borderColor = NutqColors.SpanishBorder,
        isRtlNative = false,
    ),
    URDU(
        code = "UR",
        labelAr = "الأوردو",
        nativeLabel = "اردو",
        scriptGlyph = "اُ",
        bcp47Primary = "ur-PK",
        bcp47Fallbacks = listOf("ur-IN", "ur"),
        accentColor = NutqColors.UrduAccent,
        containerColor = NutqColors.UrduContainer,
        borderColor = NutqColors.UrduBorder,
        isRtlNative = true,
    ),
}

enum class ConnectedSpeechRule(
    val titleAr: String,
    val englishTitle: String,
    val shortHintAr: String,
    val contentColor: Color,
    val containerColor: Color,
) {
    CONTRACTIONS(
        titleAr = "الدمج والاختصار",
        englishTitle = "Contractions",
        shortHintAr = "دمج كلمتين في صوت واحد سريع مثل: I am -> آيم / Going to -> جانا",
        contentColor = NutqColors.ContractionContent,
        containerColor = NutqColors.ContractionContainer,
    ),
    LINKING(
        titleAr = "الربط الصوتي",
        englishTitle = "Linking",
        shortHintAr = "وصل آخر حرف ساكن بأول متحرك بعدها زي: Check it out -> تْشِكِتاوت",
        contentColor = NutqColors.LinkingContent,
        containerColor = NutqColors.LinkingContainer,
    ),
    ELISION(
        titleAr = "الحذف في النطق",
        englishTitle = "Elision",
        shortHintAr = "إسقاط حرف كامل في الكلام السريع زي: Next door -> نِكس دور",
        contentColor = NutqColors.ElisionContent,
        containerColor = NutqColors.ElisionContainer,
    ),
    REDUCTION(
        titleAr = "التخفيف السريع",
        englishTitle = "Reduction",
        shortHintAr = "نطق الكلمات المساعدة بسرعة وبصوت خافت زي: Cup of tea -> كَبَ-تِي",
        contentColor = NutqColors.ReductionContent,
        containerColor = NutqColors.ReductionContainer,
    ),
    TRANSLITERATION(
        titleAr = "نقحرة صوتية",
        englishTitle = "Phonetic Flow",
        shortHintAr = "كتابة الصوت الحقيقي للكلمة كما ينطقها أهل اللغة بحروف عربية",
        contentColor = NutqColors.IndigoPrimary,
        containerColor = NutqColors.IndigoSoft,
    ),
}

data class LanguagePhrase(
    val language: NutqLanguage,
    val nativeTerm: String,
    val phoneticAr: String,
    val connectedPhrase: String,
    val connectedPhoneticAr: String,
    val speechTipAr: String,
)

data class StudyTopic(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val iconKey: String,
    val isSelected: Boolean,
    val isCustom: Boolean,
    val termCount: Int = 0,
    val masteredCount: Int = 0,
)

data class StudyTerm(
    val id: Long,
    val topicId: String,
    val sectionIndex: Int,
    val sectionTitleAr: String,
    val colloquialMeaningAr: String,
    val rule: ConnectedSpeechRule,
    val english: LanguagePhrase,
    val spanish: LanguagePhrase,
    val urdu: LanguagePhrase,
    val isMastered: Boolean = false,
    val isBookmarked: Boolean = false,
) {
    fun phraseFor(language: NutqLanguage): LanguagePhrase = when (language) {
        NutqLanguage.ENGLISH -> english
        NutqLanguage.SPANISH -> spanish
        NutqLanguage.URDU -> urdu
    }
}

data class ConnectedLabExample(
    val id: String,
    val language: NutqLanguage,
    val rule: ConnectedSpeechRule,
    val slowForm: String,
    val slowPhoneticAr: String,
    val fastConnectedForm: String,
    val fastPhoneticAr: String,
    val meaningAr: String,
    val breakdownNoteAr: String,
)

data class VoiceSettingsState(
    val pitch: Float = 1.14f,
    val fastRate: Float = 1.06f,
    val slowRate: Float = 0.72f,
    val selectedLanguage: NutqLanguage = NutqLanguage.ENGLISH,
    val showAllThreeLanguages: Boolean = false,
)
