package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NutqLanguage
import com.example.speech.LanguageVoiceInfo
import com.example.ui.QuizSessionUi
import com.example.ui.components.LanguageSelectorStrip
import com.example.ui.components.SpeakActionPill
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii
import com.example.ui.theme.NutqSpacing

@Composable
fun PracticeScreen(
    quiz: QuizSessionUi,
    selectedLanguage: NutqLanguage,
    voiceStatus: Map<NutqLanguage, LanguageVoiceInfo>,
    activeUtteranceId: String?,
    onSelectLanguage: (NutqLanguage) -> Unit,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    onSelectAnswer: (Long) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = quiz.currentQuestion

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutqColors.StudioIvory)
            .testTag("practice_lazy_list"),
        contentPadding = PaddingValues(
            horizontal = NutqSpacing.ScreenHorizontal,
            vertical = NutqSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(NutqSpacing.Md),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatMiniCard(
                    title = "النتيجة",
                    value = "${quiz.score} / ${quiz.answeredCount}",
                    accent = NutqColors.DeepIndigo,
                    modifier = Modifier.weight(1f),
                )
                StatMiniCard(
                    title = "سلسلة الصح",
                    value = "${quiz.streak}",
                    accent = NutqColors.AcousticRose,
                    icon = Icons.Rounded.LocalFireDepartment,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            LanguageSelectorStrip(
                selectedLanguage = selectedLanguage,
                voiceStatus = voiceStatus,
                onSelectLanguage = onSelectLanguage,
            )
        }

        if (question == null) {
            item {
                Surface(
                    shape = NutqRadii.Card,
                    color = NutqColors.CardWhite,
                    border = BorderStroke(1.dp, NutqColors.BorderHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "أضف مصطلحين على الأقل في الموضوع الحالي لبدء الاختبار",
                            style = MaterialTheme.typography.titleMedium,
                            color = NutqColors.DeepIndigo,
                        )
                        Button(onClick = onNextQuestion) {
                            Text("تحديث الاختبار")
                        }
                    }
                }
            }
        } else {
            val targetPhrase = question.targetTerm.phraseFor(selectedLanguage)
            val fastKey = "quiz_fast_${question.targetTerm.id}_${selectedLanguage.code}"
            val slowKey = "quiz_slow_${question.targetTerm.id}_${selectedLanguage.code}"

            item {
                Surface(
                    shape = NutqRadii.Hero,
                    color = selectedLanguage.containerColor,
                    border = BorderStroke(1.5.dp, selectedLanguage.borderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "اسمع النطق أو اقرأ النقحرة واختر المعنى الصحيح:",
                            style = MaterialTheme.typography.labelLarge,
                            color = selectedLanguage.accentColor,
                        )
                        Text(
                            text = targetPhrase.phoneticAr,
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = NutqColors.DeepIndigo,
                        )
                        Text(
                            text = targetPhrase.nativeTerm,
                            style = MaterialTheme.typography.titleLarge,
                            color = selectedLanguage.accentColor,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SpeakActionPill(
                                label = "نطق سريع متصل",
                                isSpeaking = activeUtteranceId == fastKey,
                                accentColor = selectedLanguage.accentColor,
                                onClick = {
                                    onSpeak(fastKey, targetPhrase.nativeTerm, targetPhrase.phoneticAr, selectedLanguage, false)
                                },
                                testTag = "quiz_speak_fast",
                                modifier = Modifier.weight(1.2f),
                            )
                            SpeakActionPill(
                                label = "تقطيع بطيء",
                                isSpeaking = activeUtteranceId == slowKey,
                                isSlow = true,
                                accentColor = NutqColors.DeepIndigo,
                                onClick = {
                                    onSpeak(slowKey, targetPhrase.nativeTerm, targetPhrase.phoneticAr, selectedLanguage, true)
                                },
                                testTag = "quiz_speak_slow",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            items(question.options, key = { it.id }) { option ->
                val answered = question.selectedOptionId != null
                val isSelected = question.selectedOptionId == option.id
                val isCorrectOption = option.id == question.targetTerm.id

                val bg = when {
                    !answered -> NutqColors.CardWhite
                    isCorrectOption -> NutqColors.SuccessContainer
                    isSelected && !isCorrectOption -> NutqColors.ErrorContainer
                    else -> NutqColors.CardWhite
                }
                val border = when {
                    !answered -> NutqColors.BorderHairline
                    isCorrectOption -> NutqColors.SuccessContent
                    isSelected && !isCorrectOption -> NutqColors.ErrorContent
                    else -> NutqColors.BorderHairline
                }

                Surface(
                    shape = NutqRadii.InnerCard,
                    color = bg,
                    border = BorderStroke(if (answered && (isSelected || isCorrectOption)) 1.6.dp else 1.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 60.dp)
                        .testTag("quiz_option_${option.id}")
                        .clickable(enabled = !answered, role = Role.Button) {
                            onSelectAnswer(option.id)
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = option.colloquialMeaningAr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isCorrectOption && answered) FontWeight.Bold else FontWeight.Normal,
                            ),
                            color = NutqColors.InkPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (answered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "إجابة صحيحة",
                                tint = NutqColors.SuccessContent,
                            )
                        } else if (answered && isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إجابة خاطئة",
                                tint = NutqColors.ErrorContent,
                            )
                        }
                    }
                }
            }

            if (question.selectedOptionId != null) {
                item {
                    Button(
                        onClick = onNextQuestion,
                        colors = ButtonDefaults.buttonColors(containerColor = NutqColors.DeepIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("quiz_next_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("السؤال التالي")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.AutoAwesome,
) {
    Surface(
        shape = NutqRadii.InnerCard,
        color = NutqColors.CardWhite,
        border = BorderStroke(1.dp, NutqColors.BorderHairline),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = NutqColors.InkMuted,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent,
                )
            }
        }
    }
}
