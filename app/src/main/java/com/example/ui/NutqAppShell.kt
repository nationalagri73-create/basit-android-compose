package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.NutqBottomNavBar
import com.example.ui.components.NutqTopBar
import com.example.ui.navigation.NutqDestination
import com.example.ui.navigation.NutqRoutes
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.SpeechLabScreen
import com.example.ui.screens.TermDetailScreen
import com.example.ui.screens.TopicsScreen
import com.example.ui.screens.VoiceSettingsScreen
import com.example.ui.theme.NutqColors

@Composable
fun NutqAppShell(
    viewModel: NutqMainViewModel = viewModel(factory = NutqMainViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val message = state.toastMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearToast()
        }
    }

    val isTopLevelRoute = currentRoute == null ||
        NutqDestination.entries.any { it.route == currentRoute }

    val subTitleOverride = when {
        currentRoute == NutqRoutes.VOICE_SETTINGS -> "استوديو وإعدادات الصوت"
        currentRoute?.startsWith("term_detail") == true -> "تفاصيل المصطلح (3 لغات)"
        else -> null
    }

    Scaffold(
        containerColor = NutqColors.StudioIvory,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            NutqTopBar(
                activeTopicTitle = state.activeTopic?.titleAr,
                isSpeaking = state.activeUtteranceId != null,
                showBackButton = !isTopLevelRoute,
                subTitleOverride = subTitleOverride,
                onBack = { navController.popBackStack() },
                onOpenVoiceStudio = {
                    if (currentRoute != NutqRoutes.VOICE_SETTINGS) {
                        navController.navigate(NutqRoutes.VOICE_SETTINGS) {
                            launchSingleTop = true
                        }
                    }
                },
                onStopSpeech = { viewModel.stopSpeaking() },
            )
        },
        bottomBar = {
            if (isTopLevelRoute) {
                NutqBottomNavBar(
                    currentRoute = currentRoute ?: NutqRoutes.LEARN,
                    onNavigate = { dest ->
                        navController.navigate(dest.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentModifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)

            NavHost(
                navController = navController,
                startDestination = NutqRoutes.LEARN,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                modifier = contentModifier,
            ) {
                composable(NutqRoutes.LEARN) {
                    LearnScreen(
                        activeTopic = state.activeTopic,
                        terms = state.activeTopicTerms,
                        selectedLanguage = state.voiceSettings.selectedLanguage,
                        showAllThreeLanguages = state.voiceSettings.showAllThreeLanguages,
                        activeUtteranceId = state.activeUtteranceId,
                        voiceStatus = state.voiceStatusByLang,
                        onSelectLanguage = viewModel::selectLanguage,
                        onToggleShowAllThree = viewModel::setShowAllThreeLanguages,
                        onSpeak = viewModel::speak,
                        onToggleMastered = viewModel::toggleMastered,
                        onToggleBookmarked = viewModel::toggleBookmarked,
                        onOpenTopicsTab = {
                            navController.navigate(NutqRoutes.TOPICS) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenTermDetail = { termId ->
                            navController.navigate(NutqRoutes.termDetail(termId)) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(NutqRoutes.SPEECH_LAB) {
                    SpeechLabScreen(
                        activeUtteranceId = state.activeUtteranceId,
                        onSpeak = viewModel::speak,
                    )
                }

                composable(NutqRoutes.TOPICS) {
                    TopicsScreen(
                        topics = state.topics,
                        allTerms = state.allTerms,
                        activeTopicId = state.activeTopic?.id,
                        selectedLanguage = state.voiceSettings.selectedLanguage,
                        activeUtteranceId = state.activeUtteranceId,
                        onActivateAndStudy = { topicId ->
                            viewModel.setActiveTopic(topicId)
                            navController.navigate(NutqRoutes.LEARN) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onCreateTopic = viewModel::createCustomTopic,
                        onAddTermToTopic = viewModel::addCustomTerm,
                        onSpeak = viewModel::speak,
                        onOpenTermDetail = { termId ->
                            navController.navigate(NutqRoutes.termDetail(termId)) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(NutqRoutes.PRACTICE) {
                    PracticeScreen(
                        quiz = state.quiz,
                        selectedLanguage = state.voiceSettings.selectedLanguage,
                        voiceStatus = state.voiceStatusByLang,
                        activeUtteranceId = state.activeUtteranceId,
                        onSelectLanguage = viewModel::selectLanguage,
                        onSpeak = viewModel::speak,
                        onSelectAnswer = viewModel::submitQuizAnswer,
                        onNextQuestion = { viewModel.generateNextQuizQuestion() },
                    )
                }

                composable(
                    route = NutqRoutes.TERM_DETAIL_PATTERN,
                    arguments = listOf(
                        navArgument(NutqRoutes.ARG_TERM_ID) { type = NavType.LongType },
                    ),
                ) { entry ->
                    val termId = entry.arguments?.getLong(NutqRoutes.ARG_TERM_ID) ?: -1L
                    val term = state.allTerms.firstOrNull { it.id == termId }
                    TermDetailScreen(
                        term = term,
                        allTerms = state.activeTopicTerms.ifEmpty { state.allTerms },
                        activeUtteranceId = state.activeUtteranceId,
                        onSpeak = viewModel::speak,
                        onToggleMastered = viewModel::toggleMastered,
                        onToggleBookmarked = viewModel::toggleBookmarked,
                        onNavigateToTerm = { nextId ->
                            navController.navigate(NutqRoutes.termDetail(nextId)) {
                                popUpTo(NutqRoutes.TERM_DETAIL_PATTERN) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(NutqRoutes.VOICE_SETTINGS) {
                    VoiceSettingsScreen(
                        voiceSettings = state.voiceSettings,
                        voiceStatus = state.voiceStatusByLang,
                        isTtsReady = state.isTtsReady,
                        mediaVolumePercent = viewModel.getMediaVolumePercent(),
                        activeUtteranceId = state.activeUtteranceId,
                        onSaveTuning = viewModel::updateVoiceTuning,
                        onTestVoice = viewModel::speakLanguagePhraseCheck,
                        onRefreshVoices = viewModel::refreshTtsVoices,
                        onInstallVoices = viewModel::openTtsInstaller,
                    )
                }
            }
        }
    }
}
