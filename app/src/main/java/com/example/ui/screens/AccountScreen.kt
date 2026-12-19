package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasitBrandInfo
import com.example.ui.components.BasitBadgeTone
import com.example.ui.components.BasitGoldButton
import com.example.ui.components.BasitLogoMark
import com.example.ui.components.BasitMenuRow
import com.example.ui.components.BasitSectionHeader
import com.example.ui.components.BasitStatusBadge
import com.example.ui.components.BasitSurfaceCard
import com.example.ui.components.BasitTextField
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitGradients
import com.example.ui.theme.BasitRadii
import com.example.ui.theme.BasitSpacing

private enum class AccountDialog { NONE, EDIT_PROFILE, SUPPORT, ENV_KEYS }

/**
 * Screen 6: حسابي والمنشأة (Account & Establishment) —
 * Synced Platinum member info, National Logistics Company profile,
 * support hotline dialog, and empty env-key placeholders dialog.
 */
@Composable
fun AccountScreen(
    memberNameAr: String,
    storedOrdersCount: Int,
    storedContractsCount: Int,
    cachedMealsCount: Int,
    onMemberNameChange: (String) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeDialog by rememberSaveable { mutableStateOf(AccountDialog.NONE) }
    var draftName by rememberSaveable(memberNameAr) { mutableStateOf(memberNameAr) }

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
        // Profile Header Card synced with Platinum Card
        item {
            BasitSurfaceCard(
                backgroundColor = BasitColors.SurfaceCrisp,
                borderColor = BasitColors.RoyalGoldBorder,
                onClick = {
                    draftName = memberNameAr
                    activeDialog = AccountDialog.EDIT_PROFILE
                },
                testTag = "account_profile_card",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(BasitGradients.RoyalGoldBorder, BasitRadii.Chip)
                            .padding(2.dp)
                            .clip(BasitRadii.Chip)
                            .background(BasitColors.BurgundySoftContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = BasitColors.BurgundyPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = memberNameAr,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = BasitColors.TextPrimary,
                        )
                        Text(
                            text = "${BasitBrandInfo.DEFAULT_MEMBER_ID} • ${BasitBrandInfo.DEFAULT_TIER}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BasitColors.TextSecondary,
                        )
                        BasitStatusBadge(
                            label = BasitBrandInfo.CARD_TAGLINE_AR,
                            tone = BasitBadgeTone.ROYAL_GOLD,
                            showDot = false,
                        )
                    }
                    BasitLogoMark(size = 38.dp)
                }
            }
        }

        // Organization Card
        item {
            BasitSurfaceCard(
                contentPadding = 0.dp,
                backgroundColor = BasitColors.SurfaceSubtle,
                borderColor = BasitColors.BorderHairline,
            ) {
                BasitMenuRow(
                    title = BasitBrandInfo.PARENT_COMPANY_AR,
                    subtitle = BasitBrandInfo.PARENT_COMPANY_EN,
                    icon = Icons.Outlined.Business,
                    iconTint = BasitColors.RoyalGoldDeep,
                    iconBg = BasitColors.RoyalGoldSoftContainer,
                    onClick = { onActionMessage("${BasitBrandInfo.PARENT_COMPANY_AR} — منظومة باسط المتكاملة") },
                    testTag = "account_org_row",
                )
            }
        }

        // Grouped Account & Establishment Menu
        item {
            BasitSectionHeader(
                title = stringResource(R.string.account_section_manage),
                accentColor = BasitColors.BurgundyPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = BasitRadii.Card,
                color = BasitColors.SurfaceCrisp,
                border = BorderStroke(1.dp, BasitColors.BorderHairline),
                shadowElevation = 2.dp,
            ) {
                Column {
                    BasitMenuRow(
                        title = stringResource(R.string.account_personal_info),
                        subtitle = memberNameAr,
                        icon = Icons.Outlined.PersonOutline,
                        onClick = {
                            draftName = memberNameAr
                            activeDialog = AccountDialog.EDIT_PROFILE
                        },
                        testTag = "menu_personal_info",
                    )
                    HorizontalDivider(color = BasitColors.BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    BasitMenuRow(
                        title = stringResource(R.string.account_company_contracts),
                        subtitle = "Room DB: $storedOrdersCount طلب • $storedContractsCount عقد • $cachedMealsCount وجبة",
                        icon = Icons.Outlined.Description,
                        onClick = {
                            onActionMessage("قاعدة بيانات Room نشطة: $storedOrdersCount طلب و $storedContractsCount عقد")
                        },
                        testTag = "menu_company_contracts",
                    )
                    HorizontalDivider(color = BasitColors.BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    BasitMenuRow(
                        title = stringResource(R.string.account_invoices),
                        icon = Icons.Outlined.Receipt,
                        onClick = { onActionMessage("الفواتير والمدفوعات — جاهز لربط Fawry") },
                        testTag = "menu_invoices",
                    )
                    HorizontalDivider(color = BasitColors.BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    BasitMenuRow(
                        title = stringResource(R.string.account_support),
                        subtitle = "الخط الساخن: ${BasitBrandInfo.HOTLINE}",
                        icon = Icons.Outlined.HeadsetMic,
                        onClick = { activeDialog = AccountDialog.SUPPORT },
                        testTag = "menu_support",
                    )
                    HorizontalDivider(color = BasitColors.BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    BasitMenuRow(
                        title = "إعدادات المفاتيح والبيئة",
                        subtitle = "أماكن فارغة في .env.example",
                        icon = Icons.Outlined.Key,
                        onClick = { activeDialog = AccountDialog.ENV_KEYS },
                        testTag = "menu_env_keys",
                    )
                    HorizontalDivider(color = BasitColors.BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    BasitMenuRow(
                        title = stringResource(R.string.account_settings),
                        icon = Icons.Outlined.Settings,
                        onClick = { onActionMessage("إعدادات التطبيق واللغة (RTL)") },
                        testTag = "menu_settings",
                    )
                }
            }
        }

        // Logout row
        item {
            BasitSurfaceCard(
                contentPadding = 0.dp,
                backgroundColor = BasitColors.BurgundySoftContainer.copy(alpha = 0.6f),
                borderColor = BasitColors.BurgundyMutedContainer,
            ) {
                BasitMenuRow(
                    title = stringResource(R.string.account_logout),
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    iconTint = BasitColors.BurgundyPrimary,
                    iconBg = BasitColors.BackgroundWhite,
                    titleColor = BasitColors.BurgundyPrimary,
                    showChevron = false,
                    onClick = { onActionMessage("تم تجهيز زر تسجيل الخروج للربط بالمصادقة") },
                    testTag = "menu_logout",
                )
            }
        }

        item {
            Text(
                text = "${BasitBrandInfo.WEBSITE} • ${BasitBrandInfo.HOTLINE} • ${BasitBrandInfo.EMAIL}",
                style = MaterialTheme.typography.bodySmall,
                color = BasitColors.TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }

    when (activeDialog) {
        AccountDialog.EDIT_PROFILE -> {
            AlertDialog(
                onDismissRequest = { activeDialog = AccountDialog.NONE },
                containerColor = BasitColors.BackgroundWhite,
                title = {
                    Text(
                        text = "تعديل بيانات العضو",
                        style = MaterialTheme.typography.titleLarge,
                        color = BasitColors.BurgundyDeep,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BasitTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            label = "الاسم الكامل",
                            testTag = "edit_name_input",
                        )
                    }
                },
                confirmButton = {
                    BasitGoldButton(
                        text = "حفظ",
                        onClick = {
                            if (draftName.isNotBlank()) {
                                onMemberNameChange(draftName.trim())
                                onActionMessage("تم تحديث اسم العضو")
                            }
                            activeDialog = AccountDialog.NONE
                        },
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    )
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = AccountDialog.NONE }) {
                        Text("إلغاء", color = BasitColors.TextSecondary)
                    }
                },
            )
        }

        AccountDialog.SUPPORT -> {
            AlertDialog(
                onDismissRequest = { activeDialog = AccountDialog.NONE },
                containerColor = BasitColors.BackgroundWhite,
                title = {
                    Text(
                        text = "الدعم الفني وخدمة العملاء",
                        style = MaterialTheme.typography.titleLarge,
                        color = BasitColors.BurgundyDeep,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الخط الساخن: ${BasitBrandInfo.HOTLINE}", color = BasitColors.TextPrimary)
                        Text("البريد الإلكتروني: ${BasitBrandInfo.EMAIL}", color = BasitColors.TextPrimary)
                        Text("الموقع الرسمي: ${BasitBrandInfo.WEBSITE}", color = BasitColors.TextPrimary)
                        Text(
                            BasitBrandInfo.PARENT_COMPANY_AR,
                            style = MaterialTheme.typography.bodySmall,
                            color = BasitColors.TextSecondary,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = AccountDialog.NONE }) {
                        Text("إغلاق", color = BasitColors.BurgundyPrimary)
                    }
                },
            )
        }

        AccountDialog.ENV_KEYS -> {
            AlertDialog(
                onDismissRequest = { activeDialog = AccountDialog.NONE },
                containerColor = BasitColors.BackgroundWhite,
                title = {
                    Text(
                        text = "مفاتيح البيئة المطلوبة (.env.example)",
                        style = MaterialTheme.typography.titleLarge,
                        color = BasitColors.BurgundyDeep,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            "GEMINI_API_KEY",
                            "FAWRY_MERCHANT_CODE",
                            "FAWRY_SECURITY_KEY",
                            "SESSION_SECRET",
                            "SANDBOX_HMAC_SECRET",
                            "OWNER_SETUP_SECRET",
                            "GMAIL_SMTP_USER",
                            "GMAIL_SMTP_APP_PASSWORD",
                            "OTP_FROM_EMAIL",
                        ).forEach { key ->
                            Text(
                                text = "• $key (فارغ)",
                                style = MaterialTheme.typography.bodySmall,
                                color = BasitColors.TextPrimary,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = AccountDialog.NONE }) {
                        Text("تم", color = BasitColors.BurgundyPrimary)
                    }
                },
            )
        }

        AccountDialog.NONE -> Unit
    }
}
