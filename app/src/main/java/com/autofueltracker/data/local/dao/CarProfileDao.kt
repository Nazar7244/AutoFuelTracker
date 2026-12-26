package com.autofueltracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.autofueltracker.data.local.entity.CarProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CarProfileDao {
    @Query("SELECT * FROM car_profile WHERE id = 1")
    fun observeProfile(): Flow<CarProfileEntity?>

    @Query("SELECT * FROM car_profile WHERE id = 1")
    suspend fun getProfileOnce(): CarProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: CarProfileEntity)
}
