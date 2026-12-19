package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasitCatalog
import com.example.data.CateringMealPackage
import com.example.ui.components.BasitBadgeTone
import com.example.ui.components.BasitGoldButton
import com.example.ui.components.BasitHeroBannerCard
import com.example.ui.components.BasitLogoMark
import com.example.ui.components.BasitSearchField
import com.example.ui.components.BasitSectionHeader
import com.example.ui.components.BasitServiceTile
import com.example.ui.components.BasitStatusBadge
import com.example.ui.components.BasitSurfaceCard
import com.example.ui.navigation.BasitDestination
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitGradients
import com.example.ui.theme.BasitRadii
import com.example.ui.theme.BasitSpacing

private data class HomeServiceItem(
    val titleRes: Int,
    val icon: ImageVector,
    val target: BasitDestination,
    val testTag: String,
)

/**
 * Screen 1: الرئيسية (Home) —
 * Live search filtering real meal packages, glowing hero banner with official logo,
 * 3x2 glowing medallion services, healthy programs strip, and orderable meal packages.
 */
@Composable
fun HomeScreen(
    mealCatalog: List<CateringMealPackage>,
    onNavigate: (BasitDestination) -> Unit,
    onAddMealOrder: (CateringMealPackage) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredMeals by remember(searchQuery, mealCatalog) {
        derivedStateOf {
            val q = searchQuery.trim()
            if (q.isEmpty()) mealCatalog
            else mealCatalog.filter {
                it.nameAr.contains(q, ignoreCase = true) ||
                    it.subtitleAr.contains(q, ignoreCase = true)
            }
        }
    }

    val services = listOf(
        HomeServiceItem(R.string.service_exclusive_discounts, Icons.Rounded.Percent, BasitDestination.OFFERS, "service_discounts"),
        HomeServiceItem(R.string.service_meals_catering, Icons.Rounded.Restaurant, BasitDestination.ORDERS, "service_meals"),
        HomeServiceItem(R.string.service_corporate_contracts, Icons.Rounded.Verified, BasitDestination.DESTINATIONS, "service_contracts"),
        HomeServiceItem(R.string.service_enterprise_pkg, Icons.Rounded.BusinessCenter, BasitDestination.DESTINATIONS, "service_enterprise"),
        HomeServiceItem(R.string.service_rewards, Icons.Rounded.Stars, BasitDestination.CARD, "service_rewards"),
        HomeServiceItem(R.string.service_deals, Icons.Rounded.CardGiftcard, BasitDestination.OFFERS, "service_deals"),
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BasitColors.BackgroundWhite),
        contentPadding = PaddingValues(
            horizontal = BasitSpacing.ScreenHorizontal,
            vertical = BasitSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(BasitSpacing.SectionGap),
    ) {
        item {
            BasitSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.search_placeholder),
                testTag = "home_search_input",
            )
        }

        if (searchQuery.isBlank()) {
            // Hero Banner featuring the official circular medallion logo
            item {
                BasitHeroBannerCard(
                    brush = BasitGradients.GlowingBurgundy,
                    borderBrush = BasitGradients.RoyalGoldBorder,
                    minHeight = 186.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            BasitStatusBadge(
                                label = stringResource(R.string.home_hero_badge),
                                tone = BasitBadgeTone.ROYAL_GOLD,
                                showDot = false,
                            )
                            Text(
                                text = stringResource(R.string.home_hero_title),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color.White,
                            )
                            Text(
                                text = stringResource(R.string.home_hero_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            BasitGoldButton(
                                text = stringResource(R.string.action_order_now),
                                onClick = { onNavigate(BasitDestination.ORDERS) },
                                shape = BasitRadii.Chip,
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                                testTag = "home_hero_order_button",
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        BasitLogoMark(size = 86.dp)
                    }
                }
            }

            // 3x2 Glowing Medallion Services Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(BasitSpacing.Sm)) {
                    BasitSectionHeader(
                        title = stringResource(R.string.home_services_section),
                        actionLabel = stringResource(R.string.action_view_all),
                        onActionClick = { onNavigate(BasitDestination.DESTINATIONS) },
                    )
                    services.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { item ->
                                BasitServiceTile(
                                    title = stringResource(item.titleRes),
                                    icon = item.icon,
                                    glowingMedallion = true,
                                    accentBorderColor = BasitColors.RoyalGoldBorder.copy(alpha = 0.55f),
                                    onClick = { onNavigate(item.target) },
                                    modifier = Modifier.weight(1f),
                                    testTag = item.testTag,
                                )
                            }
                        }
                    }
                }
            }

            // Healthy Nutrition Programs horizontal carousel (from healthyProgramsData.ts)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(BasitSpacing.Sm)) {
                    BasitSectionHeader(
                        title = "برامج التغذية الصحية",
                        accentColor = BasitColors.RoyalGold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BasitCatalog.healthyPrograms.forEach { program ->
                            BasitSurfaceCard(
                                modifier = Modifier.width(172.dp),
                                backgroundColor = BasitColors.SurfaceSubtle,
                                borderColor = BasitColors.BorderHairline,
                                contentPadding = 12.dp,
                                onClick = {
                                    onActionMessage("برنامج ${program.nameAr} (${program.calorieRange})")
                                },
                                testTag = "program_${program.id}",
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FitnessCenter,
                                        contentDescription = null,
                                        tint = BasitColors.BurgundyPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = program.nameAr,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BasitColors.BurgundyDeep,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                BasitStatusBadge(
                                    label = program.calorieRange,
                                    tone = BasitBadgeTone.IN_PROGRESS,
                                    showDot = false,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = program.descriptionAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BasitColors.TextSecondary,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Real Catering Meal Packages (from freshWorldData.ts)
        item {
            BasitSectionHeader(
                title = if (searchQuery.isBlank()) "باقات الإعاشة والوجبات الحرارية" else "نتائج البحث (${filteredMeals.size})",
                accentColor = BasitColors.BurgundyPrimary,
            )
        }

        if (filteredMeals.isEmpty()) {
            item {
                BasitSurfaceCard(backgroundColor = BasitColors.SurfaceSubtle) {
                    Text(
                        text = "لا توجد وجبات مطابقة لعبارة البحث.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BasitColors.TextSecondary,
                    )
                }
            }
        } else {
            items(filteredMeals, key = { it.id }) { meal ->
                BasitSurfaceCard(
                    borderColor = BasitColors.BorderHairline,
                    testTag = "meal_card_${meal.id}",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(BasitRadii.Badge)
                                .background(
                                    if (meal.segment == "factory") BasitColors.BurgundySoftContainer
                                    else BasitColors.RoyalGoldSoftContainer,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalDining,
                                contentDescription = null,
                                tint = if (meal.segment == "factory") BasitColors.BurgundyPrimary else BasitColors.RoyalGoldDeep,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meal.nameAr,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BasitColors.TextPrimary,
                            )
                            Text(
                                text = meal.unitAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = BasitColors.RoyalGoldDeep,
                            )
                        }
                        BasitStatusBadge(
                            label = "${meal.priceEgp} ج.م",
                            tone = BasitBadgeTone.ROYAL_GOLD,
                            showDot = false,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = meal.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = BasitColors.TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BasitGoldButton(
                        text = "أضف للطلب",
                        leadingIcon = Icons.Rounded.AddShoppingCart,
                        fillWidth = true,
                        shape = BasitRadii.Badge,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        onClick = { onAddMealOrder(meal) },
                        testTag = "add_meal_${meal.id}",
                    )
                }
            }
        }
    }
}
