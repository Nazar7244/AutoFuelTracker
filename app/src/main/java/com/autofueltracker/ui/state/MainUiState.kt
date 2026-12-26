package com.autofueltracker.ui.state

import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.FuelPriceEntity
import com.autofueltracker.data.local.entity.MaintenanceEntity
import com.autofueltracker.data.local.entity.RefuelEntity

data class MainUiState(
    val carProfile: CarProfileEntity? = null,
    val refuels: List<RefuelEntity> = emptyList(),
    val maintenanceList: List<MaintenanceEntity> = emptyList(),
    val fuelPrices: List<FuelPriceEntity> = emptyList(),
    val averageConsumptionLPer100Km: Double? = null,
    val totalFuelCost: Double = 0.0,
    val totalLiters: Double = 0.0,
    val remainingKmUntilOilChange: Int = 0,
    val oilChangeProgress: Float = 0f,
    val isRefreshingPrices: Boolean = false,
    val priceStatusMessage: String? = null,
    val isPriceError: Boolean = false
)
