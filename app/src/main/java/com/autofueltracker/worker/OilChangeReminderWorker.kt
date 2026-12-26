package com.autofueltracker.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.autofueltracker.MainActivity
import com.autofueltracker.R
import com.autofueltracker.data.local.AppDatabase
import com.autofueltracker.domain.FuelCalculator

class OilChangeReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val forceTestNotification = inputData.getBoolean(KEY_FORCE_TEST, false)
        val dao = AppDatabase.getInstance(applicationContext).carProfileDao()
        val profile = dao.getProfileOnce() ?: return Result.success()

        val remainingKm = FuelCalculator.remainingKmUntilOilChange(profile)
        val shouldNotify = forceTestNotification || FuelCalculator.shouldNotifyOilChange(profile)

        if (shouldNotify) {
            val title = if (remainingKm <= 0) {
                "Май ауыстыру мерзімі өтті!"
            } else {
                "Май ауыстыру уақыты жақындады"
            }
            val message = if (remainingKm <= 0) {
                "${profile.name}: ${-remainingKm} км артық жүрдіңіз. ТҚ орталығына барыңыз."
            } else {
                "${profile.name}: Келесі май ауыстыруға $remainingKm км қалды."
            }
            showNotification(title, message)
        }

        return Result.success()
    }

    private fun showNotification(title: String, message: String) {
        createChannelIfNeeded(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "oil_change_reminder_channel"
        const val NOTIFICATION_ID = 1001
        const val UNIQUE_WORK_NAME = "OilChangePeriodicWork"
        const val KEY_FORCE_TEST = "force_test"

        fun createChannelIfNeeded(context: Context) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }
}
