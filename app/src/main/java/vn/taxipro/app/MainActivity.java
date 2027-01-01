package vn.taxipro.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static WebView webView;
    private static final String APP_URL = "https://" + "letronghuyen2001-create.github" + ".io/Taxi/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (!url.startsWith(APP_URL)) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                callback.invoke(origin, true, false);
            }
        });

        requestAppPermissions();
        checkNotificationListenerPermission();
        webView.loadUrl(APP_URL);
    }

    private void requestAppPermissions() {
        String[] perms = Build.VERSION.SDK_INT >= 33
                ? new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS}
                : new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
        for (String p : perms) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, perms, 100);
                break;
            }
        }
    }

    private void checkNotificationListenerPermission() {
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (TextUtils.isEmpty(flat) || !flat.contains(getPackageName())) {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        }
    }

    public static void sendBankNotificationToWeb(String pkg, String title, String text) {
        if (webView == null) return;
        String full = (pkg + " " + title + " " + text).replace('\'', ' ').replace('\n', ' ').replace('\r', ' ');
        long amt = 0;
        int plusIdx = full.indexOf('+');
        if (plusIdx != -1) {
            StringBuilder sb = new StringBuilder();
            for (int i = plusIdx + 1; i < full.length(); i++) {
                char ch = full.charAt(i);
                if (Character.isDigit(ch)) sb.append(ch);
                else if (ch == '.' || ch == ',' || ch == ' ') continue;
                else if (sb.length() > 0) break;
            }
            if (sb.length() > 0) {
                try { amt = Long.parseLong(sb.toString()); } catch (Exception ignored) {}
            }
        }
        final long finalAmt = amt;
        final String safeMsg = full.length() > 120 ? full.substring(0, 120) : full;
        webView.post(() -> webView.evaluateJavascript(
                "if(window.onBankPaid) window.onBankPaid(" + finalAmt + ", '" + safeMsg + "');", null));
    }
}
