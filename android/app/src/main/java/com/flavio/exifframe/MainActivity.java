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
    }
}
