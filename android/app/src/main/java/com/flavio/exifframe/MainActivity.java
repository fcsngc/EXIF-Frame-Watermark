package com.flavio.exifframe;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Native helper is optional: load it off the critical path and
        // never let a missing/corrupt .so crash startup.
        try { NativeLib.safeVersion(); } catch (Throwable ignored) {}
        // Ponte nativa de download/compartilhar (v3): o WebView do Android
        // ignora downloads de blob: e o navigator.share, então o app web
        // chama window.AndroidBridge.saveImage/shareImage com a foto em
        // base64. Sem isto, Baixar e Compartilhar falham no APK instalado.
        try {
            getBridge().getWebView().addJavascriptInterface(
                    new ExifBridge(this), "AndroidBridge");
        } catch (Throwable ignored) {}
    }
}
