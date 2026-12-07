package compress.joshattic.us.queue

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
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import compress.joshattic.us.MainActivity
import compress.joshattic.us.R
import compress.joshattic.us.model.QueueItem
import compress.joshattic.us.model.QueueStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Keeps the process in the foreground while the queue has work, so compression
 * continues with the screen off or the app in the background.
 */
class CompressionService : Service() {
    /** Android 12 and older: notification texts in the language picked with the flag button. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(compress.joshattic.us.utils.AppLanguage.wrap(newBase))
    }

    companion object {
        private const val CHANNEL_ID = "compression_queue"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_CANCEL_ALL = "compress.joshattic.us.action.CANCEL_ALL"
        private const val WAKE_LOCK_TIMEOUT_MS = 6 * 60 * 60 * 1000L

        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, CompressionService::class.java))
            } catch (e: Exception) {
                // Starting from the background can be refused; the queue still runs while the app is open.
                e.printStackTrace()
            }
        }
    }

    private data class Summary(val position: Int, val total: Int, val percent: Int, val name: String?)

    private var observeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        val type = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            else -> 0
        }
        val notification = buildNotification(summarize(CompressionQueue.items.value))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Called directly: ServiceCompat masks out types it doesn't know (mediaProcessing),
            // which leaves "none" and is rejected on Android 15+.
            startForeground(NOTIFICATION_ID, notification, type)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (intent?.action == ACTION_CANCEL_ALL) {
            CompressionQueue.cancelAll()
        }

        acquireWakeLock()
        if (observeJob == null) {
            observeJob = CompressionQueue.scope.launch {
                CompressionQueue.items
                    .map { items -> if (items.any { it.isActive }) summarize(items) else null }
                    .distinctUntilChanged()
                    .collect { summary ->
                        if (summary == null) {
                            stopQueueService()
                        } else {
                            notifySafely(buildNotification(summary))
                        }
                    }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        observeJob?.cancel()
        observeJob = null
        releaseWakeLock()
        super.onDestroy()
    }

    private fun stopQueueService() {
        observeJob?.cancel()
        observeJob = null
        releaseWakeLock()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun summarize(items: List<QueueItem>): Summary {
        // Count the current batch: everything that is finished, running or waiting, excluding drafts.
        val batch = items.filter { it.status != QueueStatus.DRAFT }
        val current = batch.firstOrNull { it.status == QueueStatus.COMPRESSING }
        val position = if (current != null) batch.indexOf(current) + 1 else batch.count { !it.isActive }
        return Summary(
            position = position,
            total = batch.size,
            percent = ((current?.progress ?: 0f) * 100).toInt().coerceIn(0, 100),
            name = current?.name
        )
    }

    private fun buildNotification(summary: Summary): android.app.Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, CompressionService::class.java).setAction(ACTION_CANCEL_ALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_vp_notification)
            .setContentTitle(getString(R.string.queue_notification_title, summary.position, summary.total, summary.percent))
            .setContentText(summary.name ?: "")
            .setProgress(100, summary.percent, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.queue_cancel_all), cancelIntent)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun notifySafely(notification: android.app.Notification) {
        try {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Notification permission denied; the service keeps running without visible updates.
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(R.string.queue_notification_channel), NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "VidPressor:queue").apply {
            setReferenceCounted(false)
            acquire(WAKE_LOCK_TIMEOUT_MS)
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {}
        wakeLock = null
    }
}
