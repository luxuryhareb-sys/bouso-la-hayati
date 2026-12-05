package com.bousola.hayati;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(android.graphics.Color.WHITE);
        getWindow().setNavigationBarColor(android.graphics.Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }

        webView.addJavascriptInterface(new AndroidBridge(this), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        webView.evaluateJavascript(
            "(function(){ if (typeof currentRoute !== 'undefined' && currentRoute !== 'dashboard') { navigate('dashboard'); return 'handled'; } " +
            "var o=document.getElementById('onboarding-screen'); if(o && !o.classList.contains('hidden')) return 'handled'; return 'exit'; })();",
            value -> {
                if ("\\"exit\\"".equals(value)) {
                    MainActivity.super.onBackPressed();
                }
            }
        );
    }

    public static class AndroidBridge {
        private final Activity activity;
        AndroidBridge(Activity activity) { this.activity = activity; }

        @JavascriptInterface
        public void saveBackup(String json, String filename) {
            activity.runOnUiThread(() -> {
                try {
                    OutputStream out;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ContentValues values = new ContentValues();
                        values.put(MediaStore.Downloads.DISPLAY_NAME, safeName(filename));
                        values.put(MediaStore.Downloads.MIME_TYPE, "application/json");
                        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                        Uri uri = activity.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                        if (uri == null) throw new Exception("تعذر إنشاء ملف النسخة الاحتياطية");
                        out = activity.getContentResolver().openOutputStream(uri);
                    } else {
                        File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        if (dir == null) throw new Exception("مساحة التخزين غير متاحة");
                        out = new FileOutputStream(new File(dir, safeName(filename)));
                    }
                    if (out == null) throw new Exception("تعذر فتح ملف الحفظ");
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                    out.close();
                    Toast.makeText(activity, "تم حفظ النسخة الاحتياطية في مجلد التنزيلات", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(activity, "فشل حفظ النسخة الاحتياطية: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        private String safeName(String name) {
            if (name == null || name.trim().isEmpty()) return "bousola_backup.json";
            return name.replaceAll("[^A-Za-z0-9._-]", "_");
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("AndroidBridge");
            webView.destroy();
        }
        super.onDestroy();
    }
}
