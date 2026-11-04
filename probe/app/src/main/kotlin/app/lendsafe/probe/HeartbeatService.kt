package app.lendsafe.probe

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock

/**
 * Throwaway foreground service. Writes a heartbeat every 10 seconds so we can see whether the phone
 * (Realme or any other brand) kills or freezes a foreground service. Answers OQ-15.
 * A gap can also be normal deep sleep, so the report shows both the gap and how many times the
 * service was re-created (a re-creation means it was killed and restarted).
 */
class HeartbeatService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: SharedPreferences

    private val tick = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            val last = prefs.getLong("hb_last_elapsed", 0L)
            var maxGap = prefs.getLong("hb_max_gap_ms", 0L)
            if (last > 0L && now > last) {
                val gap = now - last
                if (gap > maxGap) {
                    maxGap = gap
                }
            }
            prefs.edit()
                .putLong("hb_last_elapsed", now)
                .putLong("hb_last_wall", System.currentTimeMillis())
                .putLong("hb_max_gap_ms", maxGap)
                .putLong("hb_count", prefs.getLong("hb_count", 0L) + 1L)
                .apply()
            handler.postDelayed(this, 10000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("probe", Context.MODE_PRIVATE)
        prefs.edit().putInt("hb_creates", prefs.getInt("hb_creates", 0) + 1).apply()

        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel("probe", "Probe heartbeat", NotificationManager.IMPORTANCE_LOW)
        manager.createNotificationChannel(channel)
        val notification = Notification.Builder(this, "probe")
            .setContentTitle("LendSafe Probe: heartbeat running")
            .setContentText("Throwaway test. Stop it from the app.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        handler.removeCallbacks(tick)
        handler.post(tick)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
