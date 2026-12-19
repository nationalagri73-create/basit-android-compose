package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasitOrderItem
import com.example.data.OrderCategory
import com.example.data.OrderStatus
import com.example.ui.components.BasitBadgeTone
import com.example.ui.components.BasitFilterTabRow
import com.example.ui.components.BasitGoldButton
import com.example.ui.components.BasitSectionHeader
import com.example.ui.components.BasitStatusBadge
import com.example.ui.components.BasitSurfaceCard
import com.example.ui.components.BasitTextField
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitRadii
import com.example.ui.theme.BasitSpacing

/**
 * Screen 3: طلباتي والتوريدات (My Orders & Supplies) —
 * Fully backed by Room SQLite database with create, status cycle, quantity stepper, and delete.
 */
@Composable
fun OrdersScreen(
    orders: List<BasitOrderItem>,
    onCreateOrder: (
        titleAr: String,
        category: OrderCategory,
        zone: String?,
        unitPriceEgp: Int?,
        quantity: Int,
        notes: String?,
    ) -> Unit,
    onAdvanceStatus: (BasitOrderItem) -> Unit,
    onQuantityChange: (Long, Int) -> Unit,
    onDeleteOrder: (BasitOrderItem) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }

    val mealsCount = orders.count { it.category == OrderCategory.MEALS }
    val suppliesCount = orders.count { it.category == OrderCategory.SUPPLIES }
    val contractsCount = orders.count { it.category == OrderCategory.CONTRACTS }

    val tabs = listOf(
        "الكل (${orders.size})",
        "وجبات ($mealsCount)",
        "توريدات ($suppliesCount)",
        "عقود ($contractsCount)",
    )

    val visibleItems = when (selectedTab) {
        1 -> orders.filter { it.category == OrderCategory.MEALS }
        2 -> orders.filter { it.category == OrderCategory.SUPPLIES }
        3 -> orders.filter { it.category == OrderCategory.CONTRACTS }
        else -> orders
    }

    val pricedTotal = visibleItems.sumOf { (it.priceEgp ?: 0) * it.quantity }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BasitColors.BackgroundWhite),
        contentPadding = PaddingValues(
            horizontal = BasitSpacing.ScreenHorizontal,
            vertical = BasitSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(BasitSpacing.Sm),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.orders_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BasitColors.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = BasitRadii.Chip,
                    color = BasitColors.StatusDeliveredBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = BasitColors.StatusDeliveredContent,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Room DB",
                            style = MaterialTheme.typography.labelSmall,
                            color = BasitColors.StatusDeliveredContent,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            BasitGoldButton(
                text = "طلب توريد أو إعاشة جديد",
                leadingIcon = Icons.Rounded.Add,
                fillWidth = true,
                onClick = { showCreateDialog = true },
                testTag = "create_supply_order_button",
            )
            Spacer(modifier = Modifier.height(10.dp))
            BasitFilterTabRow(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it },
                testTagPrefix = "orders_tab",
            )
            Spacer(modifier = Modifier.height(12.dp))
            BasitSurfaceCard(
                backgroundColor = BasitColors.SurfaceSubtle,
                borderColor = BasitColors.RoyalGoldBorder,
                contentPadding = 14.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "إجمالي العناصر المحفوظة",
                            style = MaterialTheme.typography.labelSmall,
                            color = BasitColors.TextSecondary,
                        )
                        Text(
                            text = "${visibleItems.size} طلب / عقد",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BasitColors.BurgundyDeep,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "قيمة الطلبات المسعّرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = BasitColors.TextSecondary,
                        )
                        Text(
                            text = "$pricedTotal ج.م",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = BasitColors.RoyalGoldDeep,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            BasitSectionHeader(
                title = stringResource(R.string.orders_section_label),
                accentColor = BasitColors.RoyalGold,
            )
        }

        if (visibleItems.isEmpty()) {
            item {
                BasitSurfaceCard(
                    backgroundColor = BasitColors.SurfaceSubtle,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = BasitColors.TextTertiary,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = stringResource(R.string.orders_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = BasitColors.TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(visibleItems, key = { it.id }) { item ->
                val tone = when (item.status) {
                    OrderStatus.DELIVERED -> BasitBadgeTone.DELIVERED
                    OrderStatus.IN_PROGRESS -> BasitBadgeTone.IN_PROGRESS
                    OrderStatus.UNDER_REVIEW -> BasitBadgeTone.UNDER_REVIEW
                }
                val icon = when (item.category) {
                    OrderCategory.MEALS -> Icons.Rounded.LocalDining
                    OrderCategory.SUPPLIES -> Icons.Rounded.Inventory2
                    OrderCategory.CONTRACTS -> Icons.Rounded.Description
                }
                val lineTotal = item.priceEgp?.let { it * item.quantity }
                BasitSurfaceCard(
                    onClick = { onActionMessage("${item.titleAr} • ${item.referenceCode}") },
                    testTag = "order_card_${item.id}",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(BasitRadii.Badge)
                                .background(tone.container),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tone.content,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.titleAr,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BasitColors.TextPrimary,
                            )
                            Text(
                                text = item.metaAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = BasitColors.TextSecondary,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteOrder(item) },
                            modifier = Modifier.testTag("delete_order_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "حذف الطلب",
                                tint = BasitColors.BurgundyPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (!item.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ملاحظات: ${item.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BasitColors.TextSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = BasitColors.BorderHairline, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Quantity stepper with 48.dp touch targets
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    if (item.quantity > 1) onQuantityChange(item.roomId, item.quantity - 1)
                                },
                                modifier = Modifier.testTag("qty_minus_${item.id}"),
                            ) {
                                Surface(
                                    shape = BasitRadii.Badge,
                                    color = BasitColors.SurfaceField,
                                    border = BorderStroke(1.dp, BasitColors.BorderStrong),
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "تقليل الكمية",
                                            tint = BasitColors.BurgundyDeep,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = BasitColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            IconButton(
                                onClick = { onQuantityChange(item.roomId, item.quantity + 1) },
                                modifier = Modifier.testTag("qty_plus_${item.id}"),
                            ) {
                                Surface(
                                    shape = BasitRadii.Badge,
                                    color = BasitColors.RoyalGoldSoftContainer,
                                    border = BorderStroke(1.dp, BasitColors.RoyalGoldBorder),
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "زيادة الكمية",
                                            tint = BasitColors.RoyalGoldDeep,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            if (lineTotal != null) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$lineTotal ج.م",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BasitColors.RoyalGoldDeep,
                                )
                            }
                        }

                        // Tappable status pill cycles status directly in Room
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cycle_status_${item.id}")
                                .clickable(role = Role.Button) { onAdvanceStatus(item) },
                            contentAlignment = Alignment.Center,
                        ) {
                            BasitStatusBadge(
                                label = item.status.labelAr,
                                tone = tone,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateSupplyOrderDialog(
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, category, zone, price, qty, notes ->
                onCreateOrder(title, category, zone, price, qty, notes)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun CreateSupplyOrderDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, OrderCategory, String?, Int?, Int, String?) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var zone by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var qtyText by rememberSaveable { mutableStateOf("1") }
    var notes by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(OrderCategory.SUPPLIES) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BasitColors.BackgroundWhite,
        title = {
            Text(
                text = "إنشاء طلب توريد / إعاشة",
                style = MaterialTheme.typography.titleLarge,
                color = BasitColors.BurgundyDeep,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BasitTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "اسم الطلب أو التوريد *",
                    testTag = "new_order_title_input",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OrderCategory.entries.forEach { cat ->
                        val active = cat == selectedCategory
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable(role = Role.RadioButton) { selectedCategory = cat },
                            shape = BasitRadii.Chip,
                            color = if (active) BasitColors.BurgundyPrimary else BasitColors.SurfaceSubtle,
                            border = BorderStroke(
                                1.dp,
                                if (active) BasitColors.BurgundyPrimary else BasitColors.BorderStrong,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = cat.labelAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) BasitColors.OnBurgundy else BasitColors.TextSecondary,
                                )
                            }
                        }
                    }
                }
                BasitTextField(
                    value = zone,
                    onValueChange = { zone = it },
                    label = "منطقة التوصيل (مثال: مدينة بدر)",
                    testTag = "new_order_zone_input",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("السعر (ج.م)", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = BasitRadii.Input,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BasitColors.BurgundyPrimary,
                            unfocusedBorderColor = BasitColors.BorderStrong,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_order_price_input"),
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit) },
                        label = { Text("الكمية", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = BasitRadii.Input,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BasitColors.BurgundyPrimary,
                            unfocusedBorderColor = BasitColors.BorderStrong,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_order_qty_input"),
                    )
                }
                BasitTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "ملاحظات التوريد (اختياري)",
                    testTag = "new_order_notes_input",
                )
            }
        },
        confirmButton = {
            BasitGoldButton(
                text = "حفظ في Room",
                onClick = {
                    if (title.isNotBlank()) {
                        onSubmit(
                            title,
                            selectedCategory,
                            zone.ifBlank { null },
                            priceText.toIntOrNull(),
                            qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            notes.ifBlank { null },
                        )
                    }
                },
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                testTag = "save_new_order_button",
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = BasitColors.TextSecondary)
            }
        },
    )
}
