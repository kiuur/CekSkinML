package com.example

import android.app.Activity
import android.app.Application
import android.os.Bundle
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.data.local.AppDatabase
import com.example.data.local.ThemePreferences
import com.example.data.remote.NetworkModule
import com.example.data.repository.BackgroundLookupCoordinator
import com.example.data.repository.StalkRepository
import com.example.service.BackgroundSyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MlFinderApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(NetworkModule.imageOkHttpClient)
            .build()
    }

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: StalkRepository
        private set

    lateinit var preferences: ThemePreferences
        private set

    lateinit var coordinator: BackgroundLookupCoordinator
        private set

    @Volatile
    private var startedActivityCount: Int = 0

    val isAppInForeground: Boolean
        get() = startedActivityCount > 0

    override fun onCreate() {
        super.onCreate()
        BackgroundSyncService.ensureChannel(this)

        val db = AppDatabase.getInstance(this)
        repository = StalkRepository(
            apiService = NetworkModule.apiService,
            historyDao = db.stalkHistoryDao(),
        )
        preferences = ThemePreferences(this)
        coordinator = BackgroundLookupCoordinator(
            appContext = this,
            repository = repository,
            preferences = preferences,
            applicationScope = applicationScope,
            isAppInForeground = { isAppInForeground },
        )

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityStarted(activity: Activity) {
                startedActivityCount++
            }
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) {
                startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
            }
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }
}
