package ru.mondeosonycan.adg.services

import android.annotation.SuppressLint
import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.App
import ru.mondeosonycan.adg.MainActivity
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.container
import ru.mondeosonycan.adg.transport.describe
import ru.mondeosonycan.adg.utils.Actions

/**
 * Foreground service that makes the cluster emulator work: it keeps the link to the adapter
 * and sends the frames while it runs.
 */
class EndlessService : Service() {

    private var serviceScope: CoroutineScope? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val container get() = application.container

    override fun onCreate() {
        super.onCreate()
        showNotification(getString(R.string.notification_waiting))
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // A null intent means the system restarted the service
        if (intent?.action == Actions.STOP.name) stopService() else startService()
        // The service is started again if the system kills it
        return START_REDELIVER_INTENT
    }

    override fun onDestroy() {
        if (serviceScope != null) stopWork()
        releaseWakeLock()
        isStarted = false
        super.onDestroy()
    }

    // The lock is held for as long as the emulator runs on purpose
    @SuppressLint("WakelockTimeout")
    private fun startService() {
        if (serviceScope != null) return
        // The scope runs its coroutines one at a time, so the frames that are due at the same
        // moment reach the cluster in a fixed order
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default.limitedParallelism(1))
        serviceScope = scope
        isStarted = true
        container.settings.isServiceEnabled = true

        // The frames have to keep their timing with the screen off as well, when nothing else
        // would keep the device awake
        wakeLock = getSystemService(PowerManager::class.java)
            ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MondeoConvers::emulator")
            ?.apply { acquire() }

        with(container) {
            connection.start()
            engine.start(scope)
            headUnit.start(scope)
            nowPlaying.start(scope)
        }
        scope.launch {
            container.connection.state
                .map { it.describe(this@EndlessService) }
                .distinctUntilChanged()
                .collect { showNotification(it) }
        }
    }

    private fun stopService() {
        stopWork()
        container.settings.isServiceEnabled = false
        isStarted = false
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopWork() {
        val scope = serviceScope ?: return
        serviceScope = null
        with(container) {
            nowPlaying.stop()
            headUnit.stop()
            connection.stop()
        }
        scope.cancel()
        releaseWakeLock()
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    /**
     * Makes the service foreground, or replaces its notification when called again,
     * so that it shows the state of the link.
     *
     * `specialUse` has no runtime prerequisites, see the manifest for why it was chosen.
     * The type constant is inlined at compile time and is only passed where it exists.
     */
    @SuppressLint("InlinedApi")
    private fun showNotification(message: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.notification_channel_name), NotificationManager.IMPORTANCE_HIGH).apply {
                enableVibration(false)
                enableLights(false)
                description = getString(R.string.notification_channel_description)
            }
        )
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mondeo_notif_icons)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(message)
            .setAutoCancel(false)
            .setSound(null)
            .setContentIntent(openApp)
            .build()
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
    }

    companion object {

        private const val TAG = "EndlessService"

        /** Kept from the original app, so an update finds its channel and notification in place. */
        private const val CHANNEL_ID = "CONVERSE PLUS SUPPORT SERVICE CHANNEL"
        private const val NOTIFICATION_ID = 1426

        /** Whether a started instance is alive right now. */
        @Volatile
        var isStarted = false
            private set

        /**
         * Starts the service, or does nothing when it is already running.
         *
         * Starting a foreground service is forbidden from the background starting from Android 12,
         * and the process can well be created in the background, e.g. for the notification listener.
         * Such a refusal is expected: the service will be started at the next allowed moment,
         * like opening the activity or booting the device.
         */
        fun start(context: Context) {
            if (isStarted) return
            val intent = Intent(context, EndlessService::class.java).setAction(Actions.START.name)
            try {
                context.startForegroundService(intent)
            } catch (e: IllegalStateException) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || e !is ForegroundServiceStartNotAllowedException) throw e
                Log.e(TAG, "Service can't be started from the background now", e)
            }
        }
    }
}
