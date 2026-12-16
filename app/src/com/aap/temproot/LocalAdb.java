package com.aap.temproot;

import android.content.Context;
import android.os.Build;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
import io.github.muntashirakon.adb.AdbStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.concurrent.TimeUnit;

/**
 * Direct ADB-over-wireless transport. It connects to the phone's own adbd
 * (wireless debugging) and executes shell commands without Shizuku.
 */
public final class LocalAdb {
    private static AdbManager manager;

    private static final class AdbManager extends AbsAdbConnectionManager {
        private final PrivateKey key;
        private final Certificate cert;

        AdbManager(Context ctx) throws Exception {
            InputStream kin = ctx.getAssets().open("adb/adbkey.pk8");
            InputStream cin = ctx.getAssets().open("adb/adbcert.der");
            try {
                ByteArrayOutputStream ko = new ByteArrayOutputStream();
                byte[] b = new byte[8192];
                int n;
                while ((n = kin.read(b)) > 0) ko.write(b, 0, n);
                ByteArrayOutputStream co = new ByteArrayOutputStream();
                while ((n = cin.read(b)) > 0) co.write(b, 0, n);
                key = KeyFactory.getInstance("RSA")
                        .generatePrivate(new PKCS8EncodedKeySpec(ko.toByteArray()));
                cert = CertificateFactory.getInstance("X.509")
                        .generateCertificate(new java.io.ByteArrayInputStream(co.toByteArray()));
            } finally {
                kin.close();
                cin.close();
            }
            setApi(Build.VERSION.SDK_INT);
            setTimeout(25, TimeUnit.SECONDS);
            setThrowOnUnauthorised(true);
        }

        protected PrivateKey getPrivateKey() { return key; }
        protected Certificate getCertificate() { return cert; }
        protected String getDeviceName() { return "HenryRoot"; }
    }

    public static synchronized boolean init(Context ctx) {
        if (manager == null) {
            try {
                manager = new AdbManager(ctx.getApplicationContext());
            } catch (Throwable t) {
                return false;
            }
        }
        return true;
    }

    public static synchronized boolean isConnected() {
        return manager != null && manager.isConnected();
    }

    public static synchronized String status() {
        if (manager == null) return "ADB 未初始化\n";
        StringBuilder sb = new StringBuilder();
        sb.append("adb connected = ").append(manager.isConnected()).append("\n");
        sb.append("adb host      = ").append(manager.getHostAddress()).append("\n");
        return sb.toString();
    }

    public static synchronized boolean pair(String host, int port, String code) throws Exception {
        if (manager == null) return false;
        return manager.pair(host, port, code);
    }

    public static synchronized boolean connect(String host, int port) throws Exception {
        if (manager == null) return false;
        return manager.connect(host, port);
    }

    public static synchronized void disconnect() {
        if (manager == null) return;
        try { manager.disconnect(); } catch (Throwable ignored) {}
    }

    public static String exec(String cmd) {
        StringBuilder sb = new StringBuilder();
        AdbStream stream = null;
        try {
            if (manager == null || !manager.isConnected()) {
                return "__ERR__ADB 未连接\n";
            }
            stream = manager.openStream("shell:" + cmd);
            InputStream in = stream.openInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) != -1) out.write(b, 0, n);
            String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
            sb.append(text);
            if (!text.endsWith("\n")) sb.append("\n");
            sb.append("__EXIT__0\n");
        } catch (Throwable t) {
            sb.append("__ERR__").append(t).append("\n");
        } finally {
            if (stream != null) {
                try { stream.close(); } catch (Throwable ignored) {}
            }
        }
        return sb.toString();
    }

    private LocalAdb() {}
}
