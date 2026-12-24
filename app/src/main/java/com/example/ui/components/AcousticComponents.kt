package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.navigation.NutqDestination
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii

@Composable
fun VoiceEqualizerBars(
    modifier: Modifier = Modifier,
    color: Color = NutqColors.AcousticRose,
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val h1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "b1",
    )
    val h2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(320), RepeatMode.Reverse),
        label = "b2",
    )
    val h3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(290), RepeatMode.Reverse),
        label = "b3",
    )
    Row(
        modifier = modifier.height(16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        listOf(h1, h2, h3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .graphicsLayer {
                        scaleY = fraction.coerceIn(0.25f, 1.0f)
                        transformOrigin = TransformOrigin(0.5f, 1.0f)
                    }
                    .clip(NutqRadii.Chip)
                    .background(color),
            )
        }
    }
}

@Composable
fun SpeakActionPill(
    label: String,
    isSpeaking: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isSlow: Boolean = false,
    accentColor: Color = NutqColors.AcousticRose,
) {
    val bg = when {
        isSpeaking -> NutqColors.AcousticRose
        isSlow -> NutqColors.PaperSubtle
        else -> accentColor.copy(alpha = 0.11f)
    }
    val fg = when {
        isSpeaking -> Color.White
        isSlow -> NutqColors.InkSecondary
        else -> accentColor
    }
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
            .clickable(role = Role.Button, onClick = onClick),
        shape = NutqRadii.Button,
        color = bg,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSpeaking) NutqColors.AcousticRose else accentColor.copy(alpha = 0.25f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isSpeaking) {
                VoiceEqualizerBars(color = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Icon(
                    imageVector = if (isSlow) Icons.Rounded.SlowMotionVideo else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isSpeaking) "إيقاف" else label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun NutqTopBar(
    activeTopicTitle: String?,
    isSpeaking: Boolean,
    showBackButton: Boolean,
    subTitleOverride: String?,
    onBack: () -> Unit,
    onOpenVoiceStudio: () -> Unit,
    onStopSpeech: () -> Unit,
) {
    Surface(
        color = NutqColors.StudioIvory,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("top_back_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = NutqColors.DeepIndigo,
                            )
                        }
                    } else {
                        Surface(
                            shape = NutqRadii.Badge,
                            color = NutqColors.DeepIndigo,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = NutqColors.AcousticRose,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = subTitleOverride ?: stringResource(R.string.brand_ar),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = NutqColors.DeepIndigo,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (subTitleOverride == null) {
                                Surface(
                                    shape = NutqRadii.Chip,
                                    color = NutqColors.AcousticRoseSoft,
                                ) {
                                    Text(
                                        text = "صوت أنثوي",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NutqColors.AcousticRose,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        if (!activeTopicTitle.isNullOrBlank() && subTitleOverride == null) {
                            Text(
                                text = "الموضوع: $activeTopicTitle",
                                style = MaterialTheme.typography.bodySmall,
                                color = NutqColors.InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (isSpeaking) {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("stop_speech_top_btn")
                            .clickable(role = Role.Button, onClick = onStopSpeech),
                        shape = NutqRadii.Chip,
                        color = NutqColors.AcousticRose,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            VoiceEqualizerBars(color = Color.White)
                            Text(
                                text = "إيقاف",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("open_voice_studio_btn")
                            .clickable(role = Role.Button, onClick = onOpenVoiceStudio),
                        shape = NutqRadii.Chip,
                        color = NutqColors.CardWhite,
                        border = BorderStroke(1.dp, NutqColors.BorderStrong),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.cd_voice_settings),
                                tint = NutqColors.DeepIndigo,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "الصوت",
                                style = MaterialTheme.typography.labelLarge,
                                color = NutqColors.DeepIndigo,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = NutqColors.BorderHairline, thickness = 1.dp)
        }
    }
}

@Composable
fun NutqBottomNavBar(
    currentRoute: String?,
    onNavigate: (NutqDestination) -> Unit,
) {
    Surface(
        color = NutqColors.CardWhite,
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = NutqColors.BorderHairline, thickness = 1.dp)
            NavigationBar(
                containerColor = NutqColors.CardWhite,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                NutqDestination.entries.forEach { dest ->
                    val selected = dest.route == currentRoute
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onNavigate(dest) },
                        modifier = Modifier.testTag(dest.testTag),
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = stringResource(dest.labelRes),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(dest.labelRes),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NutqColors.AcousticRose,
                            selectedTextColor = NutqColors.DeepIndigo,
                            indicatorColor = NutqColors.AcousticRoseSoft,
                            unselectedIconColor = NutqColors.InkMuted,
                            unselectedTextColor = NutqColors.InkMuted,
                        ),
                    )
                }
            }
        }
    }
}
