package com.aodtile.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val granted = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

        val status = if (granted) {
            "Permission: granted. Pull down Quick Settings, tap the pencil, and drag the " +
                "\"Always-On Display\" tile into your panel."
        } else {
            "Permission: NOT granted yet.\n\nOn your PC, with USB debugging on, run:\n\n" +
                "adb shell pm grant com.aodtile.app android.permission.WRITE_SECURE_SETTINGS\n\n" +
                "Then reopen this screen."
        }

        val pad = (20 * resources.displayMetrics.density).toInt()
        val text = TextView(this).apply {
            textSize = 16f
            setPadding(pad, pad * 2, pad, pad)
            setTextIsSelectable(true)
            this.text = "Always-On Display tile\n\n$status"
        }
        setContentView(ScrollView(this).apply { addView(text) })
    }
}
