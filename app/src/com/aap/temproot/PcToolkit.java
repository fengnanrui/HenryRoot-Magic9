package com.aap.temproot;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Builds the PC-side direct USB root package from the app's embedded payload. */
final class PcToolkit {
    static final String TOP_DIR = "pc-usb-root";
    static final String ZIP_NAME = "pc-usb-root.zip";
    static final String REMOTE_ZIP =
            "/sdcard/Android/data/com.aap.temproot.magic9/files/" + ZIP_NAME;
    private static final String REL =
            "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k";
    private static final String SYMS = "ko-syms-" + REL + ".txt";
    private static final String[] TOP_FILES = {
            "README.txt", "usb_root.sh", "usb_root.ps1", "usb_root.bat"
    };
    private static final String[] PAYLOAD_FILES = {
            "exp", "ksud", "kernelsu.ko", "profile.json",
            "extract_manager.sh", SYMS
    };

    static File buildZip(Context ctx) throws IOException {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) throw new IOException("外部文件目录不可用");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("无法创建外部文件目录");
        File tmp = new File(dir, ZIP_NAME + ".tmp");
        File out = new File(dir, ZIP_NAME);
        ZipOutputStream zos = null;
        try {
            zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));
            AssetManager am = ctx.getAssets();
            for (String name : TOP_FILES) {
                addAsset(zos, am, "pc-usb-root/" + name, TOP_DIR + "/" + name);
            }
            for (String name : PAYLOAD_FILES) {
                addAsset(zos, am, name, TOP_DIR + "/payload/" + name);
            }
            zos.finish();
        } finally {
            if (zos != null) {
                try { zos.close(); } catch (Throwable ignored) {}
            }
        }
        if (out.exists() && !out.delete()) throw new IOException("无法替换旧的电脑端提权包");
        if (!tmp.renameTo(out)) throw new IOException("无法生成电脑端提权包");
        return out;
    }

    private static void addAsset(ZipOutputStream zos, AssetManager am,
                                 String assetName, String entryName) throws IOException {
        InputStream in = null;
        try {
            in = am.open(assetName);
            zos.putNextEntry(new ZipEntry(entryName));
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
            zos.closeEntry();
        } finally {
            if (in != null) {
                try { in.close(); } catch (Throwable ignored) {}
            }
        }
    }

    static String windowsCommand(String managerToken) {
        return "adb pull " + REMOTE_ZIP + " .; "
                + "Expand-Archive -Path \".\\pc-usb-root.zip\" -DestinationPath \".\" -Force; "
                + "& \".\\" + TOP_DIR + "\\usb_root.bat\" -Manager " + managerToken;
    }

    static String unixCommand(String managerToken) {
        return "adb pull " + REMOTE_ZIP + " /tmp/ && cd /tmp && rm -rf " + TOP_DIR
                + " && unzip -o " + ZIP_NAME
                + " && chmod +x " + TOP_DIR + "/usb_root.sh"
                + " && ./" + TOP_DIR + "/usb_root.sh --manager " + managerToken;
    }

    private PcToolkit() {}
}
