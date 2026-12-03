package com.elizabeth.companion;

import android.app.Application;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

// Satu-satunya WebView, dimiliki SERVICE (bukan Activity).
// Activity buka-tutup seenaknya — WebView + JS bot-nya tetap hidup di service.
public class ElizabethApp extends Application {
    private WebView sharedWeb;
    private boolean ifaceAdded = false;

    public synchronized WebView getSharedWebView() {
        if (sharedWeb == null) {
            sharedWeb = new WebView(getApplicationContext());
            WebSettings s = sharedWeb.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setMediaPlaybackRequiresUserGesture(false);
            s.setAllowFileAccess(true);
            s.setCacheMode(WebSettings.LOAD_DEFAULT);
            sharedWeb.setWebViewClient(new WebViewClient());
            try {
                sharedWeb.addJavascriptInterface(new NativeBridge(this), "ElizabethNative");
                ifaceAdded = true;
            } catch (Exception ignored) { }
            sharedWeb.loadUrl(MainActivity.GENERATOR_URL);
        } else if (!ifaceAdded) {
            try {
                sharedWeb.addJavascriptInterface(new NativeBridge(this), "ElizabethNative");
                ifaceAdded = true;
            } catch (Exception ignored) { }
        }
        return sharedWeb;
    }

    public synchronized void destroyShared() {
        if (sharedWeb != null) {
            try { sharedWeb.destroy(); } catch (Exception ignored) { }
            sharedWeb = null;
            ifaceAdded = false;
        }
    }
}
