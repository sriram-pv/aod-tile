# AOD Tile

A Quick Settings tile that turns Always-On Display on (full screen) and off on a OnePlus phone running ColorOS 17.

It writes the same secure settings the TrueColorOS project documents for the AOD switch
(Setting_AodState: 2 = full screen, 1 = partial, 0 = off, plus five related keys). The writes run as the shell user
through Shizuku, so the app needs no special permission. When turning AOD on it also asks SystemUI to skip the
full-screen AOD timeout (best effort).

Not tested on a device by the author.

## Use

1. Install the Shizuku app and start it (in the Shizuku app: Start via Wireless debugging, or run the computer command it shows).
2. Install AodTile.apk from the Releases page and open the AOD Tile app.
3. Tap Allow Shizuku access.
4. Pull down Quick Settings, tap the pencil, and drag the Always-On Display tile into the panel.

Shizuku stops when the phone restarts, so start it again after a reboot.

Key names come from https://github.com/thedeadunknown/TrueColorOS (Apache-2.0).
