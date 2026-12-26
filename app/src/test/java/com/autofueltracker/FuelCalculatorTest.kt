package com.autofueltracker

import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.RefuelEntity
import com.autofueltracker.domain.FuelCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelCalculatorTest {

    @Test
    fun `average consumption returns null when fewer than 2 refuels exist`() {
        val singleRefuel = listOf(
            RefuelEntity(
                id = 1,
                dateMillis = 1000L,
                odometerKm = 10000,
                liters = 40.0,
                pricePerLiter = 205.0,
                fuelType = "АИ-92"
            )
        )
        assertNull(FuelCalculator.calculateAverageConsumptionLPer100Km(emptyList()))
        assertNull(FuelCalculator.calculateAverageConsumptionLPer100Km(singleRefuel))
    }

    @Test
    fun `average consumption calculates L per 100km accurately`() {
        val refuels = listOf(
            RefuelEntity(1, 1000L, odometerKm = 10000, liters = 45.0, pricePerLiter = 205.0, fuelType = "АИ-92"),
            RefuelEntity(2, 2000L, odometerKm = 10500, liters = 40.0, pricePerLiter = 205.0, fuelType = "АИ-92")
        )
        val result = FuelCalculator.calculateAverageConsumptionLPer100Km(refuels)
        // 40 L / 500 km * 100 = 8.0 L/100km
        assertEquals(8.0, result!!, 0.01)
    }

    @Test
    fun `total fuel cost and liters sum all entries`() {
        val refuels = listOf(
            RefuelEntity(1, 1000L, odometerKm = 10000, liters = 20.0, pricePerLiter = 200.0, fuelType = "АИ-92"),
            RefuelEntity(2, 2000L, odometerKm = 10250, liters = 30.0, pricePerLiter = 250.0, fuelType = "АИ-95")
        )
        assertEquals(50.0, FuelCalculator.calculateTotalLiters(refuels), 0.01)
        assertEquals(11500.0, FuelCalculator.calculateTotalFuelCost(refuels), 0.01)
    }

    @Test
    fun `oil change remaining km and notification threshold work correctly`() {
        val profileOk = CarProfileEntity(
            name = "Toyota Camry",
            currentOdometerKm = 120000,
            lastOilChangeKm = 115000,
            oilIntervalKm = 8000
        )
        assertEquals(3000, FuelCalculator.remainingKmUntilOilChange(profileOk))
        assertFalse(FuelCalculator.shouldNotifyOilChange(profileOk))

        val profileDueSoon = profileOk.copy(currentOdometerKm = 122600)
        assertEquals(400, FuelCalculator.remainingKmUntilOilChange(profileDueSoon))
        assertTrue(FuelCalculator.shouldNotifyOilChange(profileDueSoon))

        val profileOverdue = profileOk.copy(currentOdometerKm = 123500)
        assertEquals(-500, FuelCalculator.remainingKmUntilOilChange(profileOverdue))
        assertTrue(FuelCalculator.shouldNotifyOilChange(profileOverdue))
    }
}
