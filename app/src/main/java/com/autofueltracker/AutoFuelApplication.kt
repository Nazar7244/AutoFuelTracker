package com.autofueltracker

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.autofueltracker.data.local.AppDatabase
import com.autofueltracker.data.remote.FuelPriceApiService
import com.autofueltracker.data.repository.FuelTrackerRepository
import com.autofueltracker.data.repository.FuelTrackerRepositoryImpl
import com.autofueltracker.worker.OilChangeReminderWorker
import java.util.concurrent.TimeUnit

class AutoFuelApplication : Application() {

    lateinit var repository: FuelTrackerRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val db = AppDatabase.getInstance(this)
        val api = FuelPriceApiService.create()
        repository = FuelTrackerRepositoryImpl(
            carProfileDao = db.carProfileDao(),
            refuelDao = db.refuelDao(),
            maintenanceDao = db.maintenanceDao(),
            fuelPriceDao = db.fuelPriceDao(),
            apiService = api
        )

        OilChangeReminderWorker.createChannelIfNeeded(this)
        schedulePeriodicOilCheck()
    }

    private fun schedulePeriodicOilCheck() {
        val workRequest = PeriodicWorkRequestBuilder<OilChangeReminderWorker>(
            1,
            TimeUnit.DAYS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            OilChangeReminderWorker.UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
