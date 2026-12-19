package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitRadii

/**
 * Semantic tones for reusable status badges across Orders, Card, and Offers.
 */
enum class BasitBadgeTone(
    val container: Color,
    val content: Color,
    val dot: Color,
) {
    DELIVERED(
        container = BasitColors.StatusDeliveredBg,
        content = BasitColors.StatusDeliveredContent,
        dot = BasitColors.StatusDeliveredContent,
    ),
    IN_PROGRESS(
        container = BasitColors.StatusProgressBg,
        content = BasitColors.StatusProgressContent,
        dot = BasitColors.RoyalGold,
    ),
    UNDER_REVIEW(
        container = BasitColors.StatusReviewBg,
        content = BasitColors.StatusReviewContent,
        dot = BasitColors.BurgundyGlow,
    ),
    ROYAL_GOLD(
        container = BasitColors.RoyalGold,
        content = BasitColors.OnGold,
        dot = BasitColors.OnGold,
    ),
    BURGUNDY(
        container = BasitColors.BurgundyPrimary,
        content = BasitColors.OnBurgundy,
        dot = BasitColors.RoyalGoldLight,
    ),
}

/**
 * Reusable pill Status Badge (شارة الحالة).
 */
@Composable
fun BasitStatusBadge(
    label: String,
    tone: BasitBadgeTone,
    modifier: Modifier = Modifier,
    showDot: Boolean = true,
) {
    Surface(
        modifier = modifier,
        shape = BasitRadii.Chip,
        color = tone.container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(BasitRadii.Chip)
                        .background(tone.dot),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tone.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Reusable BASIT Search Bar Input (حقل البحث).
 */
@Composable
fun BasitSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input",
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = BasitRadii.Input,
        color = BasitColors.SurfaceField,
        border = BorderStroke(1.dp, BasitColors.BorderHairline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = BasitColors.BurgundyPrimary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BasitColors.TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = BasitColors.TextPrimary,
                    ),
                    cursorBrush = SolidColor(BasitColors.BurgundyPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("clear_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = BasitColors.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/**
 * Reusable styled Outlined TextField ready for forms (login, orders, establishment profile).
 */
@Composable
fun BasitTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    testTag: String? = null,
) {
    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = BasitColors.BurgundyPrimary,
                )
            }
        } else {
            null
        },
        singleLine = singleLine,
        shape = BasitRadii.Input,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BasitColors.BurgundyPrimary,
            unfocusedBorderColor = BasitColors.BorderStrong,
            focusedContainerColor = BasitColors.BackgroundWhite,
            unfocusedContainerColor = BasitColors.SurfaceSubtle,
            focusedLabelColor = BasitColors.BurgundyPrimary,
            cursorColor = BasitColors.BurgundyPrimary,
        ),
        modifier = tagMod.fillMaxWidth(),
    )
}

/**
 * Reusable pill filter tab row (e.g. الكل / وجبات / توريدات / عقود).
 */
@Composable
fun BasitFilterTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "filter_tab",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("${testTagPrefix}_$index")
                    .clickable(role = Role.Tab) { onTabSelected(index) },
                color = Color.Transparent,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = BasitRadii.Chip,
                        color = if (selected) BasitColors.BurgundyPrimary else BasitColors.BackgroundWhite,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) BasitColors.BurgundyPrimary else BasitColors.BorderStrong,
                        ),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                            color = if (selected) BasitColors.OnBurgundy else BasitColors.TextSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable section title with optional trailing action button.
 */
@Composable
fun BasitSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    accentColor: Color = BasitColors.RoyalGold,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(BasitRadii.Chip)
                    .background(accentColor),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = BasitColors.TextPrimary,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(BasitRadii.Chip)
                    .clickable(role = Role.Button, onClick = onActionClick)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BasitColors.BurgundyPrimary,
                )
            }
        }
    }
}
