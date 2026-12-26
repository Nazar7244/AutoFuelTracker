package com.autofueltracker.data.repository

import com.autofueltracker.data.local.dao.CarProfileDao
import com.autofueltracker.data.local.dao.FuelPriceDao
import com.autofueltracker.data.local.dao.MaintenanceDao
import com.autofueltracker.data.local.dao.RefuelDao
import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.FuelPriceEntity
import com.autofueltracker.data.local.entity.MaintenanceEntity
import com.autofueltracker.data.local.entity.RefuelEntity
import com.autofueltracker.data.remote.FuelPriceApiService
import com.autofueltracker.domain.NetworkResult
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class FuelTrackerRepositoryImpl(
    private val carProfileDao: CarProfileDao,
    private val refuelDao: RefuelDao,
    private val maintenanceDao: MaintenanceDao,
    private val fuelPriceDao: FuelPriceDao,
    private val apiService: FuelPriceApiService
) : FuelTrackerRepository {

    override fun observeCarProfile(): Flow<CarProfileEntity?> = carProfileDao.observeProfile()

    override fun observeRefuels(): Flow<List<RefuelEntity>> = refuelDao.observeAllRefuels()

    override fun observeMaintenance(): Flow<List<MaintenanceEntity>> =
        maintenanceDao.observeAllMaintenance()

    override fun observeFuelPrices(): Flow<List<FuelPriceEntity>> = fuelPriceDao.observeFuelPrices()

    override suspend fun ensureDefaultData() {
        if (carProfileDao.getProfileOnce() == null) {
            carProfileDao.upsertProfile(
                CarProfileEntity(
                    id = 1,
                    name = "Toyota Camry 70",
                    currentOdometerKm = 124500,
                    lastOilChangeKm = 117200,
                    oilIntervalKm = 8000,
                    defaultFuelType = "АИ-92"
                )
            )
        }
        if (fuelPriceDao.getFuelPricesOnce().isEmpty()) {
            val now = System.currentTimeMillis()
            fuelPriceDao.upsertAll(
                listOf(
                    FuelPriceEntity("АИ-92", 205.0, "Qazaq Oil (кэш)", now),
                    FuelPriceEntity("АИ-95", 255.0, "Helios (кэш)", now),
                    FuelPriceEntity("АИ-98", 295.0, "Sinooil (кэш)", now),
                    FuelPriceEntity("ДТ", 295.0, "Qazaq Oil (кэш)", now)
                )
            )
        }
    }

    override suspend fun saveCarProfile(profile: CarProfileEntity) {
        carProfileDao.upsertProfile(profile)
    }

    override suspend fun addRefuel(refuel: RefuelEntity) {
        refuelDao.insertRefuel(refuel)
        val profile = carProfileDao.getProfileOnce()
        if (profile != null && refuel.odometerKm > profile.currentOdometerKm) {
            carProfileDao.upsertProfile(profile.copy(currentOdometerKm = refuel.odometerKm))
        }
    }

    override suspend fun deleteRefuel(refuel: RefuelEntity) {
        refuelDao.deleteRefuel(refuel)
    }

    override suspend fun addMaintenance(item: MaintenanceEntity) {
        maintenanceDao.insertMaintenance(item)
        val profile = carProfileDao.getProfileOnce() ?: return
        val updatedOdometer = maxOf(profile.currentOdometerKm, item.odometerKm)
        val updatedLastOil = if (item.isOilChange) item.odometerKm else profile.lastOilChangeKm
        carProfileDao.upsertProfile(
            profile.copy(
                currentOdometerKm = updatedOdometer,
                lastOilChangeKm = updatedLastOil
            )
        )
    }

    override suspend fun deleteMaintenance(item: MaintenanceEntity) {
        maintenanceDao.deleteMaintenance(item)
    }

    override suspend fun refreshFuelPrices(): NetworkResult<List<FuelPriceEntity>> {
        val cached = fuelPriceDao.getFuelPricesOnce()
        return try {
            val response = apiService.getFuelPrices()
            val now = System.currentTimeMillis()
            val validItems = response.prices
                ?.mapNotNull { dto ->
                    val type = dto.fuelType?.trim()
                    val price = dto.priceKzt
                    if (type.isNullOrEmpty() || price == null || price <= 0.0) {
                        null
                    } else {
                        FuelPriceEntity(
                            fuelType = type,
                            priceKzt = price,
                            stationName = dto.stationName?.takeIf { it.isNotBlank() } ?: "АЗС",
                            updatedAtMillis = now
                        )
                    }
                }
                .orEmpty()

            if (validItems.isEmpty()) {
                NetworkResult.Error(
                    message = "Сервер бос жауап қайтарды. Кэштелген бағалар сақталды.",
                    cachedData = cached
                )
            } else {
                fuelPriceDao.upsertAll(validItems)
                NetworkResult.Success(data = validItems, fromCache = false)
            }
        } catch (e: SocketTimeoutException) {
            NetworkResult.Error(
                message = "Сервер жауап бермеді (таймаут). Кэштелген деректер көрсетілуде.",
                cachedData = cached
            )
        } catch (e: IOException) {
            NetworkResult.Error(
                message = "Интернет байланысы жоқ. Offline-first: Room кэшінен көрсетілуде.",
                cachedData = cached
            )
        } catch (e: HttpException) {
            NetworkResult.Error(
                message = "Сервер қатесі (HTTP ${e.code()}). Кэштелген деректер көрсетілуде.",
                cachedData = cached
            )
        } catch (e: Exception) {
            NetworkResult.Error(
                message = "Күтпеген қате: ${e.localizedMessage ?: "белгісіз"}. Кэш қолданылуда.",
                cachedData = cached
            )
        }
    }
}
