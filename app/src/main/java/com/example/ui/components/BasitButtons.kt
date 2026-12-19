package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitGradients
import com.example.ui.theme.BasitRadii

/**
 * Primary Royal Gold gradient CTA button (e.g. "فعل الكارت", "اطلب الآن").
 */
@Composable
fun BasitGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    fillWidth: Boolean = false,
    shape: Shape = BasitRadii.Button,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    testTag: String? = null,
) {
    val widthMod = if (fillWidth) modifier.fillMaxWidth() else modifier
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Box(
        modifier = widthMod
            .then(tagMod)
            .defaultMinSize(minHeight = 48.dp)
            .shadow(
                elevation = 4.dp,
                shape = shape,
                ambientColor = BasitColors.RoyalGold.copy(alpha = 0.35f),
                spotColor = BasitColors.RoyalGoldDeep.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(BasitGradients.RoyalGoldButton)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = BasitColors.OnGold,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = BasitColors.OnGold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Primary Glowing Burgundy gradient button (e.g. "اطلب لعمرة", secondary hero CTAs).
 */
@Composable
fun BasitBurgundyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    fillWidth: Boolean = false,
    brush: Brush = BasitGradients.GlowingBurgundy,
    shape: Shape = BasitRadii.Button,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    testTag: String? = null,
) {
    val widthMod = if (fillWidth) modifier.fillMaxWidth() else modifier
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Box(
        modifier = widthMod
            .then(tagMod)
            .defaultMinSize(minHeight = 48.dp)
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = BasitColors.BurgundyGlow.copy(alpha = 0.3f),
                spotColor = BasitColors.BurgundyDeep.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(brush)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = BasitColors.OnBurgundy,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = BasitColors.OnBurgundy,
                maxLines = 1,
            )
        }
    }
}

/**
 * Crisp outlined secondary button following BASIT burgundy/gold border grammar.
 */
@Composable
fun BasitOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    borderColor: Color = BasitColors.BurgundyPrimary,
    contentColor: Color = BasitColors.BurgundyPrimary,
    shape: Shape = BasitRadii.Button,
    testTag: String? = null,
) {
    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
    OutlinedButton(
        onClick = onClick,
        shape = shape,
        border = BorderStroke(1.2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = tagMod.height(48.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

/**
 * Accessible circular icon button (48.dp touch target) with subtle tinted container.
 */
@Composable
fun BasitTopActionIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadgeDot: Boolean = false,
    testTag: String? = null,
) {
    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
    Box(
        modifier = tagMod
            .size(48.dp)
            .clip(BasitRadii.Chip)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = BasitRadii.Chip,
            color = BasitColors.SurfaceField,
            border = BorderStroke(1.dp, BasitColors.BorderHairline),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = BasitColors.BurgundyPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(9.dp)
                    .clip(BasitRadii.Chip)
                    .background(BasitColors.RoyalGold),
            )
        }
    }
}
