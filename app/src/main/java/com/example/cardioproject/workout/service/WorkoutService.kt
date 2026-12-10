package com.example.cardioproject.workout.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.cardioproject.MainActivity
import com.example.cardioproject.R

class WorkoutService : Service() {

    private var lastPhaseChangeTime: Long = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                lastPhaseChangeTime = 0L
                val notification = buildCustomNotification(
                    channelId = CHANNEL_LOW_ID,
                    isTabataEnabled = false,
                    timerText = "00:00:00",
                    subInfo = "",
                    heartRate = 0,
                    phaseColorInt = android.graphics.Color.WHITE,
                    hasPhaseChanged = false
                )
                startForeground(NOTIFICATION_ID, notification)
            }
            ACTION_UPDATE -> {
                val isTabataEnabled = intent.getBooleanExtra(EXTRA_IS_TABATA, false)
                val timerText = intent.getStringExtra(EXTRA_TIMER_TEXT) ?: "00:00"
                val subInfo = intent.getStringExtra(EXTRA_SUB_INFO) ?: ""
                val heartRate = intent.getIntExtra(EXTRA_HEART_RATE, 0)
                val phaseColorInt = intent.getIntExtra(EXTRA_PHASE_COLOR, android.graphics.Color.WHITE)
                val hasPhaseChanged = intent.getBooleanExtra(EXTRA_PHASE_CHANGED, false)

                if (hasPhaseChanged) {
                    lastPhaseChangeTime = System.currentTimeMillis()
                }

                val isRecentPhaseChange = (System.currentTimeMillis() - lastPhaseChangeTime) < 4000L
                val channelId = if (isRecentPhaseChange) CHANNEL_HIGH_ID else CHANNEL_LOW_ID

                val notification = buildCustomNotification(
                    channelId = channelId,
                    isTabataEnabled = isTabataEnabled,
                    timerText = timerText,
                    subInfo = subInfo,
                    heartRate = heartRate,
                    phaseColorInt = phaseColorInt,
                    hasPhaseChanged = isRecentPhaseChange
                )
                val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(NOTIFICATION_ID, notification)
            }
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val lowChannel = NotificationChannel(
                CHANNEL_LOW_ID,
                "Активная тренировка (Фон)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Постоянное тихое уведомление о ходе тренировки"
            }

            val highChannel = NotificationChannel(
                CHANNEL_HIGH_ID,
                "Оповещения о смене фаз",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Всплывающие баннеры при смене фазы Табаты"
            }

            manager.createNotificationChannel(lowChannel)
            manager.createNotificationChannel(highChannel)
        }
    }

    private fun buildCustomNotification(
        channelId: String,
        isTabataEnabled: Boolean,
        timerText: String,
        subInfo: String,
        heartRate: Int,
        phaseColorInt: Int,
        hasPhaseChanged: Boolean
    ): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteViews = RemoteViews(packageName, R.layout.notification_workout).apply {
            setInt(R.id.iv_notification_bg, "setColorFilter", phaseColorInt)

            setTextViewText(R.id.tv_notification_timer, timerText.ifBlank { "00:00" })

            if (isTabataEnabled && subInfo.isNotBlank()) {
                setTextViewText(R.id.tv_notification_sub_info, subInfo)
                setViewVisibility(R.id.tv_notification_sub_info, View.VISIBLE)
            } else {
                setViewVisibility(R.id.tv_notification_sub_info, View.GONE)
            }

            val hrText = if (heartRate > 0) "♥ $heartRate" else "♥ —"
            setTextViewText(R.id.tv_notification_hr, hrText)
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)
            .setCustomHeadsUpContentView(remoteViews)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(!hasPhaseChanged)
            .setContentIntent(pendingIntent)
            .setPriority(if (hasPhaseChanged) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_LOW_ID = "workout_channel_low_v4"
        const val CHANNEL_HIGH_ID = "workout_channel_high_v4"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.example.cardioproject.workout.action.START"
        const val ACTION_UPDATE = "com.example.cardioproject.workout.action.UPDATE"
        const val ACTION_STOP = "com.example.cardioproject.workout.action.STOP"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_IS_TABATA = "extra_is_tabata"
        const val EXTRA_TIMER_TEXT = "extra_timer_text"
        const val EXTRA_SUB_INFO = "extra_sub_info"
        const val EXTRA_HEART_RATE = "extra_heart_rate"
        const val EXTRA_PHASE_COLOR = "extra_phase_color"
        const val EXTRA_PHASE_CHANGED = "extra_phase_changed"

        fun start(context: Context, title: String) {
            val intent = Intent(context, WorkoutService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TITLE, title)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun update(
            context: Context,
            isTabataEnabled: Boolean,
            timerText: String,
            subInfo: String,
            heartRate: Int,
            phaseColorInt: Int,
            hasPhaseChanged: Boolean = false
        ) {
            val intent = Intent(context, WorkoutService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_IS_TABATA, isTabataEnabled)
                putExtra(EXTRA_TIMER_TEXT, timerText)
                putExtra(EXTRA_SUB_INFO, subInfo)
                putExtra(EXTRA_HEART_RATE, heartRate)
                putExtra(EXTRA_PHASE_COLOR, phaseColorInt)
                putExtra(EXTRA_PHASE_CHANGED, hasPhaseChanged)
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, WorkoutService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
