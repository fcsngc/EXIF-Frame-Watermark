package com.flavio.exifframe;

/** Loads libexifframe.so defensively; the app must never crash if it fails. */
public final class NativeLib {
    private NativeLib() {}
    public static int safeVersion() {
        try {
            System.loadLibrary("exifframe");
            return nativeVersion();
        } catch (Throwable t) {
            return -1;
        }
    }
    private static native int nativeVersion();
}
