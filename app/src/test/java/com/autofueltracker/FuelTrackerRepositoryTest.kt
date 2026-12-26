package com.autofueltracker

import com.autofueltracker.data.local.dao.CarProfileDao
import com.autofueltracker.data.local.dao.FuelPriceDao
import com.autofueltracker.data.local.dao.MaintenanceDao
import com.autofueltracker.data.local.dao.RefuelDao
import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.FuelPriceEntity
import com.autofueltracker.data.local.entity.MaintenanceEntity
import com.autofueltracker.data.local.entity.RefuelEntity
import com.autofueltracker.data.remote.FuelPriceApiService
import com.autofueltracker.data.repository.FuelTrackerRepositoryImpl
import com.autofueltracker.domain.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FuelTrackerRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: FuelPriceApiService
    private lateinit var fakeFuelPriceDao: FakeFuelPriceDao
    private lateinit var repository: FuelTrackerRepositoryImpl

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        apiService = FuelPriceApiService.create(mockWebServer.url("/").toString())
        fakeFuelPriceDao = FakeFuelPriceDao(
            initial = listOf(
                FuelPriceEntity("АИ-92", 205.0, "Кэш АЗС", 1000L)
            )
        )
        repository = FuelTrackerRepositoryImpl(
            carProfileDao = FakeCarProfileDao(),
            refuelDao = FakeRefuelDao(),
            maintenanceDao = FakeMaintenanceDao(),
            fuelPriceDao = fakeFuelPriceDao,
            apiService = apiService
        )
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `refreshFuelPrices saves new prices to Room cache on 200 OK`() = runTest {
        val json = """
            {
              "updated_at": "2026-12-26",
              "prices": [
                {"fuel_type": "АИ-92", "price_kzt": 208.0, "station": "Qazaq Oil"},
                {"fuel_type": "АИ-95", "price_kzt": 260.0, "station": "Helios"}
              ]
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = repository.refreshFuelPrices()
        assertTrue(result is NetworkResult.Success)
        val success = result as NetworkResult.Success
        assertEquals(2, success.data.size)
        assertEquals(208.0, fakeFuelPriceDao.getFuelPricesOnce().first { it.fuelType == "АИ-92" }.priceKzt, 0.01)
    }

    @Test
    fun `refreshFuelPrices returns cached data when server returns empty list`() = runTest {
        val emptyJson = """{"updated_at": "2026-12-26", "prices": []}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(emptyJson))

        val result = repository.refreshFuelPrices()
        assertTrue(result is NetworkResult.Error)
        val error = result as NetworkResult.Error
        assertEquals(1, error.cachedData?.size)
        assertEquals(205.0, error.cachedData?.first()?.priceKzt ?: 0.0, 0.01)
    }

    @Test
    fun `refreshFuelPrices returns cached data on HTTP 500 error`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))

        val result = repository.refreshFuelPrices()
        assertTrue(result is NetworkResult.Error)
        val error = result as NetworkResult.Error
        assertTrue(error.message.contains("500"))
        assertEquals(1, error.cachedData?.size)
    }

    private class FakeCarProfileDao : CarProfileDao {
        private val state = MutableStateFlow<CarProfileEntity?>(null)
        override fun observeProfile(): Flow<CarProfileEntity?> = state
        override suspend fun getProfileOnce(): CarProfileEntity? = state.value
        override suspend fun upsertProfile(profile: CarProfileEntity) {
            state.value = profile
        }
    }

    private class FakeRefuelDao : RefuelDao {
        private val state = MutableStateFlow<List<RefuelEntity>>(emptyList())
        override fun observeAllRefuels(): Flow<List<RefuelEntity>> = state
        override suspend fun insertRefuel(refuel: RefuelEntity) {
            state.value = state.value + refuel
        }
        override suspend fun deleteRefuel(refuel: RefuelEntity) {
            state.value = state.value - refuel
        }
    }

    private class FakeMaintenanceDao : MaintenanceDao {
        private val state = MutableStateFlow<List<MaintenanceEntity>>(emptyList())
        override fun observeAllMaintenance(): Flow<List<MaintenanceEntity>> = state
        override suspend fun insertMaintenance(item: MaintenanceEntity) {
            state.value = state.value + item
        }
        override suspend fun deleteMaintenance(item: MaintenanceEntity) {
            state.value = state.value - item
        }
    }

    private class FakeFuelPriceDao(initial: List<FuelPriceEntity>) : FuelPriceDao {
        private val state = MutableStateFlow(initial)
        override fun observeFuelPrices(): Flow<List<FuelPriceEntity>> = state
        override suspend fun getFuelPricesOnce(): List<FuelPriceEntity> = state.value
        override suspend fun upsertAll(prices: List<FuelPriceEntity>) {
            state.value = prices
        }
    }
}
