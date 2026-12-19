package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BasitCatalog
import com.example.data.OrderCategory
import com.example.data.OrderStatus
import com.example.data.local.BasitDatabase
import com.example.data.repository.BasitLocalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BasitRoomRepositoryTest {

    private lateinit var database: BasitDatabase
    private lateinit var repository: BasitLocalRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BasitDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = BasitLocalRepository(
            supplyOrderDao = database.supplyOrderDao(),
            contractDao = database.cateringContractDao(),
            profileDao = database.memberProfileDao(),
            mealCatalogDao = database.mealCatalogDao(),
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun ensureSeeded_isIdempotentAndPopulatesAllTables() = runTest {
        repository.ensureSeeded()
        repository.ensureSeeded()

        val orders = repository.allOrders.first()
        val contracts = repository.allContracts.first()
        val meals = repository.mealCatalog.first()
        val profile = repository.memberProfile.first()

        assertEquals(BasitCatalog.initialOrders.size, orders.size)
        assertEquals(2, contracts.size)
        assertEquals(BasitCatalog.mealPackages.size, meals.size)
        assertEquals(false, profile.cardActivated)
    }

    @Test
    fun rapidInserts_generateUniqueReferencesWithoutOverwriting() = runTest {
        repository.ensureSeeded()
        val initialCount = repository.allOrders.first().size
        val meal = BasitCatalog.mealPackages.first()
        val promo = BasitCatalog.exclusiveFridayProducts.first()
        val sector = BasitCatalog.sectors.first()

        val refs = buildList {
            repeat(5) { add(repository.addMealOrder(meal, quantity = it + 1)) }
            repeat(3) { add(repository.addPromoOrder(promo)) }
            repeat(2) { add(repository.requestSectorContract(sector, "مدينة بدر")) }
            add(
                repository.createCustomSupplyOrder(
                    titleAr = "شحنة مياه معدنية",
                    category = OrderCategory.SUPPLIES,
                    zone = "العاشر من رمضان",
                    unitPriceEgp = 120,
                    quantity = 10,
                    notes = "تسليم صباحي",
                ),
            )
        }

        assertEquals(refs.size, refs.toSet().size)
        assertEquals(initialCount + refs.size, repository.allOrders.first().size)
        assertEquals(4, repository.allContracts.first().size)
    }

    @Test
    fun updateQuantityStatusAndDeleteOrder_persistCorrectly() = runTest {
        repository.ensureSeeded()
        val targetRef = repository.createCustomSupplyOrder(
            titleAr = "طلب اختباري",
            category = OrderCategory.MEALS,
            zone = "العاصمة الإدارية الجديدة",
            unitPriceEgp = 150,
            quantity = 2,
            notes = null,
        )

        val inserted = repository.allOrders.first().first { it.referenceCode == targetRef }
        repository.updateOrderQuantity(inserted.roomId, 5)
        repository.updateOrderStatus(inserted.roomId, OrderStatus.DELIVERED)

        val updated = repository.allOrders.first().first { it.roomId == inserted.roomId }
        assertEquals(5, updated.quantity)
        assertEquals(OrderStatus.DELIVERED, updated.status)

        repository.deleteOrder(inserted.roomId)
        val afterDelete = repository.allOrders.first()
        assertTrue(afterDelete.none { it.roomId == inserted.roomId })
    }

    @Test
    fun updateMemberProfileAndCardActivation_persistCorrectly() = runTest {
        repository.ensureSeeded()
        repository.updateMemberName("خالد عبد الرحمن")
        repository.updateCardActivation(activated = true, activationCode = "BASIT-9988")

        val profile = repository.memberProfile.first()
        assertEquals("خالد عبد الرحمن", profile.memberNameAr)
        assertEquals(true, profile.cardActivated)
        assertEquals("BASIT-9988", profile.activationCode)
    }
}
