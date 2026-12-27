package com.fitlog.tracker;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.View;
public class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.setWebViewClient(new WebViewClient());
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
