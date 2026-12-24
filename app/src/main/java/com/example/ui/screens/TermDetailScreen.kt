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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NutqLanguage
import com.example.data.StudyTerm
import com.example.ui.components.LanguageEmblemIcon
import com.example.ui.components.SpeakActionPill
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii
import com.example.ui.theme.NutqSpacing

@Composable
fun TermDetailScreen(
    term: StudyTerm?,
    allTerms: List<StudyTerm>,
    activeUtteranceId: String?,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    onToggleMastered: (StudyTerm) -> Unit,
    onToggleBookmarked: (StudyTerm) -> Unit,
    onNavigateToTerm: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (term == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(NutqColors.StudioIvory)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "المصطلح غير موجود",
                style = MaterialTheme.typography.titleLarge,
                color = NutqColors.DeepIndigo,
            )
        }
        return
    }

    val currentIndex = allTerms.indexOfFirst { it.id == term.id }
    val prevTerm = if (currentIndex > 0) allTerms[currentIndex - 1] else null
    val nextTerm = if (currentIndex in 0 until allTerms.lastIndex) allTerms[currentIndex + 1] else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutqColors.StudioIvory)
            .testTag("term_detail_list"),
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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = NutqRadii.Chip,
                            color = Color.White.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = term.sectionTitleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFDE68A),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onToggleBookmarked(term) },
                                modifier = Modifier.testTag("detail_bookmark_btn"),
                            ) {
                                Icon(
                                    imageVector = if (term.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "حفظ في المفضلة",
                                    tint = if (term.isBookmarked) Color(0xFFFBBF24) else Color.White,
                                )
                            }
                            IconButton(
                                onClick = { onToggleMastered(term) },
                                modifier = Modifier.testTag("detail_master_btn"),
                            ) {
                                Icon(
                                    imageVector = if (term.isMastered) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = "تحديد كمتقن",
                                    tint = if (term.isMastered) Color(0xFF34D399) else Color.White,
                                )
                            }
                        }
                    }

                    Text(
                        text = term.english.phoneticAr,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Text(
                        text = term.colloquialMeaningAr,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }
        }

        item {
            Surface(
                shape = NutqRadii.InnerCard,
                color = term.rule.containerColor,
                border = BorderStroke(1.dp, term.rule.contentColor.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "القاعدة الصوتية: ${term.rule.titleAr} (${term.rule.englishTitle})",
                        style = MaterialTheme.typography.titleSmall,
                        color = term.rule.contentColor,
                    )
                    Text(
                        text = term.rule.shortHintAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = NutqColors.InkPrimary,
                    )
                }
            }
        }

        items(NutqLanguage.entries, key = { it.code }) { lang ->
            val phrase = term.phraseFor(lang)
            val fastKey = "detail_fast_${term.id}_${lang.code}"
            val slowKey = "detail_slow_${term.id}_${lang.code}"
            val sentKey = "detail_sent_${term.id}_${lang.code}"

            Surface(
                shape = NutqRadii.Card,
                color = NutqColors.CardWhite,
                border = BorderStroke(1.5.dp, lang.borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_lang_card_${lang.code.lowercase()}"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LanguageEmblemIcon(language = lang, size = 36.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lang.labelAr} • ${lang.nativeLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = lang.accentColor,
                            )
                            Text(
                                text = phrase.phoneticAr,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = NutqColors.InkPrimary,
                            )
                            Text(
                                text = phrase.nativeTerm,
                                style = MaterialTheme.typography.titleSmall,
                                color = lang.accentColor,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SpeakActionPill(
                            label = "نطق متصل",
                            isSpeaking = activeUtteranceId == fastKey,
                            onClick = {
                                onSpeak(fastKey, phrase.nativeTerm, phrase.phoneticAr, lang, false)
                            },
                            testTag = "detail_speak_fast_${lang.code.lowercase()}",
                            modifier = Modifier.weight(1.2f),
                            accentColor = lang.accentColor,
                        )
                        SpeakActionPill(
                            label = "تقطيع بطيء",
                            isSpeaking = activeUtteranceId == slowKey,
                            onClick = {
                                onSpeak(slowKey, phrase.nativeTerm, phrase.phoneticAr, lang, true)
                            },
                            testTag = "detail_speak_slow_${lang.code.lowercase()}",
                            modifier = Modifier.weight(1f),
                            isSlow = true,
                            accentColor = NutqColors.DeepIndigo,
                        )
                    }

                    HorizontalDivider(color = NutqColors.BorderHairline)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(NutqRadii.InnerCard)
                            .background(lang.containerColor)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "جملة بالكلام المتصل:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NutqColors.InkSecondary,
                                )
                                Text(
                                    text = phrase.connectedPhoneticAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NutqColors.AcousticRose,
                                )
                                Text(
                                    text = phrase.connectedPhrase,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NutqColors.InkPrimary,
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSpeak(sentKey, phrase.connectedPhrase, phrase.connectedPhoneticAr, lang, false)
                                },
                                modifier = Modifier.testTag("detail_speak_sent_${lang.code.lowercase()}"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "نطق الجملة",
                                    tint = if (activeUtteranceId == sentKey) NutqColors.AcousticRose else lang.accentColor,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = NutqColors.WarmGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = phrase.speechTipAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = NutqColors.InkSecondary,
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { prevTerm?.let { onNavigateToTerm(it.id) } },
                    enabled = prevTerm != null,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("detail_prev_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("المصطلح السابق")
                }
                Button(
                    onClick = { nextTerm?.let { onNavigateToTerm(it.id) } },
                    enabled = nextTerm != null,
                    colors = ButtonDefaults.buttonColors(containerColor = NutqColors.DeepIndigo),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("detail_next_btn"),
                ) {
                    Text("المصطلح التالي")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}
