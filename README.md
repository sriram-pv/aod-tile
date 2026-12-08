# AOD Tile

A Quick Settings tile that turns Always-On Display on (full screen) and off on a OnePlus phone running ColorOS 17.

It writes the same secure settings the TrueColorOS project documents for the AOD switch:
Setting_AodState (2 = full screen, 1 = partial, 0 = off), Setting_AodState_Local, Setting_AodUserEnergySavingSet,
panoramic_aod_enable, oplus_keyguard_panoramic_aod_support, oplus_keyguard_panoramic_aod_all_day_support.

Not compiled or tested on a device by the author. Check the key first (step 0) before building.

## Steps

0. Check the key exists on your phone (USB debugging on, phone connected):
   adb shell settings get secure Setting_AodState
   It should print 2 while full-screen AOD is on.
1. Install Android Studio, choose File > Open, and select this AodTile folder. Accept the prompts to install the
   SDK platform and let Gradle sync finish.
2. Build > Build Bundle(s) / APK(s) > Build APK(s). The file is app/build/outputs/apk/debug/app-debug.apk
3. Install it: adb install app\build\outputs\apk\debug\app-debug.apk
4. Grant the permission once: adb shell pm grant com.aodtile.app android.permission.WRITE_SECURE_SETTINGS
5. On the phone, pull down Quick Settings, tap the pencil, and drag the Always-On Display tile into the panel.

## Notes

- The keep-on trick (keep_aod_on) is separate from this tile and still needs re-running after a reboot.
- If step 4 fails with a SecurityException, look in Developer options for a switch like "Disable permission monitoring",
  turn it on, and run the command again.
- Source for the key names: https://github.com/thedeadunknown/TrueColorOS (Apache-2.0).
