package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BasitCatalog
import com.example.data.BasitOrderItem
import com.example.data.BasitSector
import com.example.data.CateringMealPackage
import com.example.data.ExclusivePromoProduct
import com.example.data.OrderCategory
import com.example.data.OrderStatus
import com.example.data.local.BasitDatabase
import com.example.data.local.CateringContractEntity
import com.example.data.local.MemberProfileEntity
import com.example.data.repository.BasitLocalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BasitUiState(
    val orders: List<BasitOrderItem> = emptyList(),
    val contracts: List<CateringContractEntity> = emptyList(),
    val mealCatalog: List<CateringMealPackage> = BasitCatalog.mealPackages,
    val memberProfile: MemberProfileEntity = MemberProfileEntity(),
    val isReady: Boolean = false,
)

/**
 * Main ViewModel bridging Room persistence (via BasitLocalRepository)
 * with Jetpack Compose screens through reactive StateFlow.
 */
class BasitMainViewModel(
    private val repository: BasitLocalRepository,
) : ViewModel() {

    val uiState: StateFlow<BasitUiState> = combine(
        repository.allOrders,
        repository.allContracts,
        repository.mealCatalog,
        repository.memberProfile,
    ) { orders, contracts, meals, profile ->
        BasitUiState(
            orders = orders,
            contracts = contracts,
            mealCatalog = if (meals.isEmpty()) BasitCatalog.mealPackages else meals,
            memberProfile = profile,
            isReady = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BasitUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun addMealOrder(meal: CateringMealPackage, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val ref = repository.addMealOrder(meal)
            onDone("تمت إضافة «${meal.nameAr}» وحفظها في قاعدة البيانات ($ref)")
        }
    }

    fun addPromoOrder(product: ExclusivePromoProduct, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val ref = repository.addPromoOrder(product)
            onDone("تمت إضافة «${product.titleAr}» بسعر ${product.discountedPriceEgp} ج.م ($ref)")
        }
    }

    fun requestSectorContract(sector: BasitSector, zoneLabel: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val ref = repository.requestSectorContract(sector, zoneLabel)
            onDone("تم حفظ طلب تعاقد «${sector.titleAr}» في جدول العقود والطلبات ($ref)")
        }
    }

    fun createCustomSupplyOrder(
        titleAr: String,
        category: OrderCategory,
        zone: String?,
        unitPriceEgp: Int?,
        quantity: Int,
        notes: String?,
        onDone: (String) -> Unit,
    ) {
        viewModelScope.launch {
            val ref = repository.createCustomSupplyOrder(
                titleAr = titleAr,
                category = category,
                zone = zone,
                unitPriceEgp = unitPriceEgp,
                quantity = quantity,
                notes = notes,
            )
            onDone("تم إنشاء طلب التوريد وحفظه في Room ($ref)")
        }
    }

    fun advanceOrderStatus(order: BasitOrderItem, onDone: (String) -> Unit) {
        if (order.roomId <= 0L) return
        val next = when (order.status) {
            OrderStatus.UNDER_REVIEW -> OrderStatus.IN_PROGRESS
            OrderStatus.IN_PROGRESS -> OrderStatus.DELIVERED
            OrderStatus.DELIVERED -> OrderStatus.UNDER_REVIEW
        }
        viewModelScope.launch {
            repository.updateOrderStatus(order.roomId, next)
            onDone("تم تحديث حالة ${order.referenceCode} إلى: ${next.labelAr}")
        }
    }

    fun updateOrderQuantity(orderId: Long, quantity: Int) {
        if (orderId <= 0L) return
        viewModelScope.launch {
            repository.updateOrderQuantity(orderId, quantity.coerceAtLeast(1))
        }
    }

    fun deleteOrder(order: BasitOrderItem, onDone: (String) -> Unit) {
        if (order.roomId <= 0L) return
        viewModelScope.launch {
            repository.deleteOrder(order.roomId)
            onDone("تم حذف الطلب ${order.referenceCode} من قاعدة البيانات")
        }
    }

    fun updateMemberName(nameAr: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repository.updateMemberName(nameAr)
            onDone("تم حفظ اسم العضو محلياً")
        }
    }

    fun updateCardActivation(activated: Boolean, activationCode: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repository.updateCardActivation(activated, activationCode)
            val codeSuffix = if (activationCode.isNotBlank()) " (${activationCode.trim()})" else ""
            onDone(
                if (activated) "تم تفعيل وحفظ بطاقة باسط البلاتينية$codeSuffix"
                else "تم إيقاف تفعيل البطاقة مؤقتاً",
            )
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = BasitDatabase.getInstance(application)
            val repository = BasitLocalRepository(
                supplyOrderDao = db.supplyOrderDao(),
                contractDao = db.cateringContractDao(),
                profileDao = db.memberProfileDao(),
                mealCatalogDao = db.mealCatalogDao(),
            )
            return BasitMainViewModel(repository) as T
        }
    }
}
