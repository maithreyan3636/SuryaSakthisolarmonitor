package com.suryashakti.solarmonitor

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.*
import com.suryashakti.solarmonitor.worker.PeakSunWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class SuryaShaktiApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        schedulePeakSunWorker()
    }

    private fun schedulePeakSunWorker() {
        val workRequest = PeriodicWorkRequestBuilder<PeakSunWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "peak_sun_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun calculateInitialDelay(): Long {
        // Simple logic to target 10 AM roughly
        // In a real app, this would be more precise
        return 0L 
    }
}
