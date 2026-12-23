package com.example.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MlFinderApplication
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BackgroundSyncService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var monitorJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = application as? MlFinderApplication
        val coordinator = app?.coordinator

        val initialText = coordinator?.currentProgressText()
            ?: "Memproses pencarian & pemeriksaan akun..."

        startForegroundSafely(buildProgressNotification(initialText))

        if (coordinator == null || !coordinator.hasActiveWork()) {
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            coordinator.backgroundTaskStatus.collectLatest { status ->
                if (!status.isRunning) {
                    stopForegroundAndSelf()
                } else {
                    updateProgressNotification(status.progressMessage)
                }
            }
        }

        return START_NOT_STICKY
    }

    private fun startForegroundSafely(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                ONGOING_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } else {
            startForeground(ONGOING_NOTIFICATION_ID, notification)
        }
    }

    private fun updateProgressNotification(message: String) {
        if (!canPostNotifications()) return
        val manager = NotificationManagerCompat.from(this)
        runCatching {
            manager.notify(ONGOING_NOTIFICATION_ID, buildProgressNotification(message))
        }
    }

    private fun stopForegroundAndSelf() {
        monitorJob?.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildProgressNotification(message: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(message)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setProgress(0, 0, true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun ensureNotificationChannel() {
        ensureChannel(this)
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "MLFinder_background_sync"
        const val RESULT_CHANNEL_ID = "MLFinder_background_result"
        const val ONGOING_NOTIFICATION_ID = 4101
        const val RESULT_NOTIFICATION_ID = 4102

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val progressChannel = NotificationChannel(
                    CHANNEL_ID,
                    "Proses Pencarian & Cek Skin",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Menjaga pencarian pemain dan pemeriksaan skin tetap berjalan di latar belakang."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(progressChannel)
            }
            if (manager.getNotificationChannel(RESULT_CHANNEL_ID) == null) {
                val resultChannel = NotificationChannel(
                    RESULT_CHANNEL_ID,
                    "Hasil Latar Belakang",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Pemberitahuan saat pencarian atau pemeriksaan akun selesai di latar belakang."
                }
                manager.createNotificationChannel(resultChannel)
            }
        }

        fun start(context: Context) {
            ensureChannel(context)
            val intent = Intent(context, BackgroundSyncService::class.java)
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun postCompletionNotificationIfAllowed(
            context: Context,
            title: String,
            body: String,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }
            ensureChannel(context)
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(context, RESULT_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .build()

            runCatching {
                NotificationManagerCompat.from(context).notify(RESULT_NOTIFICATION_ID, notification)
            }
        }
    }
}
