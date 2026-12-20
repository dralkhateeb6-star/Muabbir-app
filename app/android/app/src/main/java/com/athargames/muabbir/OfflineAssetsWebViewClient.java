package com.athargames.muabbir;

import android.content.res.AssetManager;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import com.getcapacitor.Bridge;
import com.getcapacitor.BridgeWebViewClient;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Answers the web app's Google Fonts and quran-json requests from bundled copies in
 * assets/public, so the app looks right and the Quran search works offline.
 * Every other request goes through Capacitor's normal handling.
 */
public class OfflineAssetsWebViewClient extends BridgeWebViewClient {

    private final AssetManager assets;

    public OfflineAssetsWebViewClient(Bridge bridge, AssetManager assets) {
        super(bridge);
        this.assets = assets;
    }

    @Override
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        Uri url = request.getUrl();
        String host = url.getHost();
        String path = url.getPath() == null ? "" : url.getPath();

        if ("fonts.googleapis.com".equals(host) && path.startsWith("/css")) {
            WebResourceResponse r = asset("public/fonts/fonts.css", "text/css");
            if (r != null) return r;
        } else if (("cdn.jsdelivr.net".equals(host) || "unpkg.com".equals(host))
                && path.contains("quran-json@3.1.2") && path.endsWith("/dist/quran.json")) {
            WebResourceResponse r = asset("public/vendor/quran.json", "application/json");
            if (r != null) return r;
        }
        return super.shouldInterceptRequest(view, request);
    }

    private WebResourceResponse asset(String name, String mime) {
        try {
            InputStream in = assets.open(name);
            Map<String, String> headers = new HashMap<>();
            headers.put("Access-Control-Allow-Origin", "*");
            headers.put("Cache-Control", "no-cache");
            return new WebResourceResponse(mime, "utf-8", 200, "OK", headers, in);
        } catch (IOException e) {
            return null; // fall back to the network
        }
    }
}
