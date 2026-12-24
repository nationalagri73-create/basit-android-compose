package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ConnectedSpeechRule
import com.example.data.NeuromarketingCurriculum
import com.example.data.NutqLanguage
import com.example.data.local.NutqDatabase
import com.example.data.repository.NutqRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NutqRoomRepositoryTest {

    private lateinit var database: NutqDatabase
    private lateinit var repository: NutqRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NutqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = NutqRepository(
            topicDao = database.topicDao(),
            termDao = database.studyTermDao(),
            prefsDao = database.voicePreferencesDao(),
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun ensureSeeded_populatesAll28NeuromarketingTermsAndThreeTopicsIdempotently() = runTest {
        repository.ensureSeeded()
        repository.ensureSeeded()

        val topics = repository.topicsWithStats.first()
        val terms = repository.allTerms.first()
        val neuroTerms = terms.filter { it.topicId == NeuromarketingCurriculum.TOPIC_NEUROMARKETING }

        assertEquals(3, topics.size)
        assertEquals(28, neuroTerms.size)
        assertEquals(NeuromarketingCurriculum.allSeededTerms.size, terms.size)
        assertTrue(neuroTerms.all { it.english.phoneticAr.isNotBlank() && it.spanish.phoneticAr.isNotBlank() && it.urdu.phoneticAr.isNotBlank() })
    }

    @Test
    fun customTopicAndTermCreationAndMasteryTogglePersist() = runTest {
        repository.ensureSeeded()
        val newTopicId = repository.createCustomTopic("التفاوض السريع", "مصطلحات مخصصة")
        repository.addCustomTerm(
            topicId = newTopicId,
            meaningAr = "عرض لا يرفض",
            rule = ConnectedSpeechRule.LINKING,
            enTerm = "Make an offer",
            enPhoneticAr = "ميكان أوفر",
            esTerm = "Hacer una oferta",
            esPhoneticAr = "أثيرونا أوفيرتا",
            urTerm = "پیشکش کرنا",
            urPhoneticAr = "پيشْكَش كَرنا",
        )

        val customTerms = repository.allTerms.first().filter { it.topicId == newTopicId }
        assertEquals(1, customTerms.size)
        repository.toggleMastered(customTerms.first().id, true)
        val updated = repository.allTerms.first().first { it.id == customTerms.first().id }
        assertTrue(updated.isMastered)
    }

    @Test
    fun languageSelectionAndVoiceTuningPersistInRoom() = runTest {
        repository.ensureSeeded()
        repository.selectLanguage(NutqLanguage.SPANISH)
        repository.updateVoiceTuning(pitch = 1.22f, fastRate = 1.12f, slowRate = 0.68f)

        val prefs = repository.voicePreferences.first()
        assertEquals(NutqLanguage.SPANISH.name, prefs.selectedLanguage)
        assertEquals(1.22f, prefs.pitch, 0.01f)
        assertEquals(1.12f, prefs.fastRate, 0.01f)
    }
}
