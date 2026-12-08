package com.aodtile.app

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class AodTileService : TileService() {

    private val main = Handler(Looper.getMainLooper())

    override fun onStartListening() {
        render(null)
    }

    override fun onClick() {
        if (!Shell.isRunning()) {
            render("Start Shizuku")
            return
        }
        if (!Shell.hasPermission()) {
            openApp()
            return
        }
        val turnOn = !AodKeys.isOn(this)
        qsTile?.let {
            it.subtitle = "Working"
            it.updateTile()
        }
        val appContext = applicationContext
        Thread {
            val error = AodKeys.apply(appContext, turnOn)
            main.post { render(error) }
        }.start()
    }

    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            val pending = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            startActivityAndCollapse(pending)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun render(error: String?) {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_label)
        tile.state = if (AodKeys.isOn(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.subtitle = error ?: when (AodKeys.master(this)) {
            "2" -> "Full screen"
            "1" -> "Partial"
            else -> "Off"
        }
        tile.updateTile()
    }
}
