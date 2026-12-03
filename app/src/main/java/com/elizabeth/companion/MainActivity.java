package com.elizabeth.companion;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.Toast;

// Layar: menempelkan WebView milik service. Ditutup/di-swipe = cuma copot tempelan,
// bot-nya tetap jalan headless di service (kecuali tombol "Matikan").
public class MainActivity extends Activity {
    // GANTI URL ini kalau generator di-rename, lalu rakit ulang APK.
    public static final String GENERATOR_URL = "https://perchance.org/dpvok0klg6";
    private static final int FILE_REQ = 1001;

    private WebView web;
    private ValueCallback<Uri[]> fileCb;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ElizabethApp app = (ElizabethApp) getApplication();
        web = app.getSharedWebView();
        try {
            ViewGroup p = (ViewGroup) web.getParent();
            if (p != null) p.removeView(web);
        } catch (Exception ignored) { }
        setContentView(web);

        // File chooser (galeri) butuh Activity — dipasang ulang tiap tempel.
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCb != null) fileCb.onReceiveValue(null);
                fileCb = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("image/*");
                try {
                    startActivityForResult(Intent.createChooser(i, "Pilih foto"), FILE_REQ);
                } catch (Exception e) {
                    fileCb = null;
                    return false;
                }
                return true;
            }
        });

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2002);
        }

        SharedPreferences sp = getPreferences(Context.MODE_PRIVATE);
        if (!sp.getBoolean("batAsked", false)) {
            sp.edit().putBoolean("batAsked", true).apply();
            try {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                    Toast.makeText(this, "Bebaskan Elizabeth dari hemat baterai biar standby", Toast.LENGTH_LONG).show();
                    try {
                        startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:" + getPackageName())));
                    } catch (Exception ignored) { }
                }
            } catch (Exception ignored) { }
        }

        try {
            Intent svc = new Intent(this, KeepAliveService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc);
            else startService(svc);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal nyalakan penjaga background", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == FILE_REQ && fileCb != null) {
            Uri[] uris = (res == RESULT_OK && data != null && data.getData() != null)
                    ? new Uri[]{data.getData()} : null;
            fileCb.onReceiveValue(uris);
            fileCb = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else moveTaskToBack(true); // tombol back = sembunyikan, BUKAN bunuh
    }

    @Override
    protected void onDestroy() {
        // Copot tempelan saja — JANGAN destroy, WebView tetap hidup di service.
        try {
            if (web != null) {
                ViewGroup p = (ViewGroup) web.getParent();
                if (p != null) p.removeView(web);
            }
        } catch (Exception ignored) { }
        fileCb = null;
        super.onDestroy();
    }
}
