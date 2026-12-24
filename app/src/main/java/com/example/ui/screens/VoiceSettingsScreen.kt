package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NutqLanguage
import com.example.data.VoiceSettingsState
import com.example.speech.LanguageVoiceInfo
import com.example.ui.components.LanguageEmblemIcon
import com.example.ui.components.SpeakActionPill
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii
import com.example.ui.theme.NutqSpacing
import java.util.Locale

@Composable
fun VoiceSettingsScreen(
    voiceSettings: VoiceSettingsState,
    voiceStatus: Map<NutqLanguage, LanguageVoiceInfo>,
    isTtsReady: Boolean,
    mediaVolumePercent: Int,
    activeUtteranceId: String?,
    onSaveTuning: (pitch: Float, fastRate: Float, slowRate: Float) -> Unit,
    onTestVoice: (NutqLanguage) -> Unit,
    onRefreshVoices: () -> Unit,
    onInstallVoices: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pitch by remember(voiceSettings.pitch) { mutableFloatStateOf(voiceSettings.pitch) }
    var fastRate by remember(voiceSettings.fastRate) { mutableFloatStateOf(voiceSettings.fastRate) }
    var slowRate by remember(voiceSettings.slowRate) { mutableFloatStateOf(voiceSettings.slowRate) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutqColors.StudioIvory)
            .testTag("voice_settings_list"),
        contentPadding = PaddingValues(
            horizontal = NutqSpacing.ScreenHorizontal,
            vertical = NutqSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(NutqSpacing.Md),
    ) {
        item {
            Surface(
                shape = NutqRadii.Hero,
                color = NutqColors.DeepIndigo,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(R.drawable.img_nutq_studio_hero),
                        contentDescription = stringResource(R.string.cd_hero_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xEB17153B), Color(0xBD17153B)),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NutqColors.AcousticRoseSoft,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = NutqColors.AcousticRose,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "استوديو الصوت الأنثوي الواضح",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                            )
                            Text(
                                text = if (isTtsReady) {
                                    "محرك النطق نشط • مستوى صوت الجهاز: $mediaVolumePercent%"
                                } else {
                                    "جاري فحص حزم الصوت في الجهاز..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFDE68A),
                            )
                        }
                    }
                }
            }
        }

        if (mediaVolumePercent < 15) {
            item {
                Surface(
                    shape = NutqRadii.InnerCard,
                    color = NutqColors.ErrorContainer,
                    border = BorderStroke(1.dp, NutqColors.ErrorContent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = NutqColors.ErrorContent,
                        )
                        Text(
                            text = "مستوى صوت الوسائط منخفض جداً ($mediaVolumePercent%). ارفع صوت الجهاز لسماع النطق.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NutqColors.ErrorContent,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = NutqRadii.Card,
                color = NutqColors.CardWhite,
                border = BorderStroke(1.5.dp, NutqColors.BorderStrong),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "ضبط حدة الصوت الأنثوي وسرعة الكلام",
                        style = MaterialTheme.typography.titleMedium,
                        color = NutqColors.DeepIndigo,
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("حدة ووضوح الصوت الأنثوي", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = String.format(Locale.US, "%.2fx", pitch),
                                style = MaterialTheme.typography.labelLarge,
                                color = NutqColors.AcousticRose,
                            )
                        }
                        Slider(
                            value = pitch,
                            onValueChange = {
                                pitch = it
                                onSaveTuning(it, fastRate, slowRate)
                            },
                            valueRange = 0.98f..1.32f,
                            colors = SliderDefaults.colors(
                                thumbColor = NutqColors.AcousticRose,
                                activeTrackColor = NutqColors.AcousticRose,
                            ),
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("سرعة الخطف (الكلام المتصل)", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = String.format(Locale.US, "%.2fx", fastRate),
                                style = MaterialTheme.typography.labelLarge,
                                color = NutqColors.ElectricIndigo,
                            )
                        }
                        Slider(
                            value = fastRate,
                            onValueChange = {
                                fastRate = it
                                onSaveTuning(pitch, it, slowRate)
                            },
                            valueRange = 0.85f..1.28f,
                            colors = SliderDefaults.colors(
                                thumbColor = NutqColors.ElectricIndigo,
                                activeTrackColor = NutqColors.ElectricIndigo,
                            ),
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("سرعة التقطيع البطيء", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = String.format(Locale.US, "%.2fx", slowRate),
                                style = MaterialTheme.typography.labelLarge,
                                color = NutqColors.InkSecondary,
                            )
                        }
                        Slider(
                            value = slowRate,
                            onValueChange = {
                                slowRate = it
                                onSaveTuning(pitch, fastRate, it)
                            },
                            valueRange = 0.55f..0.88f,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "تشغيل وفحص الأصوات في اللغات الـ 3:",
                style = MaterialTheme.typography.titleSmall,
                color = NutqColors.DeepIndigo,
            )
        }

        items(NutqLanguage.entries, key = { it.code }) { lang ->
            val info = voiceStatus[lang]
            val key = "voice_studio_${lang.code}"
            Surface(
                shape = NutqRadii.Card,
                color = NutqColors.CardWhite,
                border = BorderStroke(1.5.dp, lang.borderColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LanguageEmblemIcon(language = lang, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${lang.labelAr} (${if (info?.isFemaleSelected == true) "أنثوي نشط" else "مفعّل"})",
                            style = MaterialTheme.typography.titleSmall,
                            color = NutqColors.InkPrimary,
                        )
                        Text(
                            text = info?.voiceDisplayName ?: lang.bcp47Primary,
                            style = MaterialTheme.typography.labelSmall,
                            color = NutqColors.InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    SpeakActionPill(
                        label = "استمع",
                        isSpeaking = activeUtteranceId == key,
                        onClick = {
                            onSaveTuning(pitch, fastRate, slowRate)
                            onTestVoice(lang)
                        },
                        testTag = "voice_test_${lang.code.lowercase()}",
                        accentColor = lang.accentColor,
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onRefreshVoices,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("refresh_voices_btn"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تحديث الأصوات")
                }
                Button(
                    onClick = onInstallVoices,
                    colors = ButtonDefaults.buttonColors(containerColor = NutqColors.DeepIndigo),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("install_voices_btn"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تثبيت حزم الصوت")
                }
            }
        }
    }
}
