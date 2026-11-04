package app.lendsafe.probe

import android.app.Activity
import android.app.ActivityManager
import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.security.KeyStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory

/**
 * LendSafe Probe (Step B). THROWAWAY. Not product code.
 * It only reads device facts and runs a few user-triggered experiments, then lets the owner copy a
 * plain-text report. It requests no INTERNET permission, so it cannot send anything anywhere.
 * It never lists package names, accounts or any personal content.
 */
class MainActivity : Activity() {

    private lateinit var reportView: TextView
    private lateinit var prefs: SharedPreferences
    private var lastPromptResult: String = "not run"
    private var lastPinResult: String = "not run"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("probe", Context.MODE_PRIVATE)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(24, 24, 24, 24)

        val title = TextView(this)
        title.text = "LendSafe Probe (throwaway test, no internet permission)"
        title.textSize = 16f
        title.setTypeface(null, Typeface.BOLD)
        root.addView(title)

        addButton(root, "1. Refresh report") { refresh() }
        addButton(root, "2. Copy report to clipboard") { copyReport() }
        addButton(root, "Force-lock: activate device admin") { activateAdmin() }
        addButton(root, "Force-lock: LOCK NOW (screen locks)") { lockNow() }
        addButton(root, "Force-lock: deactivate device admin") { deactivateAdmin() }
        addButton(root, "Screen pinning: try startLockTask()") { tryPin() }
        addButton(root, "Screen pinning: stopLockTask()") { stopPin() }
        addButton(root, "Biometric or PIN prompt test") { testPrompt() }
        addButton(root, "Timer: start a test session (records boot count)") { startSession() }
        addButton(root, "Heartbeat service: start") { startHeartbeat() }
        addButton(root, "Heartbeat service: stop") { stopHeartbeat() }
        addButton(root, "Reset all counters") { resetCounters() }

