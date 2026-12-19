package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitGradients
import com.example.ui.theme.BasitRadii

/**
 * Crisp white card surface with subtle hairline border and soft shadow.
 */
@Composable
fun BasitSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = BasitRadii.Card,
    backgroundColor: Color = BasitColors.SurfaceCrisp,
    borderColor: Color = BasitColors.BorderHairline,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
    val clickMod = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = tagMod
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = BasitColors.BurgundyDeep.copy(alpha = 0.08f),
                spotColor = BasitColors.BurgundyDeep.copy(alpha = 0.08f),
            )
            .then(clickMod),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Glowing gradient hero banner card with layered geometric rings/arcs for atmosphere.
 */
@Composable
fun BasitHeroBannerCard(
    modifier: Modifier = Modifier,
    brush: Brush = BasitGradients.GlowingBurgundy,
    shape: Shape = BasitRadii.Hero,
    borderBrush: Brush? = null,
    minHeight: Dp = 172.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val borderMod = if (borderBrush != null) {
        Modifier
            .background(borderBrush, shape)
            .padding(1.5.dp)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = BasitColors.BurgundyDeep.copy(alpha = 0.25f),
                spotColor = BasitColors.BurgundyGlow.copy(alpha = 0.28f),
            )
            .then(borderMod)
            .clip(shape)
            .background(brush)
            .defaultMinSize(minHeight = minHeight),
    ) {
        // Decorative geometric glow rings (pure Compose Canvas — zero raster bloat)
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = BasitColors.RoyalGold.copy(alpha = 0.16f),
                radius = h * 0.72f,
                center = Offset(w * 0.10f, h * 0.18f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = h * 0.56f,
                center = Offset(w * 0.12f, h * 0.85f),
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = BasitColors.RoyalGoldLight.copy(alpha = 0.18f),
                radius = h * 0.34f,
                center = Offset(w * 0.90f, h * 0.22f),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            content = content,
        )
    }
}

/**
 * Service grid tile matching the 3x2 quick-access tiles on Home and feature tiles on Card.
 */
@Composable
fun BasitServiceTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = BasitColors.BurgundyPrimary,
    iconContainerColor: Color = BasitColors.BurgundySoftContainer,
    accentBorderColor: Color = BasitColors.BorderHairline,
    glowingMedallion: Boolean = false,
    testTag: String? = null,
) {
    BasitSurfaceCard(
        modifier = modifier.defaultMinSize(minHeight = 102.dp),
        borderColor = accentBorderColor,
        contentPadding = 12.dp,
        elevation = 2.dp,
        onClick = onClick,
        testTag = testTag,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (glowingMedallion) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(BasitGradients.RoyalGoldBorder, BasitRadii.Chip)
                        .padding(2.dp)
                        .clip(BasitRadii.Chip)
                        .background(BasitGradients.GlowingBurgundyVibrant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = BasitColors.RoyalGoldShimmer,
                        modifier = Modifier.size(22.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(BasitRadii.Badge)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight,
                ),
                color = BasitColors.TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Reusable settings/account list row with leading tinted icon, title, optional subtitle, and chevron.
 */
@Composable
fun BasitMenuRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconTint: Color = BasitColors.BurgundyPrimary,
    iconBg: Color = BasitColors.BurgundySoftContainer,
    titleColor: Color = BasitColors.TextPrimary,
    showChevron: Boolean = true,
    testTag: String? = null,
) {
    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
    Row(
        modifier = tagMod
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(BasitRadii.Badge)
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BasitColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_chevron),
                tint = BasitColors.TextTertiary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
