package com.autofueltracker.data.repository

import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.FuelPriceEntity
import com.autofueltracker.data.local.entity.MaintenanceEntity
import com.autofueltracker.data.local.entity.RefuelEntity
import com.autofueltracker.domain.NetworkResult
import kotlinx.coroutines.flow.Flow

interface FuelTrackerRepository {
    fun observeCarProfile(): Flow<CarProfileEntity?>
    fun observeRefuels(): Flow<List<RefuelEntity>>
    fun observeMaintenance(): Flow<List<MaintenanceEntity>>
    fun observeFuelPrices(): Flow<List<FuelPriceEntity>>

    suspend fun ensureDefaultData()
    suspend fun saveCarProfile(profile: CarProfileEntity)
    suspend fun addRefuel(refuel: RefuelEntity)
    suspend fun deleteRefuel(refuel: RefuelEntity)
    suspend fun addMaintenance(item: MaintenanceEntity)
    suspend fun deleteMaintenance(item: MaintenanceEntity)

    /**
     * Fetches fresh fuel prices from Retrofit API, saves them to Room cache,
     * and falls back to Room cache if offline, timed out, or empty response.
     */
    suspend fun refreshFuelPrices(): NetworkResult<List<FuelPriceEntity>>
}
