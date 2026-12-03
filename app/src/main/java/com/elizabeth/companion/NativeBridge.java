package com.elizabeth.companion;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.webkit.JavascriptInterface;

// Dipanggil halaman web: window.ElizabethNative.notify(judul, isi).
// Tanpa bridge (browser biasa) pemanggilnya diam saja — lihat elizNotify().
public class NativeBridge {
    public static final String CH2 = "elizabeth-events";
    private final Context ctx;
    private int nextId = 720001;

    public NativeBridge(Context ctx) { this.ctx = ctx.getApplicationContext(); }

    @JavascriptInterface
    public void notify(String title, String text) {
        try {
            if (title == null || title.length() == 0) title = "Elizabeth";
            if (text == null) text = "";
            if (title.length() > 80) title = title.substring(0, 80);
            if (text.length() > 200) text = text.substring(0, 200);
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CH2) == null) {
                NotificationChannel c = new NotificationChannel(CH2, "Kabar dari Elizabeth",
                        NotificationManager.IMPORTANCE_HIGH);
                c.setDescription("Pesan masuk, kangen, dan selfie pagi Elizabeth");
                nm.createNotificationChannel(c);
            }
            Intent open = new Intent(ctx, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int mut = (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
            PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | mut);
            Notification.Builder nb = (Build.VERSION.SDK_INT >= 26)
                    ? new Notification.Builder(ctx, CH2)
                    : new Notification.Builder(ctx);
            nb.setContentTitle(title)
                    .setContentText(text)
                    .setSmallIcon(R.drawable.ic_stat_heart)
                    .setLargeIcon(android.graphics.BitmapFactory.decodeResource(ctx.getResources(), R.mipmap.ic_launcher))
                    .setContentIntent(pi)
                    .setAutoCancel(true);
            int id;
            synchronized (this) { id = nextId++; }
            nm.notify(id, nb.build());
        } catch (Exception ignored) { }
    }
}
