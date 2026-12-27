package com.fitlog.tracker;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
public class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("https".equals(uri.getScheme()) && "github.com".equals(uri.getHost())
                    && uri.getPath() != null && uri.getPath().startsWith("/agrim16/daily-habit/releases")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); } catch (Exception ignored) {}
                }
                return true;
            }
        });
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setContentView(web);
        web.loadDataWithBaseURL("https://fitlog.local/", getHtml(), "text/html", "UTF-8", null);
    }
    private String getHtml() {
        try (java.io.InputStream in = getAssets().open("index.html");
             java.util.Scanner scanner = new java.util.Scanner(in, "UTF-8")) {
            return scanner.useDelimiter("\\A").next();
        } catch (Exception e) { return "<h1>Unable to load FitLog</h1>"; }
    }
    @Override public void onBackPressed() {
        web.evaluateJavascript("window.fitlogBack && window.fitlogBack()", result -> {
            if ("false".equals(result) || "null".equals(result)) super.onBackPressed();
        });
    }
}
