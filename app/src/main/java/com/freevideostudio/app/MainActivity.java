package com.freevideostudio.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Thin native shell around the Free Video Studio website. The AI runs on your GPU server (Colab or your PC). */
public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> filePathCallback;
    private static final int PICK = 77;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("fvs", MODE_PRIVATE);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0e0f14"));
        web = new WebView(this);
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView gear = new TextView(this);
        gear.setText("⚙");
        gear.setTextSize(20);
        gear.setTextColor(Color.WHITE);
        gear.setBackgroundColor(Color.parseColor("#99000000"));
        gear.setGravity(Gravity.CENTER);
        gear.setOnClickListener(v -> askUrl());
        int s = (int) (44 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(s, s, Gravity.BOTTOM | Gravity.END);
        lp.setMargins(0, 0, 16, 16);
        root.addView(gear, lp);
        setContentView(root);

        WebSettings st = web.getSettings();
        st.setJavaScriptEnabled(true);
        st.setDomStorageEnabled(true);
        st.setMediaPlaybackRequiresUserGesture(false);
        st.setAllowFileAccess(false);
        CookieManager.getInstance().setAcceptCookie(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    String html = "<body style='background:#0e0f14;color:#eceef6;font-family:sans-serif;padding:24px'>"
                        + "<h2>Can't reach your server</h2><p>Make sure the Colab notebook (or your PC server) is running, "
                        + "then tap the ⚙ button to check the address.</p><p style='color:#9399b2'>" + prefs.getString("url", "") + "</p>"
                        + "<p><a style='color:#2fbf8f' href='" + prefs.getString("url", "") + "'>Try again</a></p></body>";
                    v.loadData(html, "text/html", "UTF-8");
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = cb;
                try {
                    startActivityForResult(p.createIntent(), PICK);
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            try {
                DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
                r.setMimeType(mime);
                r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, cd, mime));
                ((DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(r);
                Toast.makeText(this, "Saving to Downloads…", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });

        String url = prefs.getString("url", "");
        if (url.isEmpty()) askUrl(); else web.loadUrl(url);
    }

    private void askUrl() {
        final EditText et = new EditText(this);
        et.setHint("https://xxxx.trycloudflare.com");
        et.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        et.setText(prefs.getString("url", ""));
        new AlertDialog.Builder(this)
            .setTitle("Server address")
            .setMessage("Paste the website link printed by your Colab notebook, or your PC address (like http://192.168.1.20:7860).")
            .setView(et)
            .setPositiveButton("Open", (d, w) -> {
                String u = et.getText().toString().trim();
                if (!u.isEmpty() && !u.startsWith("http")) u = "https://" + u;
                prefs.edit().putString("url", u).apply();
                if (!u.isEmpty()) web.loadUrl(u);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == PICK && filePathCallback != null) {
            filePathCallback.onReceiveValue(res == RESULT_OK && data != null ? new Uri[]{data.getData()} : null);
            filePathCallback = null;
        } else super.onActivityResult(req, res, data);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
