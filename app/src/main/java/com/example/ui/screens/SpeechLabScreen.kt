package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ConnectedLabExample
import com.example.data.ConnectedSpeechRule
import com.example.data.NeuromarketingCurriculum
import com.example.data.NutqLanguage
import com.example.ui.components.LanguageEmblemIcon
import com.example.ui.components.SpeakActionPill
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii
import com.example.ui.theme.NutqSpacing

@Composable
fun SpeechLabScreen(
    activeUtteranceId: String?,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedLangFilter by rememberSaveable { mutableStateOf<NutqLanguage?>(null) }

    val examples = remember(selectedLangFilter) {
        val base = NeuromarketingCurriculum.speechLabExamples
        if (selectedLangFilter == null) base else base.filter { it.language == selectedLangFilter }
    }

    val coreRules = remember {
        listOf(
            ConnectedSpeechRule.CONTRACTIONS,
            ConnectedSpeechRule.LINKING,
            ConnectedSpeechRule.ELISION,
            ConnectedSpeechRule.REDUCTION,
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutqColors.StudioIvory),
        contentPadding = PaddingValues(
            horizontal = NutqSpacing.ScreenHorizontal,
            vertical = NutqSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(NutqSpacing.Md),
    ) {
        item {
            Surface(
                shape = NutqRadii.Card,
                color = NutqColors.DeepIndigo,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "خطف الجمل وتقطيع الحروف (Connected Speech)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                    )
                    Text(
                        text = "النقحرة بتحوّل الصوت لحروف عربية واضحة، والكلام المتصل بيشرح إزاي أهل اللغة بيدمجوا ويربطوا ويحذفوا الحروف في السرعة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedLangFilter == null,
                        onClick = { selectedLangFilter = null },
                        label = { Text("كل اللغات (3)") },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NutqColors.DeepIndigo,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                items(NutqLanguage.entries) { lang ->
                    FilterChip(
                        selected = selectedLangFilter == lang,
                        onClick = { selectedLangFilter = lang },
                        leadingIcon = {
                            LanguageEmblemIcon(language = lang, size = 22.dp)
                        },
                        label = { Text(lang.labelAr) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = lang.accentColor,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "القواعد الأربع للخطف السريع:",
                    style = MaterialTheme.typography.titleSmall,
                    color = NutqColors.DeepIndigo,
                )
                coreRules.forEach { rule ->
                    Surface(
                        shape = NutqRadii.InnerCard,
                        color = rule.containerColor,
                        border = BorderStroke(1.dp, rule.contentColor.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "${rule.titleAr} (${rule.englishTitle})",
                                style = MaterialTheme.typography.titleSmall,
                                color = rule.contentColor,
                            )
                            Text(
                                text = rule.shortHintAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutqColors.InkPrimary,
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "قارن بين النطق البطيء والنطق الخاطف المتصل:",
                style = MaterialTheme.typography.titleSmall,
                color = NutqColors.DeepIndigo,
            )
        }

        items(examples, key = { it.id }) { example ->
            SpeechComparisonCard(
                example = example,
                activeUtteranceId = activeUtteranceId,
                onSpeak = onSpeak,
            )
        }
    }
}

@Composable
private fun SpeechComparisonCard(
    example: ConnectedLabExample,
    activeUtteranceId: String?,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
) {
    val slowKey = "${example.id}_slow"
    val fastKey = "${example.id}_fast"

    Surface(
        shape = NutqRadii.Card,
        color = NutqColors.CardWhite,
        border = BorderStroke(1.5.dp, NutqColors.BorderStrong),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LanguageEmblemIcon(language = example.language, size = 28.dp)
                    Text(
                        text = example.language.labelAr,
                        style = MaterialTheme.typography.titleSmall,
                        color = example.language.accentColor,
                    )
                }
                Surface(
                    shape = NutqRadii.Chip,
                    color = example.rule.containerColor,
                ) {
                    Text(
                        text = "${example.rule.titleAr} • ${example.rule.englishTitle}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = example.rule.contentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            // Before (Slow / Unconnected)
            Surface(
                shape = NutqRadii.InnerCard,
                color = NutqColors.PaperSubtle,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "النطق العادي (كلمة كلمة):",
                        style = MaterialTheme.typography.labelSmall,
                        color = NutqColors.InkMuted,
                    )
                    Text(
                        text = example.slowPhoneticAr,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NutqColors.InkSecondary,
                    )
                    Text(
                        text = example.slowForm,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NutqColors.InkSecondary,
                    )
                }
            }

            // After (Fast Connected Speech)
            Surface(
                shape = NutqRadii.InnerCard,
                color = example.language.containerColor,
                border = BorderStroke(1.dp, example.language.borderColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "النطق الخاطف المتصل:",
                        style = MaterialTheme.typography.labelSmall,
                        color = example.language.accentColor,
                    )
                    Text(
                        text = example.fastPhoneticAr,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = NutqColors.DeepIndigo,
                    )
                    Text(
                        text = example.fastConnectedForm,
                        style = MaterialTheme.typography.titleMedium,
                        color = example.language.accentColor,
                    )
                }
            }

            Text(
                text = example.meaningAr,
                style = MaterialTheme.typography.bodyMedium,
                color = NutqColors.InkPrimary,
            )
            Text(
                text = example.breakdownNoteAr,
                style = MaterialTheme.typography.bodySmall,
                color = NutqColors.InkSecondary,
            )

            HorizontalDivider(color = NutqColors.BorderHairline)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpeakActionPill(
                    label = "اسمع المتقطع",
                    isSpeaking = activeUtteranceId == slowKey,
                    isSlow = true,
                    accentColor = NutqColors.DeepIndigo,
                    onClick = { onSpeak(slowKey, example.slowForm, example.slowPhoneticAr, example.language, true) },
                    testTag = "lab_slow_${example.id}",
                    modifier = Modifier.weight(1f),
                )
                SpeakActionPill(
                    label = "اسمع الخطف السريع",
                    isSpeaking = activeUtteranceId == fastKey,
                    accentColor = example.language.accentColor,
                    onClick = { onSpeak(fastKey, example.fastConnectedForm, example.fastPhoneticAr, example.language, false) },
                    testTag = "lab_fast_${example.id}",
                    modifier = Modifier.weight(1.2f),
                )
            }
        }
    }
}
