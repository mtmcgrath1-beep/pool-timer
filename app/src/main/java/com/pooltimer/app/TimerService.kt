package com.pooltimer.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class TimerService : Service() {
    companion object {
        const val ACTION_START = "com.pooltimer.action.START"
        const val ACTION_STOP = "com.pooltimer.action.STOP"
        const val ACTION_TICK = "com.pooltimer.action.TICK"
        const val EXTRA_START_MS = "extra_start_ms"

        private const val CHANNEL_ID = "timer_channel"
        private const val NOTIF_ID = 1001
    }

    private var startMs: Long = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            val elapsed = (System.currentTimeMillis() - startMs) / 1000
            updateNotification(elapsed)
            // broadcast tick
            val b = Intent(ACTION_TICK).apply { putExtra("elapsed", elapsed) }
            sendBroadcast(b)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startMs = intent.getLongExtra(EXTRA_START_MS, System.currentTimeMillis())
                createChannel()
                startForeground(NOTIF_ID, buildNotification(0))
                handler.post(ticker)
            }
            ACTION_STOP -> {
                handler.removeCallbacks(ticker)
                stopForeground(true)
                stopSelf()
            }
            else -> {}
        }
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val chan = NotificationChannel(CHANNEL_ID, "Timer", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(chan)
        }
    }

    private fun updateNotification(elapsedSec: Long) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(elapsedSec))
    }

    private fun buildNotification(elapsedSec: Long) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Pool Timer")
            .setContentText(formatElapsed(elapsedSec))
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .addAction(android.R.drawable.ic_media_pause, "Stop", PendingIntent.getService(this, 0, Intent(this, TimerService::class.java).apply { action = ACTION_STOP }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .build()

    private fun formatElapsed(s: Long): String {
        val mm = s / 60
        val ss = s % 60
        return "%02d:%02d".format(mm, ss)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(ticker)
    }
}
