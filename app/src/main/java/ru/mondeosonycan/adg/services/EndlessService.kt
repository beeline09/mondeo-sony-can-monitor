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
import ru.mondeosonycan.adg.source.PhoneDialer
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
            sessions.start(scope)
            link.start()
            deviceVolumes.start(scope)
        }
        // Everything the adapter sends goes into the exchange with the cluster: the frames it forwards
        // and, through the log of the console, whatever else
        scope.launch {
            container.connection.incoming.collect { container.link.onLine(it) }
        }
        // OK on a line of the book or of a list of calls, and «Перезвонить», dial on the phone
        scope.launch {
            container.link.dials.collect { number ->
                PhoneDialer.dial(this@EndlessService, number, container.state.state.value.phone.directDial)
            }
        }
        // The lists of calls come from the call log of the phone as long as the tab «Телефон» asks for it
        scope.launch {
            container.state.state.map { it.phone.callLog }.distinctUntilChanged().collect { on ->
                if (on) container.callLog.read()
            }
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
     * The notification is quiet: it only hangs in the shade, folded, without a sound, a peek or a
     * vibration, however often the state of the link changes. The importance of a channel is fixed
     * once the channel exists and only the user can change it afterwards, so the quiet one is a new
     * channel and the loud one of the earlier versions is deleted.
     *
     * `specialUse` has no runtime prerequisites, see the manifest for why it was chosen.
     * The type constant is inlined at compile time and is only passed where it exists.
     */
    @SuppressLint("InlinedApi")
    private fun showNotification(message: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.notification_channel_name), NotificationManager.IMPORTANCE_LOW).apply {
                setSound(null, null)
                enableVibration(false)
                enableLights(false)
                setShowBadge(false)
                description = getString(R.string.notification_channel_description)
            }
        )
        manager.getNotificationChannel(LEGACY_CHANNEL_ID)?.let { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }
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
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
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

        /** The notification of the service: quiet, see [showNotification]. */
        private const val CHANNEL_ID = "CONVERSE PLUS SERVICE QUIET CHANNEL"

        /** The channel of the earlier versions: it was loud, and its importance cannot be lowered from the app. */
        private const val LEGACY_CHANNEL_ID = "CONVERSE PLUS SUPPORT SERVICE CHANNEL"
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
