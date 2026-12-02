package com.aren.thewitnesspuzzle.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.aren.thewitnesspuzzle.game.GameSettings;

public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(intent.getAction())) {
            Log.i(TAG, "Device rebooted, checking lockscreen state...");
            GameSettings settings = new GameSettings(context);
            // If lockscreen is configured or enabled
            boolean isServiceEnabled = context.getSharedPreferences("com.aren.thewitnesspuzzle.prefs", Context.MODE_PRIVATE)
                    .getBoolean("lockscreen_service_enabled", false);

            if (isServiceEnabled) {
                Intent serviceIntent = new Intent(context, LockscreenService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }
            }
        }
    }
}
