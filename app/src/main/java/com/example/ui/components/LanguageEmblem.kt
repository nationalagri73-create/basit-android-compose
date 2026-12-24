package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NutqLanguage
import com.example.speech.LanguageVoiceInfo
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii

/**
 * Lightweight, high-contrast emblem icon for each of the 3 languages (EN / ES / UR).
 */
@Composable
fun LanguageEmblemIcon(
    language: NutqLanguage,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val gradient = when (language) {
        NutqLanguage.ENGLISH -> Brush.linearGradient(
            listOf(Color(0xFF1E3A8A), Color(0xFF2563EB)),
        )
        NutqLanguage.SPANISH -> Brush.linearGradient(
            listOf(Color(0xFF9A3412), Color(0xFFD97706)),
        )
        NutqLanguage.URDU -> Brush.linearGradient(
            listOf(Color(0xFF065F46), Color(0xFF059669)),
        )
    }
    val ringColor = when (language) {
        NutqLanguage.ENGLISH -> Color(0xFF93C5FD)
        NutqLanguage.SPANISH -> Color(0xFFFDE68A)
        NutqLanguage.URDU -> Color(0xFFA7F3D0)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(NutqRadii.Badge)
            .background(gradient)
            .border(1.5.dp, ringColor, NutqRadii.Badge),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = language.code,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.36f).sp,
            color = Color.White,
        )
    }
}

@Composable
fun LanguageSelectorStrip(
    selectedLanguage: NutqLanguage,
    voiceStatus: Map<NutqLanguage, LanguageVoiceInfo>,
    onSelectLanguage: (NutqLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NutqLanguage.entries.forEach { lang ->
            val isSelected = lang == selectedLanguage
            val container = if (isSelected) lang.containerColor else NutqColors.CardWhite
            val border = if (isSelected) lang.accentColor else NutqColors.BorderStrong
            val voiceReady = voiceStatus[lang]?.isAvailable ?: true

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 64.dp)
                    .testTag("select_lang_${lang.code.lowercase()}")
                    .clickable(role = Role.RadioButton) { onSelectLanguage(lang) },
                shape = NutqRadii.InnerCard,
                color = container,
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LanguageEmblemIcon(language = lang, size = 32.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.labelAr,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                            ),
                            color = if (isSelected) lang.accentColor else NutqColors.InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (voiceReady) lang.accentColor else NutqColors.WarmGold),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = NutqColors.InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
