package com.example.data.repository

import com.example.data.BasitBrandInfo
import com.example.data.BasitCatalog
import com.example.data.BasitOrderItem
import com.example.data.BasitSector
import com.example.data.CateringMealPackage
import com.example.data.ExclusivePromoProduct
import com.example.data.OrderCategory
import com.example.data.OrderStatus
import com.example.data.local.CateringContractDao
import com.example.data.local.CateringContractEntity
import com.example.data.local.MealCatalogDao
import com.example.data.local.MemberProfileDao
import com.example.data.local.MemberProfileEntity
import com.example.data.local.SupplyOrderDao
import com.example.data.local.SupplyOrderEntity
import com.example.data.local.toDomainModel
import com.example.data.local.toEntity
import com.example.data.local.toUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository abstracting BASIT Room DAOs from ViewModel & Compose UI.
 */
class BasitLocalRepository(
    private val supplyOrderDao: SupplyOrderDao,
    private val contractDao: CateringContractDao,
    private val profileDao: MemberProfileDao,
    private val mealCatalogDao: MealCatalogDao,
) {
    val allOrders: Flow<List<BasitOrderItem>> =
        supplyOrderDao.observeAllOrders().map { rows -> rows.map { it.toUiModel() } }

    val allContracts: Flow<List<CateringContractEntity>> =
        contractDao.observeAllContracts()

    val memberProfile: Flow<MemberProfileEntity> =
        profileDao.observeProfile().map { it ?: MemberProfileEntity() }

    val mealCatalog: Flow<List<CateringMealPackage>> =
        mealCatalogDao.observeAllMeals().map { rows -> rows.map { it.toDomainModel() } }

    /**
     * Idempotently seeds initial BASIT tables on first launch.
     */
    suspend fun ensureSeeded() {
        if (mealCatalogDao.countMealsOnce() == 0) {
            mealCatalogDao.upsertMeals(BasitCatalog.mealPackages.map { it.toEntity() })
        }

        if (profileDao.getProfileOnce() == null) {
            profileDao.upsertProfile(
                MemberProfileEntity(
                    id = MemberProfileEntity.SINGLETON_ID,
                    memberNameAr = BasitBrandInfo.DEFAULT_MEMBER_NAME_AR,
                    memberNameEn = BasitBrandInfo.DEFAULT_MEMBER_NAME_EN,
                    memberId = BasitBrandInfo.DEFAULT_MEMBER_ID,
                    tier = BasitBrandInfo.DEFAULT_TIER,
                    cardActivated = false,
                    activationCode = "",
                ),
            )
        }

        if (supplyOrderDao.countOrdersOnce() == 0) {
            val now = System.currentTimeMillis()
            supplyOrderDao.insertOrders(
                BasitCatalog.initialOrders.mapIndexed { index, seed ->
                    SupplyOrderEntity(
                        referenceCode = seed.referenceCode,
                        titleAr = seed.titleAr,
                        metaAr = seed.metaAr,
                        category = seed.category.name,
                        status = seed.status.name,
                        statusLabelAr = seed.statusLabelAr,
                        unitPriceEgp = seed.priceEgp,
                        quantity = seed.quantity,
                        deliveryZone = seed.deliveryZone,
                        notes = seed.notes,
                        createdAtEpochMs = now - (index * 60_000L),
                        updatedAtEpochMs = now - (index * 60_000L),
                    )
                },
            )
        }

        if (contractDao.countContractsOnce() == 0) {
            val now = System.currentTimeMillis()
            contractDao.insertContracts(
                listOf(
                    CateringContractEntity(
                        contractRef = "#CT-208",
                        sectorId = "factories",
                        sectorTitleAr = "المصانع وخطوط الإنتاج",
                        industrialZone = "العاشر من رمضان — منطقة A3",
                        dailyMealsTarget = 350,
                        status = "RENEWAL_DUE",
                        createdAtEpochMs = now - 120_000L,
                    ),
                    CateringContractEntity(
                        contractRef = "#CT-204",
                        sectorId = "companies",
                        sectorTitleAr = "الشركات والمقرات",
                        industrialZone = "العاصمة الإدارية الجديدة",
                        dailyMealsTarget = 120,
                        status = "ACTIVE",
                        createdAtEpochMs = now - 240_000L,
                    ),
                ),
            )
        }
    }

    suspend fun addMealOrder(meal: CateringMealPackage, quantity: Int = 1): String {
        val ref = "#BS-${generateRefSuffix()}"
        supplyOrderDao.insertOrder(
            SupplyOrderEntity(
                referenceCode = ref,
                titleAr = meal.nameAr,
                metaAr = "${meal.unitAr} • مرجع $ref",
                category = OrderCategory.MEALS.name,
                status = OrderStatus.IN_PROGRESS.name,
                statusLabelAr = "محفوظ محلياً • قيد التجهيز",
                unitPriceEgp = meal.priceEgp,
                quantity = quantity.coerceAtLeast(1),
            ),
        )
        return ref
    }

    suspend fun addPromoOrder(product: ExclusivePromoProduct): String {
        val ref = "#PR-${generateRefSuffix()}"
        supplyOrderDao.insertOrder(
            SupplyOrderEntity(
                referenceCode = ref,
                titleAr = "${product.titleAr} (${product.weightAr})",
                metaAr = "خصم ${product.discountPct}% • كود ${product.promoCode} • $ref",
                category = OrderCategory.SUPPLIES.name,
                status = OrderStatus.IN_PROGRESS.name,
                statusLabelAr = "تمت الإضافة بالخصم الحصري",
                unitPriceEgp = product.discountedPriceEgp,
                quantity = 1,
            ),
        )
        return ref
    }

    suspend fun requestSectorContract(sector: BasitSector, zoneLabel: String): String {
        val ref = "#CT-${generateRefSuffix()}"
        contractDao.insertContract(
            CateringContractEntity(
                contractRef = ref,
                sectorId = sector.id,
                sectorTitleAr = sector.titleAr,
                industrialZone = zoneLabel,
                dailyMealsTarget = 100,
                status = "PENDING_REVIEW",
            ),
        )
        supplyOrderDao.insertOrder(
            SupplyOrderEntity(
                referenceCode = ref,
                titleAr = "طلب تعاقد: ${sector.titleAr}",
                metaAr = "${sector.badgeAr} • $zoneLabel • مرجع $ref",
                category = OrderCategory.CONTRACTS.name,
                status = OrderStatus.UNDER_REVIEW.name,
                statusLabelAr = "تم تسجيل التعاقد للمراجعة",
                unitPriceEgp = null,
                quantity = 1,
                deliveryZone = zoneLabel,
            ),
        )
        return ref
    }

    suspend fun createCustomSupplyOrder(
        titleAr: String,
        category: OrderCategory,
        zone: String?,
        unitPriceEgp: Int?,
        quantity: Int,
        notes: String?,
    ): String {
        val prefix = when (category) {
            OrderCategory.MEALS -> "BS"
            OrderCategory.SUPPLIES -> "SP"
            OrderCategory.CONTRACTS -> "CT"
        }
        val ref = "#$prefix-${generateRefSuffix()}"
        val cleanZone = zone?.trim()?.takeIf { it.isNotEmpty() }
        val metaParts = buildList {
            add(category.labelAr)
            if (cleanZone != null) add(cleanZone)
            add("مرجع $ref")
        }
        supplyOrderDao.insertOrder(
            SupplyOrderEntity(
                referenceCode = ref,
                titleAr = titleAr.trim(),
                metaAr = metaParts.joinToString(" • "),
                category = category.name,
                status = OrderStatus.UNDER_REVIEW.name,
                statusLabelAr = "تم الإنشاء وحفظه في Room",
                unitPriceEgp = unitPriceEgp,
                quantity = quantity.coerceAtLeast(1),
                deliveryZone = cleanZone,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
        return ref
    }

    suspend fun updateOrderStatus(orderId: Long, nextStatus: OrderStatus) {
        val label = when (nextStatus) {
            OrderStatus.UNDER_REVIEW -> "قيد المراجعة والاعتماد"
            OrderStatus.IN_PROGRESS -> "قيد التجهيز والتوصيل"
            OrderStatus.DELIVERED -> "تم التسليم بنجاح"
        }
        supplyOrderDao.updateOrderStatus(
            id = orderId,
            status = nextStatus.name,
            statusLabelAr = label,
        )
    }

    suspend fun updateOrderQuantity(orderId: Long, quantity: Int) {
        supplyOrderDao.updateOrderQuantity(
            id = orderId,
            quantity = quantity.coerceAtLeast(1),
        )
    }

    suspend fun deleteOrder(orderId: Long) {
        supplyOrderDao.deleteOrderById(orderId)
    }

    suspend fun updateMemberName(nameAr: String) {
        val current = profileDao.getProfileOnce() ?: MemberProfileEntity()
        profileDao.upsertProfile(
            current.copy(
                memberNameAr = nameAr.trim(),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun updateCardActivation(activated: Boolean, activationCode: String) {
        val current = profileDao.getProfileOnce() ?: MemberProfileEntity()
        profileDao.upsertProfile(
            current.copy(
                cardActivated = activated,
                activationCode = activationCode.trim(),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    private fun generateRefSuffix(): String {
        val randomPart = java.util.UUID.randomUUID().toString()
            .replace("-", "")
            .take(4)
            .uppercase()
        val timePart = (System.nanoTime() and 0xFFFF).toString(16).uppercase().padStart(4, '0')
        return "$timePart$randomPart"
    }
}
