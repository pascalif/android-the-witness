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
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.WindowManager;

import androidx.core.app.NotificationCompat;

import com.aren.thewitnesspuzzle.MainActivity;
import com.aren.thewitnesspuzzle.R;
import com.aren.thewitnesspuzzle.game.Game;
import com.aren.thewitnesspuzzle.puzzle.animation.PuzzleFadeInAnimation;
import com.aren.thewitnesspuzzle.puzzle.animation.PuzzleFadeOutAnimation;
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactory;
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactoryManager;
import com.aren.thewitnesspuzzle.puzzle.sound.Sounds;
import com.aren.thewitnesspuzzle.render.PuzzleRenderer;
import com.aren.thewitnesspuzzle.ui.LockscreenActivity;

import java.util.Random;

public class LockscreenService extends Service {

    private static final String TAG = "LockscreenService";
    public static final String CHANNEL_ID = "com.aren.thewitnesspuzzle.lockscreen";
    public static final String ACTION_UNLOCK = "com.aren.thewitnesspuzzle.ACTION_UNLOCK";

    public ScreenReceiver mReceiver = null;
    public Game game;
    public PuzzleFactoryManager puzzleFactoryManager;
    public PuzzleRenderer puzzle;

    public int phoneState = TelephonyManager.CALL_STATE_IDLE;
    public boolean interrupted = false;
    public int lockToken = 0;
    public final Handler handler = new Handler(Looper.getMainLooper());
    private int sequenceIndex = 0;

