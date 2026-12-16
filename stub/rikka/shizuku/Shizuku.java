package rikka.shizuku;

import android.os.IBinder;

/** Compile-time stub; the real classes are supplied by libs/shizuku-api.dex at runtime. */
public final class Shizuku {
    private Shizuku() {}
    public static boolean pingBinder() { return false; }
    public static int getVersion() { return 0; }
    public static int checkSelfPermission() { return -1; }
    public static void requestPermission(int requestCode) {}
    public static IBinder getBinder() { return null; }
}
