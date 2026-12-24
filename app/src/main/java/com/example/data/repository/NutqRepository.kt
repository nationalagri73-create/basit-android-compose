package com.example.data.repository

import com.example.data.ConnectedSpeechRule
import com.example.data.NeuromarketingCurriculum
import com.example.data.NutqLanguage
import com.example.data.StudyTerm
import com.example.data.StudyTopic
import com.example.data.local.StudyTermDao
import com.example.data.local.StudyTermEntity
import com.example.data.local.TopicDao
import com.example.data.local.TopicEntity
import com.example.data.local.VoicePreferencesDao
import com.example.data.local.VoicePreferencesEntity
import com.example.data.local.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class NutqRepository(
    private val topicDao: TopicDao,
    private val termDao: StudyTermDao,
    private val prefsDao: VoicePreferencesDao,
) {
    val allTerms: Flow<List<StudyTerm>> =
        termDao.observeAllTerms().map { rows -> rows.map { it.toDomain() } }

    val topicsWithStats: Flow<List<StudyTopic>> =
        combine(
            topicDao.observeAllTopics(),
            termDao.observeAllTerms(),
        ) { topicRows, termRows ->
            val grouped = termRows.groupBy { it.topicId }
            topicRows.map { topic ->
                val topicTerms = grouped[topic.id].orEmpty()
                topic.toDomain(
                    termCount = topicTerms.size,
                    masteredCount = topicTerms.count { it.isMastered },
                )
            }
        }

    val voicePreferences: Flow<VoicePreferencesEntity> =
        prefsDao.observePreferences().map { it ?: VoicePreferencesEntity() }

    suspend fun ensureSeeded() {
        if (topicDao.countTopicsOnce() == 0) {
            val defaultTopics = NeuromarketingCurriculum.defaultTopics.mapIndexed { idx, topic ->
                TopicEntity(
                    id = topic.id,
                    titleAr = topic.titleAr,
                    subtitleAr = topic.subtitleAr,
                    iconKey = topic.iconKey,
                    isSelected = topic.isSelected,
                    isCustom = topic.isCustom,
                    sortOrder = idx,
                )
            }
            topicDao.insertTopicsIgnore(defaultTopics)
        }

        if (termDao.countTermsOnce() == 0) {
            val defaultTerms = NeuromarketingCurriculum.allSeededTerms.map { item ->
                StudyTermEntity(
                    seedKey = "seed_${item.topicId}_${item.id}",
                    topicId = item.topicId,
                    sectionIndex = item.sectionIndex,
                    sectionTitleAr = item.sectionTitleAr,
                    colloquialMeaningAr = item.colloquialMeaningAr,
                    ruleName = item.rule.name,
                    enTerm = item.english.nativeTerm,
                    enPhoneticAr = item.english.phoneticAr,
                    enConnectedPhrase = item.english.connectedPhrase,
                    enConnectedPhoneticAr = item.english.connectedPhoneticAr,
                    enTipAr = item.english.speechTipAr,
                    esTerm = item.spanish.nativeTerm,
                    esPhoneticAr = item.spanish.phoneticAr,
                    esConnectedPhrase = item.spanish.connectedPhrase,
                    esConnectedPhoneticAr = item.spanish.connectedPhoneticAr,
                    esTipAr = item.spanish.speechTipAr,
                    urTerm = item.urdu.nativeTerm,
                    urPhoneticAr = item.urdu.phoneticAr,
                    urConnectedPhrase = item.urdu.connectedPhrase,
                    urConnectedPhoneticAr = item.urdu.connectedPhoneticAr,
                    urTipAr = item.urdu.speechTipAr,
                )
            }
            termDao.insertTermsIgnore(defaultTerms)
        }

        if (prefsDao.getPreferencesOnce() == null) {
            prefsDao.upsertPreferences(VoicePreferencesEntity())
        }
    }

    suspend fun setActiveTopic(topicId: String) {
        topicDao.setTopicSelected(topicId, true)
        val current = prefsDao.getPreferencesOnce() ?: VoicePreferencesEntity()
        prefsDao.upsertPreferences(current.copy(activeTopicId = topicId))
    }

    suspend fun toggleTopicSelected(topicId: String, selected: Boolean) {
        topicDao.setTopicSelected(topicId, selected)
    }

    suspend fun selectLanguage(language: NutqLanguage) {
        val current = prefsDao.getPreferencesOnce() ?: VoicePreferencesEntity()
        prefsDao.upsertPreferences(current.copy(selectedLanguage = language.name))
    }

    suspend fun setShowAllThreeLanguages(showAll: Boolean) {
        val current = prefsDao.getPreferencesOnce() ?: VoicePreferencesEntity()
        prefsDao.upsertPreferences(current.copy(showAllThreeLanguages = showAll))
    }

    suspend fun updateVoiceTuning(pitch: Float, fastRate: Float, slowRate: Float) {
        val current = prefsDao.getPreferencesOnce() ?: VoicePreferencesEntity()
        prefsDao.upsertPreferences(
            current.copy(
                pitch = pitch.coerceIn(0.95f, 1.35f),
                fastRate = fastRate.coerceIn(0.85f, 1.30f),
                slowRate = slowRate.coerceIn(0.55f, 0.90f),
            ),
        )
    }

    suspend fun toggleMastered(termId: Long, mastered: Boolean) {
        termDao.setMastered(termId, mastered)
    }

    suspend fun toggleBookmarked(termId: Long, bookmarked: Boolean) {
        termDao.setBookmarked(termId, bookmarked)
    }

    suspend fun createCustomTopic(titleAr: String, subtitleAr: String): String {
        val cleanTitle = titleAr.trim()
        val id = "custom_topic_${UUID.randomUUID().toString().take(8)}"
        topicDao.upsertTopic(
            TopicEntity(
                id = id,
                titleAr = cleanTitle,
                subtitleAr = subtitleAr.trim().ifEmpty { "موضوع مخصص بالنقحرة الصوتية والكلام المتصل" },
                iconKey = "custom",
                isSelected = true,
                isCustom = true,
                sortOrder = 100,
            ),
        )
        setActiveTopic(id)
        return id
    }

    suspend fun addCustomTerm(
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
        val key = "user_${UUID.randomUUID()}"
        val cleanEn = enTerm.trim()
        val cleanEnAr = enPhoneticAr.trim()
        val cleanEs = esTerm.trim().ifEmpty { cleanEn }
        val cleanEsAr = esPhoneticAr.trim().ifEmpty { cleanEnAr }
        val cleanUr = urTerm.trim().ifEmpty { cleanEn }
        val cleanUrAr = urPhoneticAr.trim().ifEmpty { cleanEnAr }

        termDao.insertTerm(
            StudyTermEntity(
                seedKey = key,
                topicId = topicId,
                sectionIndex = 1,
                sectionTitleAr = "مصطلحاتك المضافة",
                colloquialMeaningAr = meaningAr.trim(),
                ruleName = rule.name,
                enTerm = cleanEn,
                enPhoneticAr = cleanEnAr,
                enConnectedPhrase = cleanEn,
                enConnectedPhoneticAr = cleanEnAr,
                enTipAr = rule.shortHintAr,
                esTerm = cleanEs,
                esPhoneticAr = cleanEsAr,
                esConnectedPhrase = cleanEs,
                esConnectedPhoneticAr = cleanEsAr,
                esTipAr = rule.shortHintAr,
                urTerm = cleanUr,
                urPhoneticAr = cleanUrAr,
                urConnectedPhrase = cleanUr,
                urConnectedPhoneticAr = cleanUrAr,
                urTipAr = rule.shortHintAr,
            ),
        )
    }

    suspend fun deleteCustomTerm(termId: Long) {
        termDao.deleteTermById(termId)
    }
}
