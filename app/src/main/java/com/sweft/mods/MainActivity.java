package com.sweft.mods;

import android.app.Activity;
import android.app.DownloadManager;
import android.os.Environment;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("app".equals(u.getScheme())) {
                    openBunny();
                } else if ("https".equals(u.getScheme())) {
                    String name = u.getLastPathSegment();
                    if (name != null && name.endsWith(".zip")) {
                        download(u, name);
                    } else {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, u));
                        } catch (Exception e) {
                            toast("تعذر فتح الرابط");
                        }
                    }
                }
                return true;
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html?src=" + Uri.encode(BuildConfig.CATALOG_URL));
    }

    private void download(Uri u, String name) {
        try {
            DownloadManager.Request r = new DownloadManager.Request(u);
            r.setTitle(name);
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            toast("بدأ التنزيل، بتلقى الملف في مجلد التنزيلات");
        } catch (Exception e) {
            toast("تعذر التنزيل");
        }
    }

    private void openBunny() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.bunnyloader.potatolabs");
        if (i != null) startActivity(i);
        else toast("ما لقيت Bunny Loader، افتحه بنفسك");
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
