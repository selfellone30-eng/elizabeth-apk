package com.elizabeth.companion;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

// Penjaga background: notif permanen + kunci bangun parsial + START_STICKY.
// - Di-swipe dari recent apps: TETAP JALAN (foreground).
// - HP restart: dinyalakan lagi oleh BootReceiver.
// - Force stop manual / tombol "Matikan": berhenti total.
public class KeepAliveService extends Service {
    public static final String CH = "elizabeth-standby";
    public static final int NID = 711001;
    public static final String ACT_STOP = "com.elizabeth.companion.STOP";

    private PowerManager.WakeLock wl;

    @Override
    public void onCreate() {
        super.onCreate();
        // Pastikan WebView bot ada meski aplikasi dibuka headless (habis restart):
        // dibuat di thread utama karena WebView wajib begitu.
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    try {
                        ((ElizabethApp) getApplication()).getSharedWebView();
                    } catch (Exception ignored) { }
                }
            });
        } catch (Exception ignored) { }
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm != null && nm.getNotificationChannel(CH) == null) {
            NotificationChannel c = new NotificationChannel(CH, "Elizabeth standby",
                    NotificationManager.IMPORTANCE_LOW);
            c.setDescription("Menjaga bot Elizabeth tetap jalan di background");
            nm.createNotificationChannel(c);
        }
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Elizabeth:keepalive");
                wl.acquire();
            }
        } catch (Exception ignored) { }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACT_STOP.equals(intent.getAction())) {
            try { ((ElizabethApp) getApplication()).destroyShared(); } catch (Exception ignored) { }
            stopSelf();
            return START_NOT_STICKY;
        }

        Intent open = new Intent(this, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int mut = (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | mut);
        Intent stop = new Intent(this, KeepAliveService.class).setAction(ACT_STOP);
        PendingIntent psi = PendingIntent.getService(this, 1, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | mut);

        Notification.Builder nb = (Build.VERSION.SDK_INT >= 26)
                ? new Notification.Builder(this, CH)
                : new Notification.Builder(this);
        nb.setContentTitle("Elizabeth standby")
                .setContentText("Bot Telegram + chat tetap jalan")
                .setSmallIcon(R.drawable.ic_stat_heart)
                .setContentIntent(pi)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Matikan", psi)
                .setOngoing(true);
        startForeground(NID, nb.build());
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        try {
            if (wl != null && wl.isHeld()) wl.release();
        } catch (Exception ignored) { }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }
}
