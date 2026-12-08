package com.aodtile.app

import android.content.Context
import android.provider.Settings
import android.util.Log

/**
 * The secure settings ColorOS reads for Always-On Display.
 * Key names and values come from the open-source TrueColorOS project
 * (tested there on ColorOS 17): master switch 2 = full screen, 1 = partial, 0 = off.
 * Writes go through Shizuku (shell user), so no special permission is needed in this app.
 */
object AodKeys {
    private const val TAG = "AodTile"
    private const val PREFS = "aod_tile"
    private const val MASTER = "Setting_AodState"

    private val ON = listOf(
        MASTER to "2",
        "Setting_AodState_Local" to "1",
        "Setting_AodUserEnergySavingSet" to "0",
        "panoramic_aod_enable" to "1",
        "oplus_keyguard_panoramic_aod_support" to "1",
        "oplus_keyguard_panoramic_aod_all_day_support" to "1",
    )

    private val OFF = ON.map { it.first to "0" }

    private const val KEEP_ON_CMD =
        "dumpsys activity service com.android.systemui/.keyguard.KeyguardService debug keep_aod_on 1"

    /** Current master value: "2" full screen, "1" partial, "0" off, or null if unknown. */
    fun master(context: Context): String? {
        val live = runCatching {
            Settings.Secure.getString(context.contentResolver, MASTER)
        }.getOrNull()
        return live ?: context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("last", null)
    }

    fun isOn(context: Context): Boolean = master(context).let { it == "1" || it == "2" }

    private fun puts(pairs: List<Pair<String, String>>): String =
        pairs.joinToString("; ") { (k, v) -> "settings put secure $k $v" }

    /** Blocking. Turns AOD on (full screen) or off. Returns null on success, otherwise a short error. */
    fun apply(context: Context, on: Boolean): String? {
        if (!Shell.isRunning()) return "Start Shizuku"
        if (!Shell.hasPermission()) return "Allow Shizuku"

        val pairs = if (on) ON else OFF
        // ColorOS can reset related keys when the master switch moves, so write the others once more after a pause.
        val command = puts(pairs) + "; sleep 0.5; " + puts(pairs.drop(1))
        val result = Shell.run(command)
        if (!result.ok) {
            Log.e(TAG, "settings put failed: exit=${result.exitCode} ${result.output}")
            return "Failed"
        }

        val target = pairs.first().second
        val live = runCatching {
            Settings.Secure.getString(context.contentResolver, MASTER)
        }.getOrNull()
        if (live != null && live != target) {
            Log.e(TAG, "master is $live, expected $target")
            return "Not applied"
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("last", target).apply()

        // Also ask SystemUI to skip the full-screen AOD timeout. Best effort; ignored if unsupported.
        if (on) {
            val keep = Shell.run(KEEP_ON_CMD)
            Log.i(TAG, "keep_aod_on exit=${keep.exitCode} ${keep.output}")
        }
        return null
    }
}
