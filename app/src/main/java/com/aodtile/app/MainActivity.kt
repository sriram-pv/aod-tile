package com.aodtile.app

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import rikka.shizuku.Shizuku

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var allow: Button
    private lateinit var test: Button

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { _, _ -> runOnUiThread { refresh() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()

        status = TextView(this).apply { textSize = 16f; setTextIsSelectable(true) }
        allow = Button(this).apply {
            text = "Allow Shizuku access"
            setOnClickListener { runCatching { Shizuku.requestPermission(100) } }
        }
        test = Button(this).apply {
            text = "Toggle Always-On Display now (test)"
            setOnClickListener { toggleNow() }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            addView(status)
            addView(allow)
            addView(test)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    override fun onStart() {
        super.onStart()
        runCatching { Shizuku.addRequestPermissionResultListener(permissionListener) }
    }

    override fun onStop() {
        runCatching { Shizuku.removeRequestPermissionResultListener(permissionListener) }
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun shizukuInstalled(): Boolean =
        listOf("moe.shizuku.privileged.api", "moe.shizuku.manager").any { pkg ->
            runCatching { packageManager.getPackageInfo(pkg, 0); true }.getOrDefault(false)
        }

    private fun refresh() {
        val running = Shell.isRunning()
        val allowed = Shell.hasPermission()
        allow.visibility = if (running && !allowed) View.VISIBLE else View.GONE
        test.visibility = if (allowed) View.VISIBLE else View.GONE
        status.text = "Always-On Display tile\n\n" + when {
            allowed -> "Ready. Pull down Quick Settings, tap the pencil, and drag the " +
                "\"Always-On Display\" tile into your panel."
            running -> "Shizuku is running. Tap the button below and allow access."
            shizukuInstalled() -> "Shizuku is installed but not running. Open the Shizuku app and " +
                "start it (Start via Wireless debugging, or the computer command it shows), then come back."
            else -> "Shizuku is not installed. Install the Shizuku app, start it, then come back here."
        }
    }

    private fun toggleNow() {
        test.isEnabled = false
        val ctx = applicationContext
        Thread {
            val error = AodKeys.apply(ctx, !AodKeys.isOn(ctx))
            runOnUiThread {
                test.isEnabled = true
                status.text = if (error == null) {
                    "Done. Always-On Display is now: " + (AodKeys.master(ctx) ?: "unknown")
                } else {
                    "Could not toggle: $error"
                }
            }
        }.start()
    }
}
