package com.athargames.muabbir;

import android.os.Bundle;
import android.os.SystemClock;
import android.webkit.WebView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;

/**
 * Native glue around the web app:
 * - serves Google Fonts and the Quran text from bundled copies (faster, works offline),
 * - Android back button: closes an open dialog, else returns to the first tab,
 *   else a second press within 2s sends the app to the background (nothing is lost).
 */
public class MainActivity extends BridgeActivity {

    private static final long EXIT_WINDOW_MS = 2000;
    private long lastUnhandledBack = 0;

    private static final String BACK_JS =
        "(function(){try{" +
        "var m=document.getElementById('modalRoot');" +
        "if(m&&m.innerHTML.trim()){m.innerHTML='';return 'back'}" +
        "var t=document.querySelector('nav button.on');" +
        "if(t&&t.getAttribute('data-tab')!=='new'){var n=document.querySelector('nav button[data-tab=\"new\"]');if(n){n.click();return 'back'}}" +
        "return 'none'}catch(e){return 'none'}})()";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        bridge.setWebViewClient(new OfflineAssetsWebViewClient(bridge, getAssets()));

        getOnBackPressedDispatcher().addCallback(
            this,
            new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    onHardwareBack();
                }
            }
        );
    }

    private void onHardwareBack() {
        WebView webView = bridge != null ? bridge.getWebView() : null;
        if (webView == null) {
            moveTaskToBack(true);
            return;
        }
        webView.evaluateJavascript(BACK_JS, result -> {
            if (result != null && result.contains("back")) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            if (now - lastUnhandledBack < EXIT_WINDOW_MS) {
                lastUnhandledBack = 0;
                moveTaskToBack(true);
            } else {
                lastUnhandledBack = now;
                Toast.makeText(MainActivity.this, "اضغط رجوع مرة أخرى للخروج", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