    public LockscreenService() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "onCreate");

        game = new Game(this, Game.Mode.PLAY);
        game.setOnSolved(new Runnable() {
            @Override
            public void run() {
                PuzzleFactoryManager.Profile profile = puzzleFactoryManager.getLockProfile();
                if (profile.getType() == PuzzleFactoryManager.ProfileType.DEFAULT) {
                    unlockScreen();
                    puzzle = null;
                } else if (profile.getType() == PuzzleFactoryManager.ProfileType.SEQUENCE) {
                    setRandomPuzzle();
                    if (puzzle == null) {
                        unlockScreen();
                        game.stopExternalSound();
                        game.stopTimerMode();
                    } else {
                        game.setPuzzle(puzzle);
                        game.update();
                    }
                }
            }
        });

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

        try {
            TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            if (telephonyManager != null) {
                telephonyManager.listen(phoneListener, PhoneStateListener.LISTEN_CALL_STATE);
            }
        } catch (SecurityException ignored) {
            Log.w(TAG, "Telephony permission not granted");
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
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Maintains lock screen puzzle overlay active");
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
                .setPriority(NotificationCompat.PRIORITY_LOW)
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

                if (phoneState != TelephonyManager.CALL_STATE_IDLE) return;

                if (puzzleFactoryManager.getLockProfile().getType() == PuzzleFactoryManager.ProfileType.SEQUENCE && isLocked() && puzzle != null) {
                    game.stopExternalSound();
                    game.stopTimerMode();
                    game.playSound(Sounds.CABLE_UNPOWERED);
                    puzzle = null;
                }

                final int currentKey = lockToken;
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        sequenceIndex = 0;
                        setRandomPuzzle();

                        try {
                            Thread.sleep(game.getSettings().getLockDelay() * 1000L);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        if (puzzle != null && currentKey == lockToken) {
                            game.setPuzzle(puzzle);
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    lockScreen();
                                }
                            });
                        }
                    }
                }).start();
            } else if (intent.getAction().equals(Intent.ACTION_SCREEN_ON)) {
                Log.i(TAG, "SCREEN_ON");

                PuzzleFactoryManager.Profile profile = puzzleFactoryManager.getLockProfile();
                if (profile.getType() == PuzzleFactoryManager.ProfileType.SEQUENCE && isLocked() && puzzle != null) {
                    setTimerMode();
                }

                lockToken++;
            }
        }
    }

    public void setTimerMode() {
        final PuzzleFactoryManager.Profile profile = puzzleFactoryManager.getLockProfile();
        game.setTimerMode(profile.getTimeLength(), new Runnable() {
            @Override
            public void run() {
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Runnable retry = new Runnable() {
                            @Override
                            public void run() {
                                if (game.isTLE) {
                                    sequenceIndex = 0;
                                    setRandomPuzzle();

                                    if (puzzle != null) {
                                        game.setPuzzle(puzzle);
                                        puzzle.addAnimation(new PuzzleFadeInAnimation(puzzle, 2000));
                                        setTimerMode();
                                    } else {
                                        unlockScreen();
                                    }
                                }
                            }
                        };

                        game.setOnClicked(retry);
                        if (game.getPuzzle() != null) {
                            game.getPuzzle().addAnimation(new PuzzleFadeOutAnimation(game.getPuzzle(), 1000));
                        }
                        game.playSound(Sounds.ABORT_TRACING);
                        game.update();
                    }
                });
            }
        });

        game.playSound(Sounds.CHALLENGE_START);
        if (profile.getMusicFile().exists()) {
            game.playExternalSound(profile.getMusicFile().getPath());
        }
        if (puzzle != null) {
            puzzle.addAnimation(new PuzzleFadeInAnimation(puzzle, 2000));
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

    public void setRandomPuzzle() {
        PuzzleFactoryManager.Profile profile = puzzleFactoryManager.getLockProfile();
        if (profile.getType() == PuzzleFactoryManager.ProfileType.DEFAULT) {
            if (!game.getSettings().getHoldingPuzzles() || puzzle == null) {
                Random random = new Random();
                PuzzleFactory factory = profile.getRandomPuzzleFactory(random);
                if (factory != null) {
                    puzzle = factory.generate(game, random);
                }
            }
        } else if (profile.getType() == PuzzleFactoryManager.ProfileType.SEQUENCE) {
            if (sequenceIndex < profile.getSequence().size()) {
                puzzle = profile.getSequence().get(sequenceIndex).generate(game, new Random());
                sequenceIndex++;
            } else {
                puzzle = null;
            }
        }
    }

    public void lockScreen() {
        if (isLocked()) {
            game.update();
            return;
        }

        // On modern Android (M+), verify overlay permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Log.w(TAG, "SYSTEM_ALERT_WINDOW not granted, falling back to LockscreenActivity");
            launchLockscreenActivity();
            return;
        }

        try {
            WindowManager mWindowManager = (WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
            Point point = new Point();
            mWindowManager.getDefaultDisplay().getSize(point);

            int windowType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;

            int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED |
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;

            WindowManager.LayoutParams mLayoutParams = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    point.y + 500,
                    windowType,
                    flags,
                    PixelFormat.TRANSLUCENT);

            if (game.getSurfaceView().getParent() == null) {
                mWindowManager.addView(game.getSurfaceView(), mLayoutParams);
            }

            game.update();
        } catch (Exception e) {
            Log.e(TAG, "Failed to attach overlay window, falling back to LockscreenActivity: " + e.getMessage());
            launchLockscreenActivity();
        }
    }

    private void launchLockscreenActivity() {
        Intent intent = new Intent(this, LockscreenActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    public void unlockScreen() {
        if (isLocked()) {
            try {
                WindowManager mWindowManager = (WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
                if (mWindowManager != null && game.getSurfaceView().getParent() != null) {
                    mWindowManager.removeView(game.getSurfaceView());
                }
            } catch (Exception e) {
                Log.e(TAG, "Error removing overlay: " + e.getMessage());
            }
        }

        // Notify LockscreenActivity to finish if running
        Intent unlockIntent = new Intent(ACTION_UNLOCK);
        unlockIntent.setPackage(getPackageName());
        sendBroadcast(unlockIntent);
    }

    public boolean isLocked() {
        return game != null && game.getSurfaceView() != null && game.getSurfaceView().getParent() != null;
    }

    PhoneStateListener phoneListener = new PhoneStateListener() {
        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            phoneState = state;
            if (state == TelephonyManager.CALL_STATE_IDLE) {
                if (interrupted) {
                    lockScreen();
                    interrupted = false;
                }
            } else if (state == TelephonyManager.CALL_STATE_RINGING) {
                if (isLocked()) {
                    interrupted = true;
                    unlockScreen();
                }
            }
            super.onCallStateChanged(state, incomingNumber);
        }
    };
}
