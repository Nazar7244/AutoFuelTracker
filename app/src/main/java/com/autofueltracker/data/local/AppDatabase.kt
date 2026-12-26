package com.autofueltracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.autofueltracker.data.local.dao.CarProfileDao
import com.autofueltracker.data.local.dao.FuelPriceDao
import com.autofueltracker.data.local.dao.MaintenanceDao
import com.autofueltracker.data.local.dao.RefuelDao
import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.FuelPriceEntity
import com.autofueltracker.data.local.entity.MaintenanceEntity
import com.autofueltracker.data.local.entity.RefuelEntity

@Database(
    entities = [
        CarProfileEntity::class,
        RefuelEntity::class,
        MaintenanceEntity::class,
        FuelPriceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun carProfileDao(): CarProfileDao
    abstract fun refuelDao(): RefuelDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun fuelPriceDao(): FuelPriceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autofuel_tracker.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
