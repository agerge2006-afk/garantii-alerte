package ro.garantii.alerte;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String SITE_SETTINGS_URL =
            "https://garantii-site.agerge2006.workers.dev/#setari";
    private static final String SITE_HOST =
            "garantii-site.agerge2006.workers.dev";

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && SITE_HOST.equalsIgnoreCase(uri.getHost())) {
                    openExternalUrl(uri.toString());
                    return true;
                }
                return false;
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url != null && url.contains(SITE_HOST)) {
                    openExternalUrl(url);
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                String js =
                        "(function() {" +
                        "  function bindSettingsButton() {" +
                        "    var candidates = document.querySelectorAll('a, button, [role=\"button\"]');" +
                        "    for (var i = 0; i < candidates.length; i++) {" +
                        "      var el = candidates[i];" +
                        "      var txt = (el.innerText || el.textContent || '').trim().toLowerCase();" +
                        "      var href = (el.getAttribute('href') || '').toLowerCase();" +
                        "      if (txt === 'setări' || txt === 'setari' || href.indexOf('#setari') !== -1 || href.indexOf('#settings') !== -1) {" +
                        "        if (el.dataset.siteSettingsBound === '1') continue;" +
                        "        el.dataset.siteSettingsBound = '1';" +
                        "        el.removeAttribute('href');" +
                        "        el.addEventListener('click', function(e) {" +
                        "          e.preventDefault();" +
                        "          e.stopPropagation();" +
                        "          if (e.stopImmediatePropagation) e.stopImmediatePropagation();" +
                        "          if (window.AndroidBridge && window.AndroidBridge.openSiteSettings) {" +
                        "            window.AndroidBridge.openSiteSettings();" +
                        "          } else {" +
                        "            window.open('" + SITE_SETTINGS_URL + "', '_blank');" +
                        "          }" +
                        "          return false;" +
                        "        }, true);" +
                        "      }" +
                        "    }" +
                        "  }" +
                        "  bindSettingsButton();" +
                        "  setTimeout(bindSettingsButton, 400);" +
                        "  setTimeout(bindSettingsButton, 1200);" +
                        "})();";
                view.evaluateJavascript(js, null);
            }
        });

        webView.loadUrl("file:///android_asset/index.html");

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private void openExternalUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void openSiteSettings() {
            runOnUiThread(() -> openExternalUrl(SITE_SETTINGS_URL));
        }

        @JavascriptInterface
        public void openExternalLink(String url) {
            if (url != null && (url.startsWith("https://") || url.startsWith("http://"))) {
                runOnUiThread(() -> openExternalUrl(url));
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
