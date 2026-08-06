package com.ironlog.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import androidx.core.app.NotificationCompat;

public class SessionTimerService extends Service {
    public static final String CHANNEL_ID = "session_timer_channel";
    public static final int NOTIF_ID = 4201;

    public static final String ACTION_START = "com.ironlog.app.action.START";
    public static final String ACTION_PAUSE = "com.ironlog.app.action.PAUSE";
    public static final String ACTION_RESUME = "com.ironlog.app.action.RESUME";
    public static final String ACTION_STOP = "com.ironlog.app.action.STOP";

    public static final String EXTRA_ELAPSED_MS = "elapsedMs";
    public static final String EXTRA_RESUMED_AT = "resumedAt";
    public static final String EXTRA_LABEL = "label";

    private long baseElapsedMs = 0L;
    private long resumedAtEpoch = 0L;
    private boolean running = false;
    private String label = "Session";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateNotification();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_START.equals(action) || ACTION_RESUME.equals(action)) {
                baseElapsedMs = intent.getLongExtra(EXTRA_ELAPSED_MS, baseElapsedMs);
                resumedAtEpoch = intent.getLongExtra(EXTRA_RESUMED_AT, System.currentTimeMillis());
                running = true;
                if (intent.hasExtra(EXTRA_LABEL)) {
                    label = intent.getStringExtra(EXTRA_LABEL);
                }
                startForeground(NOTIF_ID, buildNotification());
                handler.removeCallbacks(ticker);
                handler.post(ticker);
            } else if (ACTION_PAUSE.equals(action)) {
                baseElapsedMs = intent.getLongExtra(EXTRA_ELAPSED_MS, baseElapsedMs);
                running = false;
                handler.removeCallbacks(ticker);
                updateNotification();
            } else if (ACTION_STOP.equals(action)) {
                handler.removeCallbacks(ticker);
                stopForeground(true);
                stopSelf();
            }
        }
        return START_NOT_STICKY;
    }

    private long currentElapsedMs() {
        if (running) {
            return baseElapsedMs + (System.currentTimeMillis() - resumedAtEpoch);
        }
        return baseElapsedMs;
    }

    private String formatElapsed(long ms) {
        long totalSec = ms / 1000;
        long h = totalSec / 3600;
        long m = (totalSec % 3600) / 60;
        long s = totalSec % 60;
        if (h > 0) {
            return String.format("%d:%02d:%02d", h, m, s);
        }
        return String.format("%d:%02d", m, s);
    }

    private Notification buildNotification() {
        String text = formatElapsed(currentElapsedMs()) + (running ? "" : " (paused)");
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(label)
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_menu_recent_history)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void updateNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(NOTIF_ID, buildNotification());
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Session Timer", NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Shows your running workout session time");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
