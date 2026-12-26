package com.autofueltracker.domain

import com.autofueltracker.data.local.entity.CarProfileEntity
import com.autofueltracker.data.local.entity.RefuelEntity
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure domain logic for fuel consumption, cost totals, and oil change intervals.
 * Kept free of Android framework dependencies so it can be thoroughly unit-tested with JUnit.
 */
object FuelCalculator {

    /**
     * Calculates average fuel consumption in L/100 km.
     * Uses consecutive full-tank refuels when at least 2 records exist and odometer increases.
     * Returns null if there is insufficient or invalid data.
     */
    fun calculateAverageConsumptionLPer100Km(refuels: List<RefuelEntity>): Double? {
        if (refuels.size < 2) return null
        val sorted = refuels.sortedBy { it.odometerKm }
        val firstOdometer = sorted.first().odometerKm
        val lastOdometer = sorted.last().odometerKm
        val distanceKm = lastOdometer - firstOdometer
        if (distanceKm <= 0) return null

        // Exclude the very first refuel's liters because it establishes the baseline odometer
        val consumedLiters = sorted.drop(1).sumOf { it.liters }
        if (consumedLiters <= 0.0) return null

        val raw = (consumedLiters / distanceKm.toDouble()) * 100.0
        return (raw * 100.0).roundToInt() / 100.0
    }

    /**
     * Calculates total money spent on fuel.
     */
    fun calculateTotalFuelCost(refuels: List<RefuelEntity>): Double {
        return refuels.sumOf { it.totalCost }
    }

    /**
     * Calculates total liters refueled.
     */
    fun calculateTotalLiters(refuels: List<RefuelEntity>): Double {
        return refuels.sumOf { it.liters }
    }

    /**
     * Calculates how many kilometers remain until the next oil change.
     * Negative value means the oil change is overdue.
     */
    fun remainingKmUntilOilChange(profile: CarProfileEntity): Int {
        val nextChangeKm = profile.lastOilChangeKm + profile.oilIntervalKm
        return nextChangeKm - profile.currentOdometerKm
    }

    /**
     * Returns progress from 0.0f to 1.0f toward the next oil change interval.
     */
    fun oilChangeProgress(profile: CarProfileEntity): Float {
        if (profile.oilIntervalKm <= 0) return 1f
        val drivenSinceOilChange = max(0, profile.currentOdometerKm - profile.lastOilChangeKm)
        return (drivenSinceOilChange.toFloat() / profile.oilIntervalKm.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Determines whether an oil change reminder should be triggered (<= 500 km left or overdue).
     */
    fun shouldNotifyOilChange(profile: CarProfileEntity, thresholdKm: Int = 500): Boolean {
        return remainingKmUntilOilChange(profile) <= thresholdKm
    }
}
