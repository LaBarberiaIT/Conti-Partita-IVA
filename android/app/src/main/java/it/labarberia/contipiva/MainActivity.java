package it.labarberia.contipiva;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Conti Partita IVA: l'app web gira dentro una WebView e i suoi file sono nell'APK.
 * I dati restano nel telefono (IndexedDB della WebView) e sopravvivono agli aggiornamenti.
 */
public class MainActivity extends Activity {

    private static final String HOST = "appassets.androidplatform.net";
    private static final String START = "https://" + HOST + "/assets/www/index.html";
    private static final int SCEGLI_FILE = 7;

    private WebView web;
    private ValueCallback<Uri[]> attesaFile;

    @Override
    protected void onCreate(Bundle stato) {
        super.onCreate(stato);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return loader.shouldInterceptRequest(r.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost())) return false;
                apri(u);
                return true;
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (attesaFile != null) attesaFile.onReceiveValue(null);
                attesaFile = cb;
                try {
                    startActivityForResult(p.createIntent(), SCEGLI_FILE);
                } catch (Exception e) {
                    attesaFile = null;
                    return false;
                }
                return true;
            }
        });

        web.addJavascriptInterface(new Ponte(), "AndroidBridge");

        if (stato != null) web.restoreState(stato);
        else web.loadUrl(START);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == SCEGLI_FILE && attesaFile != null) {
            attesaFile.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            attesaFile = null;
            return;
        }
        super.onActivityResult(req, res, data);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("window.appBack?window.appBack():false", valore -> {
            if ("true".equals(valore)) return;
            if (web.canGoBack()) web.goBack();
            else MainActivity.super.onBackPressed();
        });
    }

    private void apri(Uri u) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (Exception ignored) {
        }
    }

    /** Funzioni che la pagina chiama come window.AndroidBridge.* */
    private class Ponte {

        @JavascriptInterface
        public String version() {
            try {
                PackageInfo p = getPackageManager().getPackageInfo(getPackageName(), 0);
                return p.versionName;
            } catch (Exception e) {
                return "0";
            }
        }

        /** Salva un file (PDF, Excel, backup, calendario) e apre il menu Condividi o il calendario. */
        @JavascriptInterface
        public boolean saveFile(String nome, String base64, String mime) {
            try {
                File dir = new File(getCacheDir(), "condivisi");
                if (!dir.exists() && !dir.mkdirs()) return false;
                String pulito = nome.replaceAll("[\\\\/:*?\"<>|]", "_");
                File f = new File(dir, pulito);
                try (FileOutputStream o = new FileOutputStream(f)) {
                    o.write(Base64.decode(base64, Base64.DEFAULT));
                }
                Uri u = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".files", f);
                Intent i;
                if (mime != null && mime.startsWith("text/calendar")) {
                    i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(u, mime);
                } else {
                    i = new Intent(Intent.ACTION_SEND);
                    i.setType(mime == null ? "application/octet-stream" : mime);
                    i.putExtra(Intent.EXTRA_STREAM, u);
                    i.putExtra(Intent.EXTRA_SUBJECT, pulito);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                final Intent scelta = Intent.createChooser(i, pulito);
                scelta.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                runOnUiThread(() -> {
                    try {
                        startActivity(scelta);
                    } catch (Exception ignored) {
                    }
                });
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** Apre un indirizzo https fuori dall'app, per esempio il download di un aggiornamento. */
        @JavascriptInterface
        public void openUrl(String url) {
            if (url == null || !url.startsWith("https://")) return;
            runOnUiThread(() -> apri(Uri.parse(url)));
        }
    }
}
