package com.aap.temproot;

import android.content.Context;

/** Selects the privileged shell backend: Shizuku or on-device wireless ADB. */
public final class Shell {
    public static final int MODE_SHIZUKU = 0;
    public static final int MODE_ADB = 1;
    public static final int MODE_USB = 2;

    private static int mode = MODE_SHIZUKU;

    public static void setMode(int m) {
        mode = (m == MODE_ADB || m == MODE_USB) ? m : MODE_SHIZUKU;
    }

    public static int getMode() {
        return mode;
    }

    public static boolean isAdb() {
        return mode == MODE_ADB;
    }

    public static boolean isUsb() {
        return mode == MODE_USB;
    }

    public static boolean ready() {
        if (isUsb()) return false;
        return isAdb() ? LocalAdb.isConnected() : Shz.ready();
    }

    public static String exec(String cmd) {
        if (isUsb()) return "__ERR__ USB 模式需要由电脑端 ADB 执行\n";
        return isAdb() ? LocalAdb.exec(cmd) : Shz.exec(cmd);
    }

    public static String status() {
        if (isUsb()) return "USB 模式：由电脑端 ADB 执行\n";
        return isAdb() ? LocalAdb.status() : Shz.status();
    }

    /** Called once at application start to prepare the direct ADB key material. */
    public static void init(Context ctx) {
        LocalAdb.init(ctx);
    }

    private Shell() {}
}
