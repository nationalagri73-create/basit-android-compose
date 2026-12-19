package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplyOrderDao {
    @Query("SELECT * FROM supply_orders ORDER BY created_at_ms DESC, id DESC")
    fun observeAllOrders(): Flow<List<SupplyOrderEntity>>

    @Query("SELECT * FROM supply_orders WHERE category = :category ORDER BY created_at_ms DESC, id DESC")
    fun observeOrdersByCategory(category: String): Flow<List<SupplyOrderEntity>>

    @Query("SELECT COUNT(*) FROM supply_orders")
    fun observeOrderCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM supply_orders")
    suspend fun countOrdersOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: SupplyOrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrders(orders: List<SupplyOrderEntity>)

    @Query(
        "UPDATE supply_orders SET status = :status, status_label_ar = :statusLabelAr, updated_at_ms = :updatedAt WHERE id = :id",
    )
    suspend fun updateOrderStatus(
        id: Long,
        status: String,
        statusLabelAr: String,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query("UPDATE supply_orders SET quantity = :quantity, updated_at_ms = :updatedAt WHERE id = :id")
    suspend fun updateOrderQuantity(
        id: Long,
        quantity: Int,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query("DELETE FROM supply_orders WHERE id = :id")
    suspend fun deleteOrderById(id: Long)
}

@Dao
interface CateringContractDao {
    @Query("SELECT * FROM catering_contracts ORDER BY created_at_ms DESC, id DESC")
    fun observeAllContracts(): Flow<List<CateringContractEntity>>

    @Query("SELECT COUNT(*) FROM catering_contracts")
    suspend fun countContractsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContract(contract: CateringContractEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertContracts(contracts: List<CateringContractEntity>)

    @Query("UPDATE catering_contracts SET status = :status WHERE id = :id")
    suspend fun updateContractStatus(id: Long, status: String)

    @Query("DELETE FROM catering_contracts WHERE id = :id")
    suspend fun deleteContractById(id: Long)
}

@Dao
interface MemberProfileDao {
    @Query("SELECT * FROM member_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<MemberProfileEntity?>

    @Query("SELECT * FROM member_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): MemberProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: MemberProfileEntity)
}

@Dao
interface MealCatalogDao {
    @Query("SELECT * FROM meal_catalog ORDER BY price_egp ASC")
    fun observeAllMeals(): Flow<List<MealCatalogEntity>>

    @Query("SELECT * FROM meal_catalog WHERE segment = :segment ORDER BY price_egp ASC")
    fun observeMealsBySegment(segment: String): Flow<List<MealCatalogEntity>>

    @Query("SELECT COUNT(*) FROM meal_catalog")
    suspend fun countMealsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeals(meals: List<MealCatalogEntity>)
}
