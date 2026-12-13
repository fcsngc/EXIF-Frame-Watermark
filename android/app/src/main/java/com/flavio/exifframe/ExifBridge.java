package com.flavio.exifframe;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * Ponte nativa entre o app web (WebView) e o Android.
 *
 * O WebView do Android ignora downloads automáticos de blob: e o
 * navigator.share, por isso os botões Baixar/Compartilhar do app web
 * chamam esta ponte (window.AndroidBridge) com a foto em base64:
 *  - saveImage / saveImageBase64  -> salva na Galeria (MediaStore)
 *  - shareImage / shareImageBase64 -> abre a folha de compartilhar
 *    nativa (ACTION_SEND) com um URI FileProvider.
 *
 * Sem esta ponte o download/compartilhar falha silenciosamente no APK
 * instalado — foi exatamente o que aconteceu na v2.
 */
public final class ExifBridge {
    private final Activity activity;

    public ExifBridge(Activity activity) {
        this.activity = activity;
    }

    private static String safeName(String name) {
        if (name == null || name.trim().isEmpty()) return "foto-frame.jpg";
        String n = new File(name.trim()).getName();
        n = n.replaceAll("[\\\\/:*?\"<>|]", "_");
        String lower = n.toLowerCase(java.util.Locale.ROOT);
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg") && !lower.endsWith(".png")) {
            n += ".jpg";
        }
        return n;
    }

    private static String mimeFor(String name, String mimeType) {
        if ("image/png".equals(mimeType) || "image/jpeg".equals(mimeType)) return mimeType;
        return safeName(name).toLowerCase(java.util.Locale.ROOT).endsWith(".png")
                ? "image/png" : "image/jpeg";
    }

    private void toast(final String msg) {
        activity.runOnUiThread(new Runnable() {
            @Override public void run() {
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Salva a foto na Galeria (Pictures/EXIF Frame), sem pedir permissão extra. */
    private Uri saveToGallery(byte[] bytes, String name, String mime) {
        ContentResolver resolver = activity.getContentResolver();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, mime);
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/EXIF Frame");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri collection = MediaStore.Images.Media.getContentUri(
                    MediaStore.VOLUME_EXTERNAL_PRIMARY);
            Uri uri = resolver.insert(collection, values);
            if (uri == null) return null;
            try {
                OutputStream os = resolver.openOutputStream(uri);
                if (os == null) return null;
                try { os.write(bytes); } finally { os.close(); }
                values.clear();
                values.put(MediaStore.Images.Media.IS_PENDING, 0);
                resolver.update(uri, values, null, null);
                return uri;
            } catch (Exception e) {
                try { resolver.delete(uri, null, null); } catch (Exception ignored) {}
                return null;
            }
        } else {
            // Android 8/9 (minSdk 26): pasta pública + scan da mídia.
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES), "EXIF Frame");
            if (!dir.mkdirs() && !dir.isDirectory()) return null;
            File file = uniqueFile(dir, name);
            try {
                FileOutputStream fos = new FileOutputStream(file);
                try { fos.write(bytes); } finally { fos.close(); }
            } catch (Exception e) {
                return null;
            }
            MediaScannerConnection.scanFile(activity,
                    new String[]{file.getAbsolutePath()}, new String[]{mime}, null);
            return Uri.fromFile(file);
        }
    }

    private static File uniqueFile(File dir, String name) {
        File file = new File(dir, name);
        if (!file.exists()) return file;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 2; i < 100; i++) {
            File f = new File(dir, base + "-" + i + ext);
            if (!f.exists()) return f;
        }
        return file;
    }

    /** Escreve a foto no cache do app e devolve um URI FileProvider compartilhável. */
    private Uri writeShareFile(byte[] bytes, String name) throws Exception {
        File dir = new File(activity.getCacheDir(), "shared");
        if (!dir.mkdirs() && !dir.isDirectory()) throw new Exception("no cache dir");
        File file = new File(dir, name);
        FileOutputStream fos = new FileOutputStream(file);
        try { fos.write(bytes); } finally { fos.close(); }
        return FileProvider.getUriForFile(activity,
                activity.getPackageName() + ".fileprovider", file);
    }

    @JavascriptInterface
    public void saveImage(String base64, String fileName, String mimeType) {
        saveImageBase64(base64, fileName, mimeType);
    }

    @JavascriptInterface
    public void saveImageBase64(String base64, String fileName, String mimeType) {
        try {
            if (base64 == null || base64.isEmpty()) { toast("Não consegui salvar a foto"); return; }
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            String name = safeName(fileName);
            Uri uri = saveToGallery(bytes, name, mimeFor(name, mimeType));
            toast(uri != null ? "Foto salva na Galeria ✓" : "Não consegui salvar a foto");
        } catch (Exception e) {
            toast("Não consegui salvar a foto");
        }
    }

    @JavascriptInterface
    public void shareImage(String base64, String fileName, String mimeType) {
        shareImageBase64(base64, fileName, mimeType);
    }

    @JavascriptInterface
    public void shareImageBase64(String base64, String fileName, String mimeType) {
        try {
            if (base64 == null || base64.isEmpty()) { toast("Não consegui compartilhar"); return; }
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            String name = safeName(fileName);
            String mime = mimeFor(name, mimeType);
            final Uri uri = writeShareFile(bytes, name);
            activity.runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType(mime);
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.putExtra(Intent.EXTRA_TEXT,
                                "Foto com moldura EXIF — LenzFrame");
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        activity.startActivity(Intent.createChooser(intent, "Compartilhar foto"));
                    } catch (Exception e) {
                        Toast.makeText(activity, "Não consegui abrir o compartilhar",
                                Toast.LENGTH_LONG).show();
                    }
                }
            });
        } catch (Exception e) {
            toast("Não consegui compartilhar");
        }
    }

    /**
     * Origem da instalação (v106, trava do Pro): devolve o pacote instalador
     * (ex.: "com.android.vending" = Google Play) ou "" quando desconhecido.
     * API 30+: getInstallSourceInfo; abaixo: getInstallerPackageName (deprecated).
     * Em builds debug, um arquivo installer_override.txt em getExternalFilesDir()
     * (ex.: via adb push) sobrescreve o valor — só para testar o ramo da Play
     * com instalação por ADB. Em release, o override não existe.
     */
    @JavascriptInterface
    public String getInstallerPackageName() {
        try {
            if ((activity.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                try {
                    File dir = activity.getExternalFilesDir(null);
                    if (dir != null) {
                        File f = new File(dir, "installer_override.txt");
                        if (f.exists()) {
                            String v = new String(java.nio.file.Files.readAllBytes(f.toPath()),
                                    java.nio.charset.StandardCharsets.UTF_8).trim();
                            if (!v.isEmpty()) return v;
                        }
                    }
                } catch (Exception ignored) {}
            }
            PackageManager pm = activity.getPackageManager();
            String pkg = activity.getPackageName();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    String inst = pm.getInstallSourceInfo(pkg).getInstallingPackageName();
                    return inst != null ? inst : "";
                } catch (Exception e) {
                    return "";
                }
            } else {
                String inst = pm.getInstallerPackageName(pkg);
                return inst != null ? inst : "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}
