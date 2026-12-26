package com.autofueltracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.autofueltracker.data.local.entity.MaintenanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance ORDER BY dateMillis DESC, odometerKm DESC")
    fun observeAllMaintenance(): Flow<List<MaintenanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenance(item: MaintenanceEntity)

    @Delete
    suspend fun deleteMaintenance(item: MaintenanceEntity)
}
