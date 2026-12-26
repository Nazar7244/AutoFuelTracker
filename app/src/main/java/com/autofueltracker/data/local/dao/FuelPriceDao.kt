package com.autofueltracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.autofueltracker.data.local.entity.FuelPriceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelPriceDao {
    @Query("SELECT * FROM fuel_prices ORDER BY fuelType ASC")
    fun observeFuelPrices(): Flow<List<FuelPriceEntity>>

    @Query("SELECT * FROM fuel_prices")
    suspend fun getFuelPricesOnce(): List<FuelPriceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(prices: List<FuelPriceEntity>)
}
