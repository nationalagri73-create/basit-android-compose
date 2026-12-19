package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.BasitBrandInfo
import com.example.data.BasitOrderItem
import com.example.data.CateringMealPackage
import com.example.data.OrderCategory
import com.example.data.OrderStatus

/**
 * Room table for managing BASIT catering, supply, and contract orders locally.
 */
@Entity(
    tableName = "supply_orders",
    indices = [
        Index(value = ["reference_code"], unique = true),
        Index(value = ["category"]),
        Index(value = ["status"]),
    ],
)
data class SupplyOrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "reference_code")
    val referenceCode: String,
    @ColumnInfo(name = "title_ar")
    val titleAr: String,
    @ColumnInfo(name = "meta_ar")
    val metaAr: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "status")
    val status: String,
    @ColumnInfo(name = "status_label_ar")
    val statusLabelAr: String,
    @ColumnInfo(name = "unit_price_egp")
    val unitPriceEgp: Int? = null,
    @ColumnInfo(name = "quantity")
    val quantity: Int = 1,
    @ColumnInfo(name = "delivery_zone")
    val deliveryZone: String? = null,
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    @ColumnInfo(name = "created_at_ms")
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

/**
 * Room table for B2B catering and supply contracts linked to industrial zones.
 */
@Entity(
    tableName = "catering_contracts",
    indices = [
        Index(value = ["contract_ref"], unique = true),
        Index(value = ["status"]),
    ],
)
data class CateringContractEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "contract_ref")
    val contractRef: String,
    @ColumnInfo(name = "sector_id")
    val sectorId: String,
    @ColumnInfo(name = "sector_title_ar")
    val sectorTitleAr: String,
    @ColumnInfo(name = "industrial_zone")
    val industrialZone: String,
    @ColumnInfo(name = "daily_meals_target")
    val dailyMealsTarget: Int = 0,
    @ColumnInfo(name = "status")
    val status: String = "PENDING_REVIEW",
    @ColumnInfo(name = "created_at_ms")
    val createdAtEpochMs: Long = System.currentTimeMillis(),
)

/**
 * Singleton Room table storing the active local member profile & Platinum card state.
 */
@Entity(tableName = "member_profile")
data class MemberProfileEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    @ColumnInfo(name = "member_name_ar")
    val memberNameAr: String = BasitBrandInfo.DEFAULT_MEMBER_NAME_AR,
    @ColumnInfo(name = "member_name_en")
    val memberNameEn: String = BasitBrandInfo.DEFAULT_MEMBER_NAME_EN,
    @ColumnInfo(name = "member_id")
    val memberId: String = BasitBrandInfo.DEFAULT_MEMBER_ID,
    @ColumnInfo(name = "tier")
    val tier: String = BasitBrandInfo.DEFAULT_TIER,
    @ColumnInfo(name = "card_activated")
    val cardActivated: Boolean = false,
    @ColumnInfo(name = "activation_code")
    val activationCode: String = "",
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

/**
 * Room table caching the BASIT catering meal packages catalog for offline access.
 */
@Entity(
    tableName = "meal_catalog",
    indices = [Index(value = ["segment"])],
)
data class MealCatalogEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "segment")
    val segment: String,
    @ColumnInfo(name = "name_ar")
    val nameAr: String,
    @ColumnInfo(name = "subtitle_ar")
    val subtitleAr: String,
    @ColumnInfo(name = "unit_ar")
    val unitAr: String,
    @ColumnInfo(name = "price_egp")
    val priceEgp: Int,
)

/**
 * Clean mappers between Room entities and UI domain models.
 */
fun SupplyOrderEntity.toUiModel(): BasitOrderItem {
    val mappedCategory = runCatching { OrderCategory.valueOf(category) }.getOrDefault(OrderCategory.SUPPLIES)
    val mappedStatus = runCatching { OrderStatus.valueOf(status) }.getOrDefault(OrderStatus.UNDER_REVIEW)
    return BasitOrderItem(
        id = id.toString(),
        roomId = id,
        titleAr = titleAr,
        metaAr = metaAr,
        priceEgp = unitPriceEgp,
        quantity = quantity.coerceAtLeast(1),
        deliveryZone = deliveryZone,
        notes = notes,
        statusLabelAr = statusLabelAr,
        status = mappedStatus,
        category = mappedCategory,
        referenceCode = referenceCode,
    )
}

fun MealCatalogEntity.toDomainModel(): CateringMealPackage = CateringMealPackage(
    id = id,
    segment = segment,
    nameAr = nameAr,
    subtitleAr = subtitleAr,
    unitAr = unitAr,
    priceEgp = priceEgp,
)

fun CateringMealPackage.toEntity(): MealCatalogEntity = MealCatalogEntity(
    id = id,
    segment = segment,
    nameAr = nameAr,
    subtitleAr = subtitleAr,
    unitAr = unitAr,
    priceEgp = priceEgp,
)
