package com.aren.thewitnesspuzzle.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.aren.thewitnesspuzzle.MainActivity;
import com.aren.thewitnesspuzzle.R;
import com.aren.thewitnesspuzzle.game.Game;
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactoryManager;
import com.aren.thewitnesspuzzle.ui.LockscreenActivity;

public class LockscreenService extends Service {

    private static final String TAG = "LockscreenService";
    public static final String CHANNEL_ID = "com.aren.thewitnesspuzzle.lockscreen_v2";
    public static final String ACTION_UNLOCK = "com.aren.thewitnesspuzzle.ACTION_UNLOCK";

    public ScreenReceiver mReceiver = null;
    public Game game;
    public PuzzleFactoryManager puzzleFactoryManager;

    public final Handler handler = new Handler(Looper.getMainLooper());

    private long screenOffTimestamp = 0;
    private boolean isScreenLocked = false;

    private final Runnable lockRunnable = new Runnable() {
        @Override
        public void run() {
            if (isScreenLocked) {
                launchLockscreenActivity();
            }
        }
    };

    public LockscreenService() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "onCreate");

        game = new Game(this, Game.Mode.PLAY);
        puzzleFactoryManager = new PuzzleFactoryManager(this);

        mReceiver = new ScreenReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(mReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(mReceiver, filter);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                new Intent(this, MainActivity.class),
                pendingFlags
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "The Witness Lock Screen",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Maintains lock screen puzzle overlay active");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.app_name))
                .setContentText("The Witness Lock Screen is active")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        if (Build.VERSION.SDK_INT >= 34) { // Android 14+
            startForeground(2277, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(2277, notification, 0);
        } else {
            startForeground(2277, notification);
        }

        return START_STICKY;
    }

    public class ScreenReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || intent.getAction() == null) return;

            if (intent.getAction().equals(Intent.ACTION_SCREEN_OFF)) {
                Log.i(TAG, "SCREEN_OFF");

                screenOffTimestamp = System.currentTimeMillis();
                isScreenLocked = true;

                int delay = game.getSettings().getLockDelay();
                handler.removeCallbacks(lockRunnable);
                if (delay <= 0) {
                    launchLockscreenActivity();
                } else {
                    handler.postDelayed(lockRunnable, delay * 1000L);
                }
            } else if (intent.getAction().equals(Intent.ACTION_SCREEN_ON)) {
                Log.i(TAG, "SCREEN_ON");

                long elapsed = System.currentTimeMillis() - screenOffTimestamp;
                int delay = game.getSettings().getLockDelay();

                if (isScreenLocked && elapsed >= (delay * 1000L)) {
                    launchLockscreenActivity();
                } else if (elapsed < (delay * 1000L)) {
                    // Woken before lock delay elapsed: cancel lock
                    isScreenLocked = false;
                    handler.removeCallbacks(lockRunnable);
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "onDestroy");
        if (mReceiver != null) {
            unregisterReceiver(mReceiver);
        }
        unlockScreen();
    }

    public void lockScreen() {
        launchLockscreenActivity();
    }

    public void launchLockscreenActivity() {
        Intent intent = new Intent(this, LockscreenActivity.class);
        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        );

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                this,
                1001,
                intent,
                pendingFlags
        );

        // Update foreground notification with full-screen intent for reliable wake up over keyguard
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.app_name))
                .setContentText("The Witness Lock Screen is active")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(fullScreenPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build();

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(2277, notification);
        }

        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to start LockscreenActivity: " + e.getMessage());
        }
    }

    public void unlockScreen() {
        isScreenLocked = false;
        handler.removeCallbacks(lockRunnable);

        // Notify LockscreenActivity to finish if running
        Intent unlockIntent = new Intent(ACTION_UNLOCK);
        unlockIntent.setPackage(getPackageName());
        sendBroadcast(unlockIntent);
    }

    public boolean isLocked() {
        return isScreenLocked || LockscreenActivity.Companion.isRunning();
    }
}
