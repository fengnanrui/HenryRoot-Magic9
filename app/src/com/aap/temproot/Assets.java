package com.aap.temproot;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Extract embedded exploit assets to an app-external directory the shell can read. */
public final class Assets {
    private static final String REL = "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k";
    private static final String[] FILES = {
        "exp", "kernelsu.ko", "ksud",
        "ko-syms-" + REL + ".txt",
        "profile.json", "extract_manager.sh"
    };
    private static final String[] FILES_53361 = {
        "cve53361", "ksu_chain.sh", "cve53361-post.sh",
        "hb-manager.ko", "ko_patch", "ksud-cleanroom",
        "syms_kernel.txt", "run_53361.sh",
        "LICENSE", "NOTICE", "THIRD-PARTY-NOTICES.md"
    };
    private static final String[] FILES_98260 = {
        "libmagicroot.so", "magicroot", "run.sh", "root_stage.sh", "clean.sh",
        "ko-syms-6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k.txt",
        "ko-syms-6.12.58-android16-6-g142ddad31e60-abogki576095858-4k.txt",
        "ko-syms-6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k.txt"
    };

    public static final String REL_125_AAP =
            "6.12.81-android16-6-g890797cbdad4-abogki586174351-4k";
    public static final String REL_125_MLM =
            "6.12.81-android16-6-g52d15df5db87-abogki576042287-4k";

    // Embedded 99491 125-family adapters from HOneClick 2.1-beta2.
    // Columns: kernel release (uname -r), asset directory, HOneClick tag.
    public static final String[][] EMBEDDED_125 = {
            {REL_125_AAP, "cve125/", "AAP-125"},
            {REL_125_MLM, "cve125-mlm/", "MLM-125"},
            {"6.6.139-android15-8-g160d27909d27-abogki586174352-4k",
                    "cve125-aak/", "AAK-125"},
            {"6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k",
                    "cve125-brm/", "BRM-125"},
            {"6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k",
                    "cve125-brs/", "BRS-125"},
            {"6.1.157-android14-11-geea2a15bc40e", "cve125-bvl/", "BVL-125"},
            {"6.1.157-android14-11-g2089e0a5e930", "cve125-cga/", "CGA-125"},
            {"6.1.157-android14-11-g17aaa32c57d4", "cve125-cgl/", "CGL-125"},
            {"6.1.157-android14-11-ge27fb19dd3b8", "cve125-dnp/", "DNP-125"},
            {"5.15.194-android13-8-00038-g853eb7b6b965-ab15936612",
                    "cve125-eli/", "ELI-125"},
            {"6.1.157-android14-11-g0587e0ec075e", "cve125-fcp/", "FCP-125"},
            {"5.15.194-android13-8-gd1cdcc28f0f7", "cve125-pgs/", "PGS-125"},
            {"6.1.157-android14-11-gce4c681b9fb2", "cve125-rod2/", "ROD2-125"},
            {"6.1.157-android14-11-gff6ee03ef986", "cve125-rol/", "ROL-125"},
            {"6.6.118-android15-8-gc901ea41aa32-ab15981388-4k",
                    "cve125-vkj/", "VKJ-125"},
            // WKL-125 (WKL-AN20/AN80) reuses HOneClick's 117 exploit/LKM assets.
            {"6.18.21-android17-5-gfee2325de189-abogki572422516-4k",
                    "cve117-wkl/", "WKL-125/117"}
    };
    private static final String[] FILES_125 = {
        "exp125", "ko_patch", "ko_syms-125.txt", "ksu-template-125.ko",
        "ksu_grant", "ksu_grant.sh", "root_stage.sh"
    };

    private static File binDir(Context ctx, String name) throws IOException {
        File d = new File(ctx.getExternalFilesDir(null), name);
        if (!d.exists() && !d.mkdirs()) throw new IOException("mkdir " + d);
        return d;
    }

    private static File binDir(Context ctx) throws IOException {
        return binDir(ctx, "bin");
    }

    private static void copy(Context ctx, String name, File f) throws IOException {
        AssetManager am = ctx.getAssets();
        InputStream in = am.open(name);
        OutputStream out = new FileOutputStream(f);
        byte[] b = new byte[65536];
        int k;
        while ((k = in.read(b)) > 0) out.write(b, 0, k);
        out.close();
        in.close();
    }

