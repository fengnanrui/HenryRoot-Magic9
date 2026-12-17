package com.aap.temproot;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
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

    /** Extract the g890797 / AAP-125 (Magic9, HOneClick 2.1-beta) payload. */
    public static String extract125(Context ctx) throws IOException {
        File d = binDir(ctx, "bin125");
        for (String n : FILES_125) {
            copy(ctx, "cve125/" + n, new File(d, n));
        }
        copy(ctx, "ksud", new File(d, "ksud"));
        return d.getAbsolutePath();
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
