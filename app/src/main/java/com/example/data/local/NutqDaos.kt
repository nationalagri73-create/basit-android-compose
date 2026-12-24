package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics ORDER BY sort_order ASC, title_ar ASC")
    fun observeAllTopics(): Flow<List<TopicEntity>>

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun countTopicsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTopicsIgnore(topics: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopic(topic: TopicEntity)

    @Query("UPDATE topics SET is_selected = :selected WHERE id = :topicId")
    suspend fun setTopicSelected(topicId: String, selected: Boolean)
}

@Dao
interface StudyTermDao {
    @Query("SELECT * FROM study_terms ORDER BY topic_id ASC, section_index ASC, id ASC")
    fun observeAllTerms(): Flow<List<StudyTermEntity>>

    @Query("SELECT * FROM study_terms WHERE topic_id = :topicId ORDER BY section_index ASC, id ASC")
    fun observeTermsForTopic(topicId: String): Flow<List<StudyTermEntity>>

    @Query("SELECT COUNT(*) FROM study_terms")
    suspend fun countTermsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTermsIgnore(terms: List<StudyTermEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerm(term: StudyTermEntity): Long

    @Query("UPDATE study_terms SET is_mastered = :mastered WHERE id = :termId")
    suspend fun setMastered(termId: Long, mastered: Boolean)

    @Query("UPDATE study_terms SET is_bookmarked = :bookmarked WHERE id = :termId")
    suspend fun setBookmarked(termId: Long, bookmarked: Boolean)

    @Query("DELETE FROM study_terms WHERE id = :termId")
    suspend fun deleteTermById(termId: Long)
}

@Dao
interface VoicePreferencesDao {
    @Query("SELECT * FROM voice_preferences WHERE id = 1 LIMIT 1")
    fun observePreferences(): Flow<VoicePreferencesEntity?>

    @Query("SELECT * FROM voice_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreferencesOnce(): VoicePreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: VoicePreferencesEntity)
}
