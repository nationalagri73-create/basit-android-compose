package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Topic
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Topic
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class NutqDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    LEARN(
        route = "learn",
        labelRes = R.string.nav_learn,
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_learn",
    ),
    SPEECH_LAB(
        route = "speech_lab",
        labelRes = R.string.nav_speech_lab,
        selectedIcon = Icons.Rounded.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        testTag = "nav_speech_lab",
    ),
    TOPICS(
        route = "topics",
        labelRes = R.string.nav_topics,
        selectedIcon = Icons.Rounded.Topic,
        unselectedIcon = Icons.Outlined.Topic,
        testTag = "nav_topics",
    ),
    PRACTICE(
        route = "practice",
        labelRes = R.string.nav_practice,
        selectedIcon = Icons.Rounded.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_practice",
    ),
}

object NutqRoutes {
    const val LEARN = "learn"
    const val SPEECH_LAB = "speech_lab"
    const val TOPICS = "topics"
    const val PRACTICE = "practice"
    const val VOICE_SETTINGS = "voice_settings"
    const val TERM_DETAIL_PATTERN = "term_detail/{termId}"
    const val ARG_TERM_ID = "termId"

    fun termDetail(termId: Long): String = "term_detail/$termId"
}
