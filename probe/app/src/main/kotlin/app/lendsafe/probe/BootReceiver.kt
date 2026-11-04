package app.lendsafe.probe

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Records that the boot broadcast arrived (answers OQ-24). Does nothing else. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val p = context.getSharedPreferences("probe", Context.MODE_PRIVATE)
            p.edit()
                .putLong("boot_rx_wall", System.currentTimeMillis())
                .putInt("boot_rx_count", p.getInt("boot_rx_count", 0) + 1)
                .apply()
        }
    }
}
