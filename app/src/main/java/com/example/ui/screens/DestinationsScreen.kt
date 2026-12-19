package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasitCatalog
import com.example.data.BasitSector
import com.example.ui.components.BasitBadgeTone
import com.example.ui.components.BasitBurgundyButton
import com.example.ui.components.BasitGoldButton
import com.example.ui.components.BasitHeroBannerCard
import com.example.ui.components.BasitSectionHeader
import com.example.ui.components.BasitStatusBadge
import com.example.ui.components.BasitSurfaceCard
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitGradients
import com.example.ui.theme.BasitRadii
import com.example.ui.theme.BasitSpacing

/**
 * Screen 2: الوجهات والقطاعات (Destinations & Sectors) —
 * Official Umrah poster, Sports Academies, interactive B2B industrial zones,
 * and full 12-sector directory ported from phase1Sectors.ts.
 */
@Composable
fun DestinationsScreen(
    onRequestSectorContract: (BasitSector, String) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedZoneId by rememberSaveable { mutableStateOf(BasitCatalog.industrialLocations.first().id) }
    val selectedZoneLabel = BasitCatalog.industrialLocations
        .firstOrNull { it.id == selectedZoneId }?.labelAr
        ?: BasitCatalog.industrialLocations.first().labelAr

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BasitColors.BackgroundWhite),
        contentPadding = PaddingValues(
            horizontal = BasitSpacing.ScreenHorizontal,
            vertical = BasitSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(BasitSpacing.Md),
    ) {
        item {
            Text(
                text = stringResource(R.string.destinations_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = BasitColors.TextSecondary,
            )
        }

        // Stadiums & Academies Feature Banner
        item {
            BasitHeroBannerCard(
                brush = BasitGradients.EmeraldSector,
                minHeight = 160.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BasitStatusBadge(
                            label = stringResource(R.string.dest_stadiums_tag),
                            tone = BasitBadgeTone.ROYAL_GOLD,
                            showDot = false,
                        )
                        Text(
                            text = stringResource(R.string.dest_stadiums_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(R.string.dest_stadiums_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        BasitGoldButton(
                            text = stringResource(R.string.action_order_now),
                            onClick = {
                                val stadium = BasitCatalog.sectors.first { it.id == "stadiums" }
                                onRequestSectorContract(stadium, selectedZoneLabel)
                            },
                            shape = BasitRadii.Chip,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 9.dp),
                            testTag = "dest_stadiums_cta",
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = BasitRadii.Card,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.size(74.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SportsSoccer,
                                contentDescription = null,
                                tint = BasitColors.RoyalGoldLight,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }
                }
            }
        }

        // Authentic Year-round Umrah Poster from GitHub repo
        item {
            BasitSurfaceCard(
                contentPadding = 0.dp,
                borderColor = BasitColors.RoyalGoldBorder,
                elevation = 5.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.basit_umrah_poster),
                        contentDescription = stringResource(R.string.dest_umrah_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        BasitColors.BurgundyWine.copy(alpha = 0.88f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BasitStatusBadge(
                            label = stringResource(R.string.dest_umrah_tag),
                            tone = BasitBadgeTone.ROYAL_GOLD,
                            showDot = false,
                        )
                        Text(
                            text = "عمرة طوال العام مع تطبيق باسط",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                        BasitBurgundyButton(
                            text = stringResource(R.string.dest_umrah_cta),
                            onClick = {
                                val umrah = BasitCatalog.sectors.first { it.id == "umrah" }
                                onRequestSectorContract(umrah, selectedZoneLabel)
                            },
                            brush = BasitGradients.GlowingBurgundyVibrant,
                            shape = BasitRadii.Chip,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            testTag = "dest_umrah_cta",
                        )
                    }
                }
            }
        }

        // B2B Industrial Zones (from freshWorldData.ts)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(BasitSpacing.Xs)) {
                BasitSectionHeader(
                    title = "نطاقات التغطية والمناطق الصناعية",
                    accentColor = BasitColors.RoyalGold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BasitCatalog.industrialLocations.forEach { zone ->
                        val selected = zone.id == selectedZoneId
                        Surface(
                            shape = BasitRadii.Chip,
                            color = if (selected) BasitColors.BurgundyPrimary else BasitColors.SurfaceSubtle,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selected) BasitColors.BurgundyPrimary else BasitColors.BorderStrong,
                            ),
                            onClick = {
                                selectedZoneId = zone.id
                                onActionMessage("تم اختيار نطاق: ${zone.labelAr}")
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (selected) BasitColors.RoyalGoldLight else BasitColors.BurgundyPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = zone.labelAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else BasitColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full 12-Sector Directory (ported from phase1Sectors.ts)
        item {
            BasitSectionHeader(
                title = "القطاعات والبرامج المتوفرة (${BasitCatalog.sectors.size})",
                accentColor = BasitColors.BurgundyPrimary,
            )
        }

        BasitCatalog.sectors.chunked(2).forEach { rowItems ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEach { sector ->
                        BasitSurfaceCard(
                            modifier = Modifier.weight(1f),
                            onClick = { onRequestSectorContract(sector, selectedZoneLabel) },
                            testTag = "sector_${sector.id}",
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(BasitRadii.Badge)
                                    .background(sector.iconBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = sector.icon,
                                    contentDescription = null,
                                    tint = sector.iconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            BasitStatusBadge(
                                label = sector.badgeAr,
                                tone = BasitBadgeTone.IN_PROGRESS,
                                showDot = false,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = sector.titleAr,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BasitColors.TextPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = sector.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = BasitColors.TextSecondary,
                                maxLines = 2,
                            )
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
