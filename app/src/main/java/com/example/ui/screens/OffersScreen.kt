package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasitCatalog
import com.example.data.ExclusivePromoProduct
import com.example.ui.components.BasitBadgeTone
import com.example.ui.components.BasitBurgundyButton
import com.example.ui.components.BasitGoldButton
import com.example.ui.components.BasitOutlinedButton
import com.example.ui.components.BasitSectionHeader
import com.example.ui.components.BasitStatusBadge
import com.example.ui.components.BasitSurfaceCard
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitRadii
import com.example.ui.theme.BasitSpacing

/**
 * Screen 5: العروض والمزايا (Offers & Deals) —
 * Authentic Friday Exclusive Poster, real 10% discounted products with clipboard copy,
 * and seasonal/entertainment benefit catalog.
 */
@Composable
fun OffersScreen(
    onAddPromoOrder: (ExclusivePromoProduct) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val copyCode: (String) -> Unit = { code ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("BASIT Promo Code", code))
        onActionMessage("تم نسخ الكود: $code")
    }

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
            Text(
                text = stringResource(R.string.offers_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = BasitColors.TextSecondary,
            )
        }

        // Authentic Friday Exclusive Offer Poster from GitHub repo
        item {
            BasitSurfaceCard(
                contentPadding = 0.dp,
                borderColor = BasitColors.RoyalGoldBorder,
                elevation = 6.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.basit_friday_poster),
                        contentDescription = "عرض باسط الحصري كل يوم جمعة",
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
                                        BasitColors.BurgundyWine.copy(alpha = 0.85f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        BasitStatusBadge(
                            label = "عرض حصري كل يوم جمعة • خصم 10%",
                            tone = BasitBadgeTone.ROYAL_GOLD,
                            showDot = false,
                        )
                        Text(
                            text = "تمر الوادي • عسل بالمكسرات • زعفران إيراني",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Real Friday Exclusive Products with 10% Discount Calculation
        item {
            BasitSectionHeader(
                title = stringResource(R.string.offers_friday_section),
                accentColor = BasitColors.RoyalGold,
            )
        }

        items(BasitCatalog.exclusiveFridayProducts, key = { it.id }) { product ->
            BasitSurfaceCard(
                borderColor = product.accentColor.copy(alpha = 0.65f),
                testTag = "offer_product_${product.id}",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(BasitRadii.Badge)
                            .background(product.accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = BasitColors.BurgundyDeep,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.titleAr,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BasitColors.TextPrimary,
                        )
                        Text(
                            text = product.weightAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = BasitColors.RoyalGoldDeep,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${product.originalPriceEgp} ج.م",
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = BasitColors.TextTertiary,
                        )
                        Text(
                            text = "${product.discountedPriceEgp} ج.م",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = BasitColors.BurgundyPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.subtitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = BasitColors.TextSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BasitGoldButton(
                        text = "اطلب بالخصم",
                        leadingIcon = Icons.Rounded.AddShoppingCart,
                        shape = BasitRadii.Badge,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        onClick = { onAddPromoOrder(product) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_${product.id}",
                    )
                    BasitOutlinedButton(
                        text = product.promoCode,
                        leadingIcon = Icons.Rounded.ContentCopy,
                        shape = BasitRadii.Badge,
                        onClick = { copyCode(product.promoCode) },
                        testTag = "copy_${product.id}",
                    )
                }
            }
        }

        // Real Seasonal & Entertainment Offers (basetBenefitsData.ts)
        item {
            BasitSectionHeader(
                title = stringResource(R.string.offers_major_section),
                accentColor = BasitColors.BurgundyPrimary,
            )
        }

        BasitCatalog.seasonalOffers.chunked(2).forEach { pair ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { offer ->
                        BasitSurfaceCard(
                            modifier = Modifier.weight(1f),
                            backgroundColor = BasitColors.SurfaceSubtle,
                            borderColor = BasitColors.BorderHairline,
                            onClick = { onActionMessage("${offer.titleAr} — ${offer.badgeAr}") },
                            testTag = "seasonal_${offer.id}",
                        ) {
                            BasitStatusBadge(
                                label = offer.badgeAr,
                                tone = BasitBadgeTone.BURGUNDY,
                                showDot = false,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = offer.titleAr,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = BasitColors.BurgundyDeep,
                                maxLines = 2,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = offer.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = BasitColors.TextSecondary,
                                maxLines = 3,
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            BasitBurgundyButton(
                text = "استفد بخصم 10% في جميع العروض الموسمية",
                fillWidth = true,
                onClick = { onActionMessage("الخصم مخصص للعاملين والمتعاقدين مع الوطنية اللوجستية") },
            )
        }
    }
}
