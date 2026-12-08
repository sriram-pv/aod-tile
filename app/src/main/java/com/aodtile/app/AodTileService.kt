package com.aodtile.app

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class AodTileService : TileService() {

    override fun onStartListening() {
        render(null)
    }

    override fun onClick() {
        val error = AodKeys.apply(this, !AodKeys.isOn(this))
        render(error)
    }

    private fun render(error: String?) {
        val tile = qsTile ?: return
        val master = AodKeys.master(this)
        tile.label = getString(R.string.tile_label)
        tile.state = if (AodKeys.isOn(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.subtitle = error ?: when (master) {
            "2" -> "Full screen"
            "1" -> "Partial"
            else -> "Off"
        }
        tile.updateTile()
    }
}