    public static String extractAll(Context ctx) throws IOException {
        File d = binDir(ctx);
        for (String n : FILES) {
            copy(ctx, n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /** Extract the embedded g890797 / AAP-125 (Magic9) payload. */
    public static String extract125(Context ctx) throws IOException {
        return extract125(ctx, REL_125_AAP);
    }

    /**
     * Extract the 99491 125-family payload for a kernel release.
     *
     * Priority:
     * 1) an external drop-in pack under
     *    /sdcard/Android/data/com.aap.temproot.magic9/files/kernels/<release>/
     *    so a future OTA kernel can be adapted without rebuilding the APK;
     * 2) one of the 16 embedded HOneClick 125-family adapters;
     * 3) the embedded AAP-125 assets as fallback.
     */
    public static String extract125(Context ctx, String release) throws IOException {
        File d = binDir(ctx, "bin125");
        File pack = externalPackDir(ctx, release);
        boolean external = has125Pack(pack);
        String prefix = embedded125Prefix(release);
        if (prefix == null) prefix = "cve125/";
        for (String n : FILES_125) {
            File dst = new File(d, n);
            if (external) {
                copyFile(new File(pack, n), dst);
            } else {
                copy(ctx, prefix + n, dst);
            }
        }
        File packKsud = new File(pack, "ksud");
        if (external && packKsud.isFile() && packKsud.length() > 0) {
            copyFile(packKsud, new File(d, "ksud"));
        } else {
            copy(ctx, "ksud", new File(d, "ksud"));
        }
        return d.getAbsolutePath();
    }

    /** Embedded 99491 125-family adapter tag for a kernel release, or null. */
    public static String embedded125Tag(String release) {
        for (String[] a : EMBEDDED_125) {
            if (a[0].equals(release)) return a[2];
        }
        return null;
    }

    /** Embedded 99491 125-family asset directory prefix for a kernel release. */
    public static String embedded125Prefix(String release) {
        for (String[] a : EMBEDDED_125) {
            if (a[0].equals(release)) return a[1];
        }
        return null;
    }

    public static boolean isEmbedded125(String release) {
        return embedded125Prefix(release) != null;
    }

    /** Directory for an optional user-supplied kernel adaptation pack. */
    public static File externalPackDir(Context ctx, String release) {
        if (release == null || release.isEmpty()
                || release.contains("/") || release.contains("..")) {
            return null;
        }
        File base = ctx.getExternalFilesDir(null);
        if (base == null) return null;
        return new File(new File(base, "kernels"), release);
    }

    /** True when a directory contains every mandatory 125-family payload file. */
    public static boolean has125Pack(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        for (String n : FILES_125) {
            File f = new File(dir, n);
            if (!f.isFile() || f.length() <= 0) return false;
        }
        return true;
    }

    private static void copyFile(File inF, File outF) throws IOException {
        InputStream in = new FileInputStream(inF);
        OutputStream out = new FileOutputStream(outF);
        byte[] b = new byte[65536];
        int k;
        try {
            while ((k = in.read(b)) > 0) out.write(b, 0, k);
        } finally {
            try { out.close(); } finally { in.close(); }
        }
    }

    /**
     * Extract the experimental CVE-2026-53361 fallback chain.  This is kept
     * separate from the verified 99491 payload because it has its own engine,
     * KernelSU LKM and on-device orchestration scripts.
     */
    public static String extract53361(Context ctx) throws IOException {
        File d = binDir(ctx, "bin53361");
        for (String n : FILES_53361) {
            copy(ctx, "cve53361/" + n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /** Extract the CVE-2026-98260 (YLP-W00) experimental fallback chain. */
    public static String extract98260(Context ctx) throws IOException {
        File d = binDir(ctx, "bin98260");
        for (String n : FILES_98260) {
            copy(ctx, "cve98260/" + n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /** Extract just the cleanup shell script for the temp-file cleanup button. */
    public static String extractCleanScript(Context ctx) throws IOException {
        File d = binDir(ctx);
        File f = new File(d, "clean.sh");
        copy(ctx, "clean.sh", f);
        return f.getAbsolutePath();
    }
}
