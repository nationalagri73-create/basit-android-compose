package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NutqUiNavigationScrollTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun learnScreen_scrollsVerticallyAndHorizontally_andSwitchesLanguages() {
        composeRule.waitForIdle()

        // Horizontal pager card is immediately visible and interactive
        composeRule.onNodeWithTag("learn_horizontal_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("deck_next_btn").performClick()
        composeRule.waitForIdle()

        // Horizontal swipe left/right works smoothly
        composeRule.onNodeWithTag("learn_horizontal_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learn_horizontal_pager").performTouchInput { swipeRight() }
        composeRule.waitForIdle()

        // Language switching between Spanish, Urdu, and English works immediately
        composeRule.onNodeWithTag("select_lang_es").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("select_lang_ur").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("select_lang_en").performClick()
        composeRule.waitForIdle()

        // Vertical scrolling down to term 28 and back up works smoothly
        composeRule.onNodeWithTag("learn_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("term_card_28"))
        composeRule.onNodeWithTag("term_card_28").assertIsDisplayed()

        composeRule.onNodeWithTag("learn_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("learn_horizontal_pager"))
        composeRule.onNodeWithTag("learn_horizontal_pager").assertIsDisplayed()
    }

    @Test
    fun multiDestinationNavigation_visitsAllSixRoutesCleanly() {
        composeRule.waitForIdle()

        // 1. Speech Lab destination
        composeRule.onNodeWithTag("nav_speech_lab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("القواعد الأربع للخطف السريع:").assertIsDisplayed()

        // 2. Topics + Saved horizontal tabs destination
        composeRule.onNodeWithTag("nav_topics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("topics_horizontal_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_saved_terms").performClick()
        composeRule.waitForIdle()

        // 3. Practice destination
        composeRule.onNodeWithTag("nav_practice").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_lazy_list")
            .assertIsDisplayed()
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("quiz_speak_fast"))
        composeRule.onNodeWithTag("quiz_speak_fast").assertIsDisplayed()

        // 4. Voice Settings destination + back button
        composeRule.onNodeWithTag("open_voice_studio_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_settings_list").assertIsDisplayed()
        composeRule.onNodeWithTag("top_back_btn").performClick()
        composeRule.waitForIdle()

        // 5. Return to Learn & open Term Detail destination
        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learn_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("learn_horizontal_pager"))
        composeRule.onNodeWithTag("deck_open_detail_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("term_detail_list")
            .assertIsDisplayed()
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("detail_lang_card_en"))
        composeRule.onNodeWithTag("detail_lang_card_en").assertIsDisplayed()
        composeRule.onNodeWithTag("term_detail_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("detail_next_btn"))
        composeRule.onNodeWithTag("detail_next_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("top_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learn_horizontal_pager").assertIsDisplayed()
    }
}
