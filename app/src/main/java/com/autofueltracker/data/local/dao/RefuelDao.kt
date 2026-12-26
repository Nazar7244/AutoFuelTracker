package com.autofueltracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.autofueltracker.data.local.entity.RefuelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RefuelDao {
    @Query("SELECT * FROM refuels ORDER BY odometerKm DESC, dateMillis DESC")
    fun observeAllRefuels(): Flow<List<RefuelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRefuel(refuel: RefuelEntity)

    @Delete
    suspend fun deleteRefuel(refuel: RefuelEntity)
}
