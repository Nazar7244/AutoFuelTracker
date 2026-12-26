package com.autofueltracker.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.MaintenanceEntity
import com.autofueltracker.data.local.entity.RefuelEntity
import com.autofueltracker.data.repository.FuelTrackerRepository
import com.autofueltracker.domain.FuelCalculator
import com.autofueltracker.domain.NetworkResult
import com.autofueltracker.ui.state.MainUiState
import com.autofueltracker.worker.OilChangeReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: FuelTrackerRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val priceStatus = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    val uiState: StateFlow<MainUiState> = combine(
        repository.observeCarProfile(),
        repository.observeRefuels(),
        repository.observeMaintenance(),
        repository.observeFuelPrices(),
        combine(isRefreshing, priceStatus) { loading, status -> loading to status }
    ) { profile, refuels, maintenance, prices, networkMeta ->
        val (loading, statusPair) = networkMeta
        MainUiState(
            carProfile = profile,
            refuels = refuels,
            maintenanceList = maintenance,
            fuelPrices = prices,
            averageConsumptionLPer100Km = FuelCalculator.calculateAverageConsumptionLPer100Km(refuels),
            totalFuelCost = FuelCalculator.calculateTotalFuelCost(refuels),
            totalLiters = FuelCalculator.calculateTotalLiters(refuels),
            remainingKmUntilOilChange = profile?.let {
                FuelCalculator.remainingKmUntilOilChange(it)
            } ?: 0,
            oilChangeProgress = profile?.let {
                FuelCalculator.oilChangeProgress(it)
            } ?: 0f,
            isRefreshingPrices = loading,
            priceStatusMessage = statusPair.first,
            isPriceError = statusPair.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultData()
            refreshFuelPrices()
        }
    }

    fun refreshFuelPrices() {
        viewModelScope.launch {
            isRefreshing.value = true
            when (val result = repository.refreshFuelPrices()) {
                is NetworkResult.Success -> {
                    priceStatus.value = "Отын бағалары сәтті жаңартылды" to false
                }
                is NetworkResult.Error -> {
                    priceStatus.value = result.message to true
                }
                is NetworkResult.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }

    fun clearStatusMessage() {
        priceStatus.value = null to false
    }

    fun addRefuel(
        odometerKm: Int,
        liters: Double,
        pricePerLiter: Double,
        fuelType: String,
        isFullTank: Boolean,
        note: String
    ) {
        viewModelScope.launch {
            repository.addRefuel(
                RefuelEntity(
                    dateMillis = System.currentTimeMillis(),
                    odometerKm = odometerKm,
                    liters = liters,
                    pricePerLiter = pricePerLiter,
                    fuelType = fuelType,
                    isFullTank = isFullTank,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteRefuel(refuel: RefuelEntity) {
        viewModelScope.launch {
            repository.deleteRefuel(refuel)
        }
    }

    fun addMaintenance(
        odometerKm: Int,
        title: String,
        cost: Double,
        isOilChange: Boolean,
        note: String
    ) {
        viewModelScope.launch {
            repository.addMaintenance(
                MaintenanceEntity(
                    dateMillis = System.currentTimeMillis(),
                    odometerKm = odometerKm,
                    title = title.trim(),
                    cost = cost,
                    isOilChange = isOilChange,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteMaintenance(item: MaintenanceEntity) {
        viewModelScope.launch {
            repository.deleteMaintenance(item)
        }
    }

    fun updateCarProfile(
        name: String,
        currentOdometerKm: Int,
        lastOilChangeKm: Int,
        oilIntervalKm: Int,
        defaultFuelType: String
    ) {
        viewModelScope.launch {
            repository.saveCarProfile(
                CarProfileEntity(
                    id = 1,
                    name = name.trim().ifEmpty { "Менің көлігім" },
                    currentOdometerKm = currentOdometerKm,
                    lastOilChangeKm = lastOilChangeKm,
                    oilIntervalKm = oilIntervalKm.coerceAtLeast(1000),
                    defaultFuelType = defaultFuelType
                )
            )
        }
    }

    fun triggerOilReminderTest(context: Context) {
        val request = OneTimeWorkRequestBuilder<OilChangeReminderWorker>()
            .setInputData(workDataOf(OilChangeReminderWorker.KEY_FORCE_TEST to true))
            .build()
        WorkManager.getInstance(context.applicationContext).enqueue(request)
    }

    class Factory(private val repository: FuelTrackerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
