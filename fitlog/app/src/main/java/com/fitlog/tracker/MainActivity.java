package com.fitlog.tracker;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.JavascriptInterface;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
    private static final int REQUEST_CREATE_BACKUP = 4107;
    private WebView web;
    private String pendingBackup;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.addJavascriptInterface(new BackupBridge(), "FitLogBridge");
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
    private class BackupBridge {
        @JavascriptInterface public void saveBackup(String content, String filename) {
            runOnUiThread(() -> {
                pendingBackup = content;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, filename);
                try { startActivityForResult(intent, REQUEST_CREATE_BACKUP); }
                catch (Exception e) {
                    pendingBackup = null;
                    web.evaluateJavascript("window.onFitLogBackupSaved && window.onFitLogBackupSaved(false)", null);
                }
            });
        }
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_CREATE_BACKUP) return;
        boolean success = false;
        if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingBackup != null) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                if (out != null) { out.write(pendingBackup.getBytes(StandardCharsets.UTF_8)); success = true; }
            } catch (Exception ignored) {}
        }
        pendingBackup = null;
        final boolean saved = success;
        web.evaluateJavascript("window.onFitLogBackupSaved && window.onFitLogBackupSaved(" + saved + ")", null);
        Toast.makeText(this, saved ? "FitLog backup saved" : "Backup not saved", Toast.LENGTH_SHORT).show();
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
