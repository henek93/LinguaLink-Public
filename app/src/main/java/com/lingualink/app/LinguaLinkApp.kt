package com.lingualink.app

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import androidx.hilt.work.HiltWorkerFactory
import javax.inject.Inject

@HiltAndroidApp
class LinguaLinkApplication : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        Log.d("LinguaLinkApp", "onCreate called")
    }

    override val workManagerConfiguration: Configuration
        get() {
            Log.d("LinguaLinkApp", "Providing configuration with workerFactory: $workerFactory")
            if (!::workerFactory.isInitialized) {
                Log.e("LinguaLinkApp", "HiltWorkerFactory not initialized!")
                throw IllegalStateException("HiltWorkerFactory not injected")
            }
            return Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .build()
        }
}