package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasitBrandInfo
import com.example.data.BasitCatalog
import com.example.ui.components.BasitBadgeTone
import com.example.ui.components.BasitGoldButton
import com.example.ui.components.BasitOutlinedButton
import com.example.ui.components.BasitSectionHeader
import com.example.ui.components.BasitServiceTile
import com.example.ui.components.BasitStatusBadge
import com.example.ui.components.BasitSurfaceCard
import com.example.ui.components.BasitTextField
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitGradients
import com.example.ui.theme.BasitRadii
import com.example.ui.theme.BasitSpacing

/**
 * Screen 4: بطاقتي (My Card) —
 * Official 3D Flip Platinum Benefits Card (Front & QR Back images),
 * activation code flow + royal gold "فعل الكارت" button, and real card privileges.
 */
@Composable
fun CardScreen(
    memberNameAr: String,
    isActivated: Boolean,
    savedActivationCode: String,
    onToggleActivated: (Boolean, String) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showBackFace by rememberSaveable { mutableStateOf(false) }
    var activationCode by rememberSaveable(savedActivationCode) { mutableStateOf(savedActivationCode) }

    val flipRotation by animateFloatAsState(
        targetValue = if (showBackFace) 180f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "card_flip_rotation",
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.card_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BasitColors.TextSecondary,
                    )
                    Text(
                        text = "$memberNameAr • ${BasitBrandInfo.DEFAULT_MEMBER_ID}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BasitColors.BurgundyPrimary,
                    )
                }
                BasitStatusBadge(
                    label = if (isActivated) "مفعّل • PLATINUM" else "جاهز للتفعيل",
                    tone = if (isActivated) BasitBadgeTone.DELIVERED else BasitBadgeTone.ROYAL_GOLD,
                )
            }
        }

        // Authentic Official Front/Back Platinum Card with 3D Flip Animation
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.57f)
                    .graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 14f * density
                    }
                    .shadow(
                        elevation = 14.dp,
                        shape = BasitRadii.DigitalCard,
                        ambientColor = BasitColors.BurgundyDeep.copy(alpha = 0.35f),
                        spotColor = BasitColors.BurgundyGlow.copy(alpha = 0.35f),
                    )
                    .background(BasitGradients.RoyalGoldBorder, BasitRadii.DigitalCard)
                    .padding(1.8.dp)
                    .clip(BasitRadii.DigitalCard)
                    .clickable(role = Role.Button) { showBackFace = !showBackFace },
            ) {
                if (flipRotation <= 90f) {
                    Image(
                        painter = painterResource(id = R.drawable.basit_card_front),
                        contentDescription = "الوجه الأمامي لبطاقة باسط البلاتينية",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.basit_card_back),
                        contentDescription = "الوجه الخلفي لبطاقة باسط ورمز QR",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f },
                    )
                }
            }
        }

        // Flip Face Control Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BasitOutlinedButton(
                    text = if (showBackFace) "عرض الوجه الأمامي" else "عرض الوجه الخلفي (QR)",
                    leadingIcon = if (showBackFace) Icons.Rounded.Flip else Icons.Rounded.QrCode2,
                    onClick = { showBackFace = !showBackFace },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "flip_card_button",
                )
            }
        }

        // Activation Code Field + Primary Royal Gold "فعل الكارت" CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isActivated) {
                    BasitTextField(
                        value = activationCode,
                        onValueChange = { activationCode = it },
                        label = "كود الموظف / التفعيل (اختياري)",
                        leadingIcon = Icons.Rounded.CreditCard,
                        testTag = "card_activation_code_input",
                    )
                }
                AnimatedContent(
                    targetState = isActivated,
                    label = "card_activate_toggle",
                ) { activated ->
                    BasitGoldButton(
                        text = if (activated) "تم تفعيل الكارت • إيقاف مؤقت" else stringResource(R.string.action_activate_card),
                        leadingIcon = if (activated) Icons.Rounded.CheckCircle else Icons.Rounded.CreditCard,
                        fillWidth = true,
                        onClick = {
                            val next = !activated
                            onToggleActivated(next, activationCode)
                        },
                        testTag = "activate_card_button",
                    )
                }
            }
        }

        // 3 Glowing Medallion Feature Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(BasitSpacing.Sm)) {
                BasitSectionHeader(
                    title = stringResource(R.string.card_features_title),
                    accentColor = BasitColors.BurgundyPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BasitServiceTile(
                        title = stringResource(R.string.card_feat_discounts),
                        icon = Icons.Rounded.Percent,
                        glowingMedallion = true,
                        accentBorderColor = BasitColors.RoyalGoldBorder.copy(alpha = 0.55f),
                        onClick = { onActionMessage("خصم 10% على الوجبات والباقات الموسمية") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_feature_discounts",
                    )
                    BasitServiceTile(
                        title = stringResource(R.string.card_feat_rewards),
                        icon = Icons.Rounded.CardGiftcard,
                        glowingMedallion = true,
                        accentBorderColor = BasitColors.RoyalGoldBorder.copy(alpha = 0.55f),
                        onClick = { onActionMessage("مزايا ومكافآت حصرية للشركات المتعاقدة") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_feature_rewards",
                    )
                    BasitServiceTile(
                        title = stringResource(R.string.card_feat_points),
                        icon = Icons.Rounded.Stars,
                        glowingMedallion = true,
                        accentBorderColor = BasitColors.RoyalGoldBorder.copy(alpha = 0.55f),
                        onClick = { onActionMessage("نظام النقاط جاهز للربط بالخادم") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_feature_points",
                    )
                }
            }
        }

        // Real 3x2 Benefits List from the back of the official Platinum Card
        item {
            BasitSurfaceCard(
                backgroundColor = BasitColors.SurfaceSubtle,
                borderColor = BasitColors.RoyalGoldBorder,
            ) {
                Text(
                    text = "مزايا حامل بطاقة باسط البلاتينية",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BasitColors.BurgundyDeep,
                )
                Spacer(modifier = Modifier.height(10.dp))
                BasitCatalog.cardBackBenefits.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { benefit ->
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = BasitColors.RoyalGoldDeep,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = benefit,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = BasitColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = BasitColors.BorderHairline)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = BasitColors.BurgundyPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "خدمة العملاء: ${BasitBrandInfo.HOTLINE}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BasitColors.BurgundyDeep,
                        )
                    }
                    Surface(
                        shape = BasitRadii.Chip,
                        color = BasitColors.RoyalGoldSoftContainer,
                    ) {
                        Text(
                            text = BasitBrandInfo.WEBSITE,
                            style = MaterialTheme.typography.labelSmall,
                            color = BasitColors.RoyalGoldDeep,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
