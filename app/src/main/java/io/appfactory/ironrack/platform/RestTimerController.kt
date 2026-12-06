package io.appfactory.ironrack.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.appfactory.ironrack.IronRackApplication
import io.appfactory.ironrack.MainActivity
import io.appfactory.ironrack.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

data class RestTimerState(
    val isRunning: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 90,
    val label: String = "Rest Timer",
) {
    val progress: Float
        get() = if (totalSeconds > 0) (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}

/**
 * Live rest-timer countdown controller with persistent Android notification
 * featuring inline `+30s` and `Skip` actions.
 */
class RestTimerController(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun start(seconds: Int, label: String = "Rest Timer") {
        val clamped = seconds.coerceIn(10, 600)
        timerJob?.cancel()
        _state.value =
            RestTimerState(
                isRunning = true,
                remainingSeconds = clamped,
                totalSeconds = clamped,
                label = label,
            )
        postNotification(_state.value)
        timerJob =
            scope.launch {
                while (_state.value.isRunning && _state.value.remainingSeconds > 0) {
                    delay(1_000L)
                    val updated =
                        _state.updateAndGet { current ->
                            if (!current.isRunning || current.remainingSeconds <= 0) {
                                current
                            } else {
                                val next = (current.remainingSeconds - 1).coerceAtLeast(0)
                                current.copy(remainingSeconds = next, isRunning = next > 0)
                            }
                        }
                    if (updated.isRunning) {
                        postNotification(updated)
                    } else if (updated.remainingSeconds == 0) {
                        postFinishedNotification(updated.label)
                        break
                    }
                }
            }
    }

    fun addSeconds(delta: Int = 30) {
        if (!_state.value.isRunning) {
            start(delta.coerceAtLeast(30), _state.value.label)
            return
        }
        val updated =
            _state.updateAndGet { current ->
                if (!current.isRunning) {
                    current
                } else {
                    val nextRemaining = (current.remainingSeconds + delta).coerceIn(5, 600)
                    current.copy(
                        remainingSeconds = nextRemaining,
                        totalSeconds = maxOf(current.totalSeconds, nextRemaining),
                    )
                }
            }
        if (updated.isRunning) {
            postNotification(updated)
        }
    }

    fun skip() {
        timerJob?.cancel()
        _state.updateAndGet { RestTimerState(isRunning = false, remainingSeconds = 0, totalSeconds = it.totalSeconds) }
        cancelNotification()
    }

    fun close() {
        skip()
        scope.cancel()
    }

    private val locContext: Context
        get() = AppLocaleManager.wrapContext(context)

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    locContext.getString(R.string.notif_channel_rest_name),
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = locContext.getString(R.string.notif_channel_rest_desc)
                }
            manager.createNotificationChannel(channel)
        }
    }

    private fun canPostNotifications(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    private fun postNotification(timerState: RestTimerState) {
        if (!canPostNotifications()) return
        runCatching {
            ensureChannel()
            val openIntent =
                PendingIntent.getActivity(
                    context,
                    REQ_OPEN,
                    Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            val addIntent =
                PendingIntent.getBroadcast(
                    context,
                    REQ_ADD_30,
                    Intent(context, RestTimerActionReceiver::class.java).apply { action = ACTION_ADD_30 },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            val skipIntent =
                PendingIntent.getBroadcast(
                    context,
                    REQ_SKIP,
                    Intent(context, RestTimerActionReceiver::class.java).apply { action = ACTION_SKIP },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )

            val displayLabel =
                if (timerState.label == "Rest Timer") {
                    locContext.getString(R.string.rest_timer_default_label)
                } else {
                    timerState.label
                }
            val notification =
                NotificationCompat
                    .Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_tile_rest_timer)
                    .setContentTitle(
                        locContext.getString(R.string.notif_rest_running_title, displayLabel, timerState.formattedTime),
                    )
                    .setContentText(locContext.getString(R.string.notif_rest_running_text))
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setProgress(timerState.totalSeconds, timerState.remainingSeconds, false)
                    .setContentIntent(openIntent)
                    .addAction(0, locContext.getString(R.string.notif_rest_action_add_30), addIntent)
                    .addAction(0, locContext.getString(R.string.notif_rest_action_skip), skipIntent)
                    .build()

            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
                // Runtime POST_NOTIFICATIONS permission not granted
            }
        }
    }

    private fun postFinishedNotification(label: String) {
        if (!canPostNotifications()) return
        runCatching {
            ensureChannel()
            val displayLabel =
                if (label == "Rest Timer") {
                    locContext.getString(R.string.rest_timer_default_label)
                } else {
                    label
                }
            val notification =
                NotificationCompat
                    .Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notif_barbell)
                    .setContentTitle(locContext.getString(R.string.notif_rest_finished_title))
                    .setContentText(locContext.getString(R.string.notif_rest_finished_text, displayLabel))
                    .setAutoCancel(true)
                    .build()
            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
                // Runtime POST_NOTIFICATIONS permission not granted
            }
        }
    }

    private fun cancelNotification() {
        runCatching { NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID) }
    }

    companion object {
        const val CHANNEL_ID = "ironrack_rest_timer"
        const val NOTIFICATION_ID = 2401
        const val ACTION_ADD_30 = "io.appfactory.ironrack.action.REST_ADD_30"
        const val ACTION_SKIP = "io.appfactory.ironrack.action.REST_SKIP"
        private const val REQ_OPEN = 2410
        private const val REQ_ADD_30 = 2411
        private const val REQ_SKIP = 2412
    }
}

class RestTimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? IronRackApplication ?: return
        when (intent?.action) {
            RestTimerController.ACTION_ADD_30 -> app.container.restTimerController.addSeconds(30)
            RestTimerController.ACTION_SKIP -> app.container.restTimerController.skip()
        }
    }
}
