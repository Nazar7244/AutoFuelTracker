package com.autofueltracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a maintenance / service record (e.g., oil change, filter replacement).
 */
@Entity(tableName = "maintenance")
data class MaintenanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val odometerKm: Int,
    val title: String,
    val cost: Double,
    val isOilChange: Boolean = false,
    val note: String = ""
)