        reportView = TextView(this)
        reportView.typeface = Typeface.MONOSPACE
        reportView.textSize = 11f
        reportView.setTextIsSelectable(true)
        reportView.setPadding(0, 24, 0, 0)
        root.addView(reportView)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    // ---------- UI helpers ----------

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.setOnClickListener { action() }
        parent.addView(b)
    }

    private fun toast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    private fun fmt(ms: Long): String {
        if (ms <= 0L) {
            return "never"
        }
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(ms))
    }

    // ---------- Managers ----------

    private fun dpm(): DevicePolicyManager {
        return getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    }

    private fun admin(): ComponentName {
        return ComponentName(this, ProbeAdminReceiver::class.java)
    }

    // ---------- Actions ----------

    private fun copyReport() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("LendSafe probe report", buildReport()))
        toast("Report copied. Paste it into the chat.")
    }

    private fun activateAdmin() {
        val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin())
        i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Probe test: only checks whether this app can lock the screen.")
        try {
            startActivity(i)
        } catch (e: Exception) {
            toast("Could not open the device admin screen: " + e.javaClass.simpleName)
        }
    }

    private fun lockNow() {
        if (!dpm().isAdminActive(admin())) {
            toast("Activate the device admin first.")
            return
        }
        prefs.edit().putLong("lock_called_wall", System.currentTimeMillis()).apply()
        try {
            dpm().lockNow()
        } catch (e: Exception) {
            toast("lockNow failed: " + e.javaClass.simpleName)
        }
    }

    private fun deactivateAdmin() {
        try {
            dpm().removeActiveAdmin(admin())
            toast("Device admin removed.")
        } catch (e: Exception) {
            toast("Could not remove: " + e.javaClass.simpleName)
        }
        refresh()
    }

    private fun tryPin() {
        try {
            startLockTask()
            lastPinResult = "startLockTask() called at " + fmt(System.currentTimeMillis())
        } catch (e: Exception) {
            lastPinResult = "error: " + e.javaClass.simpleName + " " + e.message
        }
        reportView.postDelayed({ refresh() }, 1500L)
    }

    private fun stopPin() {
        try {
            stopLockTask()
            lastPinResult = "stopLockTask() called at " + fmt(System.currentTimeMillis())
        } catch (e: Exception) {
            lastPinResult = "stop error: " + e.javaClass.simpleName + " " + e.message
        }
        reportView.postDelayed({ refresh() }, 800L)
    }

    private fun testPrompt() {
        try {
            val flags = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            val prompt = BiometricPrompt.Builder(this)
                .setTitle("Probe: unlock test")
                .setAllowedAuthenticators(flags)
                .build()
            prompt.authenticate(
                CancellationSignal(),
                mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        lastPromptResult = "success at " + fmt(System.currentTimeMillis())
                        refresh()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        lastPromptResult = "error " + errorCode + " (" + errString + ")"
                        refresh()
                    }

                    override fun onAuthenticationFailed() {
                        lastPromptResult = "one attempt failed (prompt still open)"
                        refresh()
                    }
                }
            )
        } catch (e: Exception) {
            lastPromptResult = "exception: " + e.javaClass.simpleName + " " + e.message
            refresh()
        }
    }

    private fun bootCount(): Int {
        return Settings.Global.getInt(contentResolver, Settings.Global.BOOT_COUNT, -1)
    }

    private fun startSession() {
        prefs.edit()
            .putLong("sess_start_elapsed", SystemClock.elapsedRealtime())
            .putInt("sess_start_boot", bootCount())
            .putLong("sess_start_wall", System.currentTimeMillis())
            .apply()
        toast("Test session started. Restart the phone, then open the app and copy the report.")
        refresh()
    }

    private fun startHeartbeat() {
        try {
            startForegroundService(Intent(this, HeartbeatService::class.java))
            toast("Heartbeat started. Leave the phone for an hour with the screen off, then copy the report.")
        } catch (e: Exception) {
            toast("Could not start: " + e.javaClass.simpleName)
        }
        reportView.postDelayed({ refresh() }, 1500L)
    }

    private fun stopHeartbeat() {
        stopService(Intent(this, HeartbeatService::class.java))
        reportView.postDelayed({ refresh() }, 800L)
    }

    private fun resetCounters() {
        val keep = prefs.getInt("boot_rx_count", 0)
        prefs.edit().clear().putInt("boot_rx_count", keep).apply()
        toast("Counters reset (boot-receiver count kept).")
        refresh()
    }

    private fun refresh() {
        reportView.text = buildReport()
    }

    // ---------- Report ----------

    private fun buildReport(): String {
        val sb = StringBuilder()
        fun line(label: String, value: String) {
            sb.append(label).append(": ").append(value).append("\n")
        }
        fun section(name: String) {
            sb.append("\n== ").append(name).append(" ==\n")
        }

        sb.append("LENDSAFE PROBE REPORT v0.0.1 (read-only facts plus your button presses)\n")
        line("Generated", fmt(System.currentTimeMillis()))

        section("Device")
        line("Brand / model", Build.BRAND + " / " + Build.MODEL)
        line("Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")")
        line("Security patch", Build.VERSION.SECURITY_PATCH)
        line("Build id", Build.DISPLAY)

        section("Lock state (OQ-02, F10)")
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        line("Screen lock set (isDeviceSecure)", km.isDeviceSecure.toString())
        line("Storage encryption status (3 = active)", dpm().storageEncryptionStatus.toString())
        line("ADB enabled", settingGlobal("adb_enabled"))
        line("Developer options enabled", settingGlobal("development_settings_enabled"))
        line("Lock-screen private notifications (secure setting)", settingSecure("lock_screen_allow_private_notifications"))
        line("Lock-screen show notifications (secure setting)", settingSecure("lock_screen_show_notifications"))

        section("Force-lock / device admin (OQ-12)")
        line("Feature device_admin", packageManager.hasSystemFeature(PackageManager.FEATURE_DEVICE_ADMIN).toString())
        line("Probe is active device admin", dpm().isAdminActive(admin()).toString())
        line("Admin enabled at", fmt(prefs.getLong("admin_enabled_wall", 0L)))
        line("Admin disabled at", fmt(prefs.getLong("admin_disabled_wall", 0L)))
        line("lockNow() last called at", fmt(prefs.getLong("lock_called_wall", 0L)))
        sb.append("  (after you unlock: did fingerprint or face work, or only the PIN? Tell the chat.)\n")

        section("Work profile / users (OQ-13, OQ-10)")
        line("Feature managed_users", packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS).toString())
        line(
            "isProvisioningAllowed(MANAGED_PROFILE)",
            try {
                dpm().isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).toString()
            } catch (e: Exception) {
                "error " + e.javaClass.simpleName
            }
        )
        val la = getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        line("User profiles visible to this app", la.profiles.size.toString())
        line("Probe is device owner", dpm().isDeviceOwnerApp(packageName).toString())
        line("Probe is profile owner", dpm().isProfileOwnerApp(packageName).toString())

        section("App visibility without QUERY_ALL_PACKAGES (OQ-11)")
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        line("Launchable apps found via <queries>", packageManager.queryIntentActivities(launcherIntent, 0).size.toString())
        line("getInstalledPackages count (visible set)", packageManager.getInstalledPackages(0).size.toString())
        sb.append("  (compare the first number with the number of icons in your app drawer)\n")

        section("Keystore and biometrics (OQ-23)")
        line("Keystore key, default", keystoreInfo(false))
        line("Keystore key, StrongBox requested", keystoreInfo(true))
        val bm = getSystemService(BiometricManager::class.java)
        line("canAuthenticate STRONG", canAuth(bm, BiometricManager.Authenticators.BIOMETRIC_STRONG))
        line("canAuthenticate WEAK", canAuth(bm, BiometricManager.Authenticators.BIOMETRIC_WEAK))
        line("canAuthenticate DEVICE_CREDENTIAL", canAuth(bm, BiometricManager.Authenticators.DEVICE_CREDENTIAL))
        line(
            "canAuthenticate STRONG or CREDENTIAL",
            canAuth(
                bm,
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        )
        line("Last prompt test", lastPromptResult)

        section("Screen pinning (OQ-14)")
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        line("Lock task mode now (0 none, 1 locked, 2 pinned)", am.lockTaskModeState.toString())
        line("Last pin action", lastPinResult)
        line("Pinning setting (system, lock_to_app_enabled)", settingSystem("lock_to_app_enabled"))

        section("Timer and reboot (OQ-24, N06)")
        val nowElapsed = SystemClock.elapsedRealtime()
        line("Uptime since boot (minutes)", (nowElapsed / 60000L).toString())
        line("Boot count now", bootCount().toString())
        line("Boot broadcast received (count)", prefs.getInt("boot_rx_count", 0).toString())
        line("Boot broadcast last received", fmt(prefs.getLong("boot_rx_wall", 0L)))
        val startElapsed = prefs.getLong("sess_start_elapsed", 0L)
        if (startElapsed > 0L) {
            val startBoot = prefs.getInt("sess_start_boot", -1)
            val rebooted = nowElapsed < startElapsed || (startBoot != -1 && bootCount() != startBoot)
            line("Test session started at", fmt(prefs.getLong("sess_start_wall", 0L)))
            line("Elapsed since session start (minutes)", ((nowElapsed - startElapsed) / 60000L).toString())
            line("Reboot since session start", if (rebooted) "YES: an elapsed-time timer is no longer valid" else "no")
        } else {
            line("Test session", "not started")
        }

        section("Background survival (OQ-15)")
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        line("Ignoring battery optimizations", pm.isIgnoringBatteryOptimizations(packageName).toString())
        line("Background restricted", am.isBackgroundRestricted.toString())
        line("Heartbeats written", prefs.getLong("hb_count", 0L).toString())
        line("Service created (times, 1 = never killed)", prefs.getInt("hb_creates", 0).toString())
        line("Last heartbeat", fmt(prefs.getLong("hb_last_wall", 0L)))
        line("Largest gap between heartbeats (seconds)", (prefs.getLong("hb_max_gap_ms", 0L) / 1000L).toString())
        sb.append("  (a big gap with creates = 1 is normal deep sleep. A bigger creates number means the phone killed the service.)\n")

        return sb.toString()
    }

    private fun settingGlobal(name: String): String {
        return try {
            Settings.Global.getInt(contentResolver, name).toString()
        } catch (e: Exception) {
            "unreadable"
        }
    }

    private fun settingSecure(name: String): String {
        return try {
            Settings.Secure.getInt(contentResolver, name).toString()
        } catch (e: Exception) {
            "unreadable"
        }
    }

    private fun settingSystem(name: String): String {
        return try {
            Settings.System.getInt(contentResolver, name).toString()
        } catch (e: Exception) {
            "unreadable"
        }
    }

    private fun canAuth(bm: BiometricManager, flags: Int): String {
        return try {
            val code = bm.canAuthenticate(flags)
            val name = when (code) {
                0 -> "SUCCESS"
                1 -> "HW_UNAVAILABLE"
                11 -> "NONE_ENROLLED"
                12 -> "NO_HARDWARE"
                15 -> "SECURITY_UPDATE_REQUIRED"
                -2 -> "UNSUPPORTED"
                else -> "OTHER"
            }
            code.toString() + " " + name
        } catch (e: Exception) {
            "error " + e.javaClass.simpleName
        }
    }

    private fun keystoreInfo(strongBox: Boolean): String {
        return try {
            val alias = "probe_key"
            val spec = KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setIsStrongBoxBacked(strongBox)
                .build()
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            generator.init(spec)
            val key: SecretKey = generator.generateKey()
            val factory = SecretKeyFactory.getInstance(key.algorithm, "AndroidKeyStore")
            val info = factory.getKeySpec(key, KeyInfo::class.java) as KeyInfo
            val store = KeyStore.getInstance("AndroidKeyStore")
            store.load(null)
            store.deleteEntry(alias)
            "created, inside secure hardware = " + info.isInsideSecureHardware
        } catch (e: Exception) {
            "failed: " + e.javaClass.simpleName
        }
    }
}
