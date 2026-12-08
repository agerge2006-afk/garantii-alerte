package ro.garantii.alerte;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "GarantiiWebView";
    private static final String APP_URL = "https://garantii-site.agerge2006.workers.dev";
    private static final String ALLOWED_HOST = "garantii-site.agerge2006.workers.dev";

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.e(TAG, "Uncaught exception pe " + thread.getName(), throwable);
            runOnUiThread(() -> {
                try {
                    showCrashScreen(throwable);
                } catch (Throwable ignored) {
                }
            });
        });

        try {
            super.onCreate(savedInstanceState);

            webView = new WebView(this);
            setContentView(webView);

            configureWebView();
            setupBackNavigation();

            webView.loadUrl(APP_URL);
        } catch (Throwable t) {
            Log.e(TAG, "Eroare la pornirea MainActivity", t);
            showCrashScreen(t);
        }
    }

    private void showCrashScreen(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#0B1120"));

        TextView textView = new TextView(this);
        textView.setTextColor(Color.parseColor("#FCA5A5"));
        textView.setPadding(36, 48, 36, 48);
        textView.setTextSize(13f);
        textView.setText("Eroare la pornire:\n\n" + sw.toString());

        scrollView.addView(textView);
        setContentView(scrollView);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (request == null || request.getUrl() == null) {
                    return false;
                }
                return handleUri(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null || url.trim().isEmpty()) {
                    return false;
                }
                return handleUri(Uri.parse(url.trim()));
            }
        });
    }

    private boolean handleUri(Uri uri) {
        String host = uri.getHost();
        if (host != null && host.equalsIgnoreCase(ALLOWED_HOST)) {
            return false;
        }

        String scheme = uri.getScheme();
        if (scheme == null) {
            return true;
        }

        String lowerScheme = scheme.toLowerCase(Locale.ROOT);
        if ("http".equals(lowerScheme) || "https".equals(lowerScheme)) {
            openExternalIntent(new Intent(Intent.ACTION_VIEW, uri));
            return true;
        }

        if ("intent".equals(lowerScheme)) {
            try {
                Intent parsedIntent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME);
                openExternalIntent(parsedIntent);
            } catch (Exception ignored) {
                Toast.makeText(this, "Linkul extern nu a putut fi deschis.", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        openExternalIntent(new Intent(Intent.ACTION_VIEW, uri));
        return true;
    }

    private void openExternalIntent(Intent intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Nu există o aplicație compatibilă pentru acest link.", Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(this, "Eroare la deschiderea linkului.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
