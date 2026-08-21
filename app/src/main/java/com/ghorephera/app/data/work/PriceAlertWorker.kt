package com.ghorephera.app.data.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ghorephera.app.R
import com.ghorephera.app.data.repository.FlightRepository
import com.ghorephera.app.data.repository.SeedRepository
import com.ghorephera.app.data.settings.TripSettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

@HiltWorker
class PriceAlertWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val tripSettings: TripSettingsRepository,
    private val flightRepository: FlightRepository,
    private val seedRepository: SeedRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settings = tripSettings.settings.first()
        if (!settings.priceAlertEnabled) return Result.success()
        seedRepository.reloadFlightsFromSeed()
        val cheapest = flightRepository.observeCheapest().first() ?: return Result.success()
        if (cheapest.priceUsd <= settings.priceAlertThreshold) {
            postNotification(cheapest.airline, cheapest.priceUsd, settings.priceAlertThreshold)
        }
        return Result.success()
    }

    private fun postNotification(airline: String, price: Double, threshold: Double) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "price_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Price alerts", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        nm.notify(
            1001,
            NotificationCompat.Builder(applicationContext, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Price alert")
                .setContentText("$airline is under $${threshold.toInt()} — now $${price.toInt()}")
                .setAutoCancel(true)
                .build()
        )
    }

    companion object {
        private const val UNIQUE = "price_alert_daily"

        fun setEnabled(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(UNIQUE)
                return
            }
            val request = PeriodicWorkRequestBuilder<PriceAlertWorker>(1, TimeUnit.DAYS).build()
            wm.enqueueUniquePeriodicWork(UNIQUE, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
