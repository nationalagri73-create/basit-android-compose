package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Local SQLite Room Database for BASIT (باسط) supply & catering management.
 */
@Database(
    entities = [
        SupplyOrderEntity::class,
        CateringContractEntity::class,
        MemberProfileEntity::class,
        MealCatalogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BasitDatabase : RoomDatabase() {
    abstract fun supplyOrderDao(): SupplyOrderDao
    abstract fun cateringContractDao(): CateringContractDao
    abstract fun memberProfileDao(): MemberProfileDao
    abstract fun mealCatalogDao(): MealCatalogDao

    companion object {
        private const val DATABASE_NAME = "basit_platform.db"

        @Volatile
        private var instance: BasitDatabase? = null

        fun getInstance(context: Context): BasitDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BasitDatabase::class.java,
                    DATABASE_NAME,
                ).build().also { instance = it }
            }
        }
    }
}
