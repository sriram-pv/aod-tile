package com.aodtile.app

import android.content.Context
import android.provider.Settings

/**
 * The secure settings ColorOS reads for Always-On Display.
 * Key names and values come from the open-source TrueColorOS project
 * (tested there on ColorOS 17): master switch 2 = full screen, 1 = partial, 0 = off.
 */
object AodKeys {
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

    /** Current master value: "2" full screen, "1" partial, "0" off, or null if unset. */
    fun master(context: Context): String? =
        Settings.Secure.getString(context.contentResolver, MASTER)

    fun isOn(context: Context): Boolean = master(context).let { it == "1" || it == "2" }

    /** Turns AOD on (full screen) or off. Returns null on success, otherwise a short error. */
    fun apply(context: Context, on: Boolean): String? {
        val cr = context.contentResolver
        val pairs = if (on) ON else OFF
        return try {
            pairs.forEach { (k, v) -> Settings.Secure.putString(cr, k, v) }
            // ColorOS can reset related keys when the master switch moves, so verify once and rewrite.
            pairs.filter { (k, v) -> Settings.Secure.getString(cr, k) != v }
                .forEach { (k, v) -> Settings.Secure.putString(cr, k, v) }
            val wrong = pairs.count { (k, v) -> Settings.Secure.getString(cr, k) != v }
            if (wrong == 0) null else "$wrong keys not applied"
        } catch (e: SecurityException) {
            "Permission needed"
        }
    }
}
