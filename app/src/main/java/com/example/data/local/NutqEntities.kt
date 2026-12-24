package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.ConnectedSpeechRule
import com.example.data.LanguagePhrase
import com.example.data.NutqLanguage
import com.example.data.StudyTerm
import com.example.data.StudyTopic
import com.example.data.VoiceSettingsState

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "title_ar")
    val titleAr: String,
    @ColumnInfo(name = "subtitle_ar")
    val subtitleAr: String,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "is_selected")
    val isSelected: Boolean = true,
    @ColumnInfo(name = "is_custom")
    val isCustom: Boolean = false,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,
)

@Entity(
    tableName = "study_terms",
    indices = [
        Index(value = ["topic_id"]),
        Index(value = ["seed_key"], unique = true),
    ],
)
data class StudyTermEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "seed_key")
    val seedKey: String,
    @ColumnInfo(name = "topic_id")
    val topicId: String,
    @ColumnInfo(name = "section_index")
    val sectionIndex: Int,
    @ColumnInfo(name = "section_title_ar")
    val sectionTitleAr: String,
    @ColumnInfo(name = "colloquial_meaning_ar")
    val colloquialMeaningAr: String,
    @ColumnInfo(name = "rule_name")
    val ruleName: String,
    // English
    @ColumnInfo(name = "en_term")
    val enTerm: String,
    @ColumnInfo(name = "en_phonetic_ar")
    val enPhoneticAr: String,
    @ColumnInfo(name = "en_connected_phrase")
    val enConnectedPhrase: String,
    @ColumnInfo(name = "en_connected_phonetic_ar")
    val enConnectedPhoneticAr: String,
    @ColumnInfo(name = "en_tip_ar")
    val enTipAr: String,
    // Spanish
    @ColumnInfo(name = "es_term")
    val esTerm: String,
    @ColumnInfo(name = "es_phonetic_ar")
    val esPhoneticAr: String,
    @ColumnInfo(name = "es_connected_phrase")
    val esConnectedPhrase: String,
    @ColumnInfo(name = "es_connected_phonetic_ar")
    val esConnectedPhoneticAr: String,
    @ColumnInfo(name = "es_tip_ar")
    val esTipAr: String,
    // Urdu
    @ColumnInfo(name = "ur_term")
    val urTerm: String,
    @ColumnInfo(name = "ur_phonetic_ar")
    val urPhoneticAr: String,
    @ColumnInfo(name = "ur_connected_phrase")
    val urConnectedPhrase: String,
    @ColumnInfo(name = "ur_connected_phonetic_ar")
    val urConnectedPhoneticAr: String,
    @ColumnInfo(name = "ur_tip_ar")
    val urTipAr: String,
    // Progress
    @ColumnInfo(name = "is_mastered")
    val isMastered: Boolean = false,
    @ColumnInfo(name = "is_bookmarked")
    val isBookmarked: Boolean = false,
)

@Entity(tableName = "voice_preferences")
data class VoicePreferencesEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    @ColumnInfo(name = "pitch")
    val pitch: Float = 1.14f,
    @ColumnInfo(name = "fast_rate")
    val fastRate: Float = 1.06f,
    @ColumnInfo(name = "slow_rate")
    val slowRate: Float = 0.72f,
    @ColumnInfo(name = "selected_language")
    val selectedLanguage: String = NutqLanguage.ENGLISH.name,
    @ColumnInfo(name = "active_topic_id")
    val activeTopicId: String = "topic_neuromarketing",
    @ColumnInfo(name = "show_all_three_languages")
    val showAllThreeLanguages: Boolean = false,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

fun TopicEntity.toDomain(termCount: Int = 0, masteredCount: Int = 0): StudyTopic = StudyTopic(
    id = id,
    titleAr = titleAr,
    subtitleAr = subtitleAr,
    iconKey = iconKey,
    isSelected = isSelected,
    isCustom = isCustom,
    termCount = termCount,
    masteredCount = masteredCount,
)

fun StudyTermEntity.toDomain(): StudyTerm {
    val parsedRule = runCatching { ConnectedSpeechRule.valueOf(ruleName) }
        .getOrDefault(ConnectedSpeechRule.TRANSLITERATION)
    return StudyTerm(
        id = id,
        topicId = topicId,
        sectionIndex = sectionIndex,
        sectionTitleAr = sectionTitleAr,
        colloquialMeaningAr = colloquialMeaningAr,
        rule = parsedRule,
        english = LanguagePhrase(
            language = NutqLanguage.ENGLISH,
            nativeTerm = enTerm,
            phoneticAr = enPhoneticAr,
            connectedPhrase = enConnectedPhrase,
            connectedPhoneticAr = enConnectedPhoneticAr,
            speechTipAr = enTipAr,
        ),
        spanish = LanguagePhrase(
            language = NutqLanguage.SPANISH,
            nativeTerm = esTerm,
            phoneticAr = esPhoneticAr,
            connectedPhrase = esConnectedPhrase,
            connectedPhoneticAr = esConnectedPhoneticAr,
            speechTipAr = esTipAr,
        ),
        urdu = LanguagePhrase(
            language = NutqLanguage.URDU,
            nativeTerm = urTerm,
            phoneticAr = urPhoneticAr,
            connectedPhrase = urConnectedPhrase,
            connectedPhoneticAr = urConnectedPhoneticAr,
            speechTipAr = urTipAr,
        ),
        isMastered = isMastered,
        isBookmarked = isBookmarked,
    )
}

fun VoicePreferencesEntity.toDomain(): VoiceSettingsState {
    val lang = runCatching { NutqLanguage.valueOf(selectedLanguage) }
        .getOrDefault(NutqLanguage.ENGLISH)
    return VoiceSettingsState(
        pitch = pitch.coerceIn(0.95f, 1.35f),
        fastRate = fastRate.coerceIn(0.85f, 1.30f),
        slowRate = slowRate.coerceIn(0.55f, 0.90f),
        selectedLanguage = lang,
        showAllThreeLanguages = showAllThreeLanguages,
    )
}
