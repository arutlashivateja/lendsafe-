package app.lendsafe.probe

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

/** Throwaway receiver. Only declares the force-lock policy and records when the admin was enabled or disabled. */
class ProbeAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        val p = context.getSharedPreferences("probe", Context.MODE_PRIVATE)
        p.edit().putLong("admin_enabled_wall", System.currentTimeMillis()).apply()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        val p = context.getSharedPreferences("probe", Context.MODE_PRIVATE)
        p.edit().putLong("admin_disabled_wall", System.currentTimeMillis()).apply()
    }
}
