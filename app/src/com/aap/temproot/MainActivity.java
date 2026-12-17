package com.aap.temproot;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.DocumentsContract;
import android.system.Os;
import android.system.StructUtsname;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final int REQ = 1001;
    private static final int REQ_NOTIF = 1002;
    private static final int REQ_LOG_DIR = 1003;
    private static final String NSD_PAIR_TYPE = "_adb-tls-pairing._tcp.";
    private static final String NSD_CONNECT_TYPE = "_adb-tls-connect._tcp.";
    private static final String WORK = "/data/local/tmp/cve99491";
    private static final String REL =
            "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k";
    private static final String REL_125 =
            "6.12.81-android16-6-g890797cbdad4-abogki586174351-4k";
    private static final String REL_125_MLM =
            "6.12.81-android16-6-g52d15df5db87-abogki576042287-4k";
    // Kernel releases with a valid external 125 pack under files/kernels/<release>/
    private static final HashSet<String> EXTERNAL_125_PACKS = new HashSet<String>();
    private static final int MIN_UPTIME_SEC = 300;

    private static int C_BG = Color.parseColor("#090B0D");
    private static int C_CARD = Color.parseColor("#101316");
    private static int C_STROKE = Color.parseColor("#1E252B");
    private static int C_TEXT = Color.parseColor("#ECF0F2");
    private static int C_MUTED = Color.parseColor("#7E8993");
    private static int C_ACCENT = Color.parseColor("#A8D5BA");
    private static int C_ACCENT_DIM = Color.parseColor("#2A4035");
    private static int C_ACCENT_FG = Color.parseColor("#090B0D");
    private static int C_WARN = Color.parseColor("#D8B36C");
    private static int C_RED = Color.parseColor("#D88F8F");
    private static int C_BTN = Color.parseColor("#171C20");
    private static int C_ROW = Color.parseColor("#0D1013");
    private static int C_ROW_CURRENT = Color.parseColor("#15211A");
    private static int C_BG_TOP = Color.parseColor("#0C1013");
    private static int C_CARD_TOP = Color.parseColor("#12171A");
    private static int C_CARD_BOTTOM = Color.parseColor("#0E1215");
    private static int C_BTN_DISABLED = Color.parseColor("#111518");
    private static int C_BTN_PRESSED = Color.parseColor("#20272D");
    private static int C_ACCENT_DISABLED = Color.parseColor("#3B4F43");
    private static int C_ACCENT_PRESSED = Color.parseColor("#93C3A8");
    private static int C_HERO_BG_TOP = Color.parseColor("#173D29");
    private static int C_HERO_BG_BOTTOM = Color.parseColor("#0A1F15");
    private static int C_HERO_STROKE = Color.parseColor("#2A5B3E");
    private static int C_HERO_TEXT = Color.parseColor("#F2FAF5");
    private static int C_HERO_MUTED = Color.parseColor("#9CBCA9");
    private static int C_HERO_BADGE = Color.parseColor("#62E28F");
    private static int C_HERO_BADGE_FG = Color.parseColor("#052112");
    private static int C_HERO_STATE_BG = Color.parseColor("#4A1F2A");
    private static int C_HERO_STATE_TEXT = Color.parseColor("#F1B7C0");
    private static int C_HERO_CHECK = Color.parseColor("#62E28F");

    // release, device/source label, status, verified flag
    private static final String[][] KERNELS = {
            {"6.12.58-android16-6-g142ddad31e60-abogki576095858-4k",
                    "HONOR YLP-W00 / AAP-AN00", "已验证", "1"},
            {"6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.12.81-android16-6-g52d15df5db87-abogki576042287-4k",
                    "HOneClick MLM-125（上游适配）", "实验适配", "0"},
            {"6.12.38-android16-5-g4b3671e1f5b7-abogki460618149-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.12.23-android16-5-gcd85666d7884-abogki452537391-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.18.21-android17-5-gfee2325de189-abogki572422516-4k",
                    "HOneClick WKL-125/117（上游适配）", "实验适配", "0"},
            {"6.18.21-android17-5-g928d1bb4f1d7-abogki542339678-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.6.89-android15-8-g082e5a98dac1-abogki463734347-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.1.157-android14-11-g12ec16899c1d",
                    "上游实验适配", "实验适配", "0"},
            {"6.1.157-android14-11-g19a495a97bff",
                    "上游实验适配", "实验适配", "0"},
            {"6.1.157-android14-11-g2646292297b1",
                    "上游实验适配", "实验适配", "0"},
            {"6.12.81-android16-6-g890797cbdad4-abogki586174351-4k",
                    "Magic9 / AAP-125（实机验证）", "已验证", "1"},
            {"6.6.139-android15-8-g160d27909d27-abogki586174352-4k",
                    "HOneClick AAK-125（上游适配）", "实验适配", "0"},
            {"6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k",
                    "HOneClick BRM-125（上游适配）", "实验适配", "0"},
            {"6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k",
                    "HOneClick BRS-125（上游适配）", "实验适配", "0"},
            {"6.1.157-android14-11-geea2a15bc40e",
                    "HOneClick BVL-125（上游适配）", "实验适配", "0"},
            {"6.1.157-android14-11-g2089e0a5e930",
                    "HOneClick CGA-125（上游适配）", "实验适配", "0"},
            {"6.1.157-android14-11-g17aaa32c57d4",
                    "HOneClick CGL-125（上游适配）", "实验适配", "0"},
            {"6.1.157-android14-11-ge27fb19dd3b8",
                    "HOneClick DNP-125（上游适配）", "实验适配", "0"},
            {"5.15.194-android13-8-00038-g853eb7b6b965-ab15936612",
                    "HOneClick ELI-125（上游适配）", "实验适配", "0"},
            {"6.1.157-android14-11-g0587e0ec075e",
                    "HOneClick FCP-125（上游适配）", "实验适配", "0"},
            {"5.15.194-android13-8-gd1cdcc28f0f7",
                    "HOneClick PGS-125（上游实验）", "实验适配", "0"},
            {"6.1.157-android14-11-gce4c681b9fb2",
                    "HOneClick ROD2-125（上游适配）", "实验适配", "0"},
            {"6.1.157-android14-11-gff6ee03ef986",
                    "HOneClick ROL-125（上游实验）", "实验适配", "0"},
            {"6.6.118-android15-8-gc901ea41aa32-ab15981388-4k",
                    "HOneClick VKJ-125（上游适配）", "实验适配", "0"}
    };

    // device name, model code, verification note, kernel short build
    private static final String[][] MODELS = {
            {"荣耀 WIN", "AAP-AN00", "当前设备 · 已验证", "g142"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "上游已验证", "g142"}
    };

    // Public model/kernel mappings; these are experimental until a matching
    // payload is validated on the exact kernel build.
    private static final String[][] EXPERIMENTAL_MODELS = {
            {"荣耀 Magic9", "MLY-AN00", "g890797 已实机验证 · g52d15df 上游适配", "g142 / g3a7ac / g52d15df / g890797"},
            {"荣耀 Magic9 超能版", "MLM-AN00", "上游适配", "g52d15df"},
            {"荣耀 Magic9 Pro Max", "WKL-AN20 / WKL-AN80", "实验适配", "g928 / gfee"},
            {"荣耀 Magic8 Pro Air", "LDY-AN00", "实验适配", "g4b36"},
            {"荣耀 Magic8 Pro", "BKQ-AN10", "实验适配", "g3a7ac"},
            {"荣耀 WIN RT", "AAK-AN00", "实验适配", "g082e5"},
            {"荣耀 WIN RT2", "BRT-AN00", "实验适配", "g3a7ac"},
            {"荣耀 GT", "AMG-AN00", "实验适配", "g264"},
            {"荣耀 X70", "MTN-AN00", "实验适配", "g19a"}
    };
    // model name, model code, kernel short build
    private static final String[][] MODEL_VERSIONS = {
            {"荣耀 WIN", "AAP-AN00", "g142"},
            {"荣耀 WIN", "AAP-AN00", "g890797"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "g142"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "g3a7ac"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "gfde"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "g890797"},
            {"荣耀 Magic9", "MLY-AN00", "g142"},
            {"荣耀 Magic9", "MLY-AN00", "g3a7ac"},
            {"荣耀 Magic9", "MLY-AN00", "g52d15df"},
            {"荣耀 Magic9", "MLY-AN00", "g890797"},
            {"荣耀 Magic9 超能版", "MLM-AN00", "g52d15df"},
            {"荣耀 Magic9 Pro Max", "WKL-AN20 / WKL-AN80", "g928"},
            {"荣耀 Magic9 Pro Max", "WKL-AN20 / WKL-AN80", "gfee"},
            {"荣耀 Magic8 Pro Air", "LDY-AN00", "g4b36"},
            {"荣耀 Magic8 Pro Air", "LDY-AN00", "g890797"},
            {"荣耀 Magic8 Pro", "BKQ-AN10", "g3a7ac"},
            {"荣耀 Magic8 Pro", "BKQ-AN10", "g890797"},
            {"荣耀 WIN RT", "AAK-AN00", "g082e5"},
            {"荣耀 WIN RT", "AAK-AN00", "g160d279"},
            {"荣耀 WIN RT2", "BRT-AN00", "g3a7ac"},
            {"荣耀 WIN RT2", "BRT-AN00", "g890797"},
            {"荣耀 GT", "AMG-AN00", "g264"},
            {"荣耀 X70", "MTN-AN00", "g19a"},
            // HOneClick 2.1-beta2 11.0.0.125 upstream model/kernel coverage
            {"荣耀 Robot Phone", "APH-AN00", "g890797"},
            {"荣耀 WIN 平板", "HES-W00", "g890797"},
            {"荣耀 Magic V6", "PNM-AN10", "g890797"},
            {"荣耀 MagicPad 3 Pro 12.3 英寸", "YLE-W00", "g890797"},
            {"荣耀 Magic V3", "FCP-AN10", "g0587e0"},
            {"荣耀 Magic V5", "MBH-AN10", "g160d279"},
            {"荣耀 Magic6", "BVL-AN00", "geea2a1"},
            {"荣耀 400", "DNN-AN00", "g160d279"},
            {"荣耀 400 Pro", "DNP-AN00", "ge27fb1"},
            {"荣耀 200", "ELI-AN00", "g853eb7"},
            {"荣耀 500", "MEY-AN00", "g160d279"},
            {"荣耀 500 Pro", "MEP-AN00", "g160d279"},
            {"荣耀 WIN2", "BRM-AN00", "gd8d5fa4"},
            {"荣耀 WIN Turbo2", "BRS-AN00", "g51a21ba"},
            {"荣耀 WIN Turbo / 荣耀 Power2", "SER-AN00", "g51a21ba"},
            {"荣耀 600 Pro", "VKI-AN00", "g51a21ba"},
            {"荣耀 600 超级版 / 元气版", "VKJ-AN00", "gc901ea"},
            {"荣耀 600 超级版 / 元气版", "VKJ-AN00", "g160d279"},
            {"荣耀 GT Pro", "PPG-AN00", "g160d279"},
            {"荣耀 Magic7", "PTP-AN00", "g160d279"},
            {"荣耀 MagicPad 3 13.3 英寸", "CGA-W00", "g2089e0"},
            {"荣耀 MagicPad 3 12.5 英寸", "CGL-W00", "g17aaa3"},
            {"荣耀平板 MagicPad 2 12.3", "ROD2-W09", "gce4c68"},
            {"荣耀平板 10 Pro 11.5", "ROL-W00", "gff6ee0"},
            {"荣耀 Magic5", "PGT-AN00", "gd1cdcc"},
            {"荣耀 PGS（未确认）", "PGS-LGRPG1", "gd1cdcc"},
            {"荣耀 PGT20（未确认）", "PGT20-LGRPG1", "gd1cdcc"}
    };
    private static final String AAP_MODEL = "AAP-AN00";
    private static final String CHAIN_99491 = "cve99491";
    private static final String CHAIN_53361 = "cve53361";
    private static final String CHAIN_98260 = "cve98260";
    private static final String CVE_DATE_99491 = "2026-11-19";
    private static final String CVE_DATE_98260 = "2026-10-06";
    private static final String CVE_DATE_53361 = "2026-07-04";
    private static final String UPDATE_REPO = "fengnanrui/HenryRoot-Magic9";
    private static final String GITHUB_URL = "https://github.com/fengnanrui/HenryRoot-Magic9";
    private static final String SHIZUKU_URL =
            "https://github.com/RikkaApps/Shizuku/releases/latest";
    private static final String SHIZUKU_NEXT_URL =
            "https://github.com/rushiranpise/Shizuku-Next/releases/latest";
    private static final String[] KERNELS_98260 = {
            REL,
            "6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k",
            "6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k"
    };

    // name, package, engine flavor, official download page
    private static final String[][] MANAGER_CANDIDATES = {
            {"KernelSU", "me.weishu.kernelsu", "kernelsu",
                    "https://github.com/tiann/KernelSU/releases/latest"},
            {"KernelSU Next", "com.rifsxd.ksunext", "next",
                    "https://github.com/KernelSU-Next/KernelSU-Next/releases/latest"}
    };
    private static final String KERNELSU_PKG = "me.weishu.kernelsu";

    private static final class ManagerInfo {
        final String name, pkg, flavor, version, url;
        final boolean installed;
        ManagerInfo(String name, String pkg, String flavor, String version, boolean installed,
                    String url) {
            this.name = name;
            this.pkg = pkg;
            this.flavor = flavor;
            this.version = version == null ? "" : version;
            this.installed = installed;
            this.url = url;
        }
    }

    private TextView log, status, statusLabel;
    private TextView recordText, terminalOutput;
    private EditText terminalInput;
    private ScrollView terminalScroll;
    private CheckBox terminalSu;
    private LinearLayout successHero;
    private TextView managerSummary, payloadValue, vulnValue, modeValue, chainSupport;
    private TextView chainTime, chainSummary, channelSummary;
    private TextView kernelValue;
    private TextView quickModelValue;
    private TextView quickModelCaption;
    private TextView settingsLogPath;
    private String targetModelName = "荣耀 WIN";
    private String targetModelCode = "AAP-AN00";
    private String targetKernelShort = "g142";
    private String targetKernelRelease = REL;
    private LinearLayout managerList, channelList, chainList;
    private final List<ManagerInfo> managers = new ArrayList<>();
    private int selectedManager = -1;
    private String selectedChain = CHAIN_99491;
    private Button runBtn, checkBtn, permBtn, cleanBtn;
    private boolean pendingStartPair;
    private volatile boolean rootProbeRunning;
    private long lastRootProbeTime;
    private long lastLocalAdbProbeTime;
    private NsdManager nsdManager;
    private NsdManager.DiscoveryListener pairDiscovery;
    private Runnable pairDiscoveryTimeout;
    private boolean pairDiscoveryRunning;
    private NsdManager.DiscoveryListener connectDiscovery;
    private Runnable connectDiscoveryTimeout;
    private boolean connectDiscoveryRunning;
    private long lastAutoConnectPairTime;
    private long lastPairResultTime;
    private Dialog execDialog;
    private FrameLayout execOverlay;
    private View execCard;
    private ScrollView execScroll;
    private TextView execLog, execTitle, execStatus;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final StringBuilder buf = new StringBuilder();
    private static boolean englishUi;
    private static boolean lightTheme;

    private static String tr(String zh, String en) {
        return englishUi ? en : zh;
    }

    private void applyPalette() {
        SharedPreferences pref = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        englishUi = pref.getBoolean("ui_english", false);
        lightTheme = pref.getBoolean("ui_light", false);
        if (lightTheme) {
            C_BG = Color.parseColor("#F4F2ED");
            C_BG_TOP = Color.parseColor("#FBFAF7");
            C_CARD = Color.parseColor("#FFFFFF");
            C_CARD_TOP = Color.parseColor("#FFFFFF");
            C_CARD_BOTTOM = Color.parseColor("#F9F7F2");
            C_STROKE = Color.parseColor("#E2DED4");
            C_TEXT = Color.parseColor("#1D2328");
            C_MUTED = Color.parseColor("#6B757F");
            C_ACCENT = Color.parseColor("#2F7C5D");
            C_ACCENT_DIM = Color.parseColor("#D6E7DC");
            C_ACCENT_FG = Color.parseColor("#FFFFFF");
            C_WARN = Color.parseColor("#9A6510");
            C_RED = Color.parseColor("#B23A3A");
            C_BTN = Color.parseColor("#EDF0F2");
            C_ROW = Color.parseColor("#F1F3F5");
            C_ROW_CURRENT = Color.parseColor("#E3F1E9");
            C_BTN_DISABLED = Color.parseColor("#DFE4E8");
            C_BTN_PRESSED = Color.parseColor("#E2E8ED");
            C_ACCENT_DISABLED = Color.parseColor("#B9C9BF");
            C_ACCENT_PRESSED = Color.parseColor("#286A4F");
            C_HERO_BG_TOP = Color.parseColor("#E7F7ED");
            C_HERO_BG_BOTTOM = Color.parseColor("#CFF0DD");
            C_HERO_STROKE = Color.parseColor("#B4DDC3");
            C_HERO_TEXT = Color.parseColor("#0D3823");
            C_HERO_MUTED = Color.parseColor("#4D6F5B");
            C_HERO_BADGE = Color.parseColor("#2E8B57");
            C_HERO_BADGE_FG = Color.parseColor("#FFFFFF");
            C_HERO_STATE_BG = Color.parseColor("#F7DDE2");
            C_HERO_STATE_TEXT = Color.parseColor("#8F2F40");
            C_HERO_CHECK = Color.parseColor("#268453");
        } else {
            C_BG = Color.parseColor("#090B0D");
            C_BG_TOP = Color.parseColor("#0C1013");
            C_CARD = Color.parseColor("#101316");
            C_CARD_TOP = Color.parseColor("#12171A");
            C_CARD_BOTTOM = Color.parseColor("#0E1215");
            C_STROKE = Color.parseColor("#1E252B");
            C_TEXT = Color.parseColor("#ECF0F2");
            C_MUTED = Color.parseColor("#7E8993");
            C_ACCENT = Color.parseColor("#A8D5BA");
            C_ACCENT_DIM = Color.parseColor("#2A4035");
            C_ACCENT_FG = Color.parseColor("#090B0D");
            C_WARN = Color.parseColor("#D8B36C");
            C_RED = Color.parseColor("#D88F8F");
            C_BTN = Color.parseColor("#171C20");
            C_ROW = Color.parseColor("#0D1013");
            C_ROW_CURRENT = Color.parseColor("#15211A");
            C_BTN_DISABLED = Color.parseColor("#111518");
            C_BTN_PRESSED = Color.parseColor("#20272D");
            C_ACCENT_DISABLED = Color.parseColor("#3B4F43");
            C_ACCENT_PRESSED = Color.parseColor("#93C3A8");
            C_HERO_BG_TOP = Color.parseColor("#173D29");
            C_HERO_BG_BOTTOM = Color.parseColor("#0A1F15");
            C_HERO_STROKE = Color.parseColor("#2A5B3E");
            C_HERO_TEXT = Color.parseColor("#F2FAF5");
            C_HERO_MUTED = Color.parseColor("#9CBCA9");
            C_HERO_BADGE = Color.parseColor("#62E28F");
            C_HERO_BADGE_FG = Color.parseColor("#052112");
            C_HERO_STATE_BG = Color.parseColor("#4A1F2A");
            C_HERO_STATE_TEXT = Color.parseColor("#F1B7C0");
            C_HERO_CHECK = Color.parseColor("#62E28F");
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        boolean lightPref = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getBoolean("ui_light", false);
        setTheme(lightPref
                ? android.R.style.Theme_Material_Light_NoActionBar
                : android.R.style.Theme_Material_NoActionBar);
        super.onCreate(b);
        applyPalette();
        Shell.init(this);
        Shell.setMode(getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getInt("channel", Shell.MODE_SHIZUKU));
        scanExternalKernelPacks();
        selectedChain = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("chain", CHAIN_99491);
        if (!CHAIN_53361.equals(selectedChain) && !CHAIN_98260.equals(selectedChain)) {
            selectedChain = CHAIN_99491;
        }
        loadTargetSelection();
        SharedPreferences bootPrefs = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (bootPrefs.getInt("adb_cleanup_v13", 0) < 1) {
            // Remove stale test pairing endpoints left by the development harness.
            bootPrefs.edit()
                    .remove("adb_host")
                    .remove("adb_pair_port")
                    .remove("adb_connect_port")
                    .remove("pair_result_ok")
                    .remove("pair_result_error")
                    .remove("pair_result_time")
                    .putInt("adb_cleanup_v13", 1)
                    .apply();
            PairNotifier.cancelAll(this);
        }
        PairNotifier.ensureChannel(this);
        lastPairResultTime = bootPrefs.getLong("pair_result_time", 0);
        loadManagers();
        configureMagic9Defaults();
        buildUi();
        String kernel = currentKernel();
        if (Shell.isAdb()) {
            if (LocalAdb.isConnected()) {
                setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            } else {
                setStatus("状态：无线调试未连接，请先配对/连接", "#D8B36C");
            }
        } else if (Shell.isUsb()) {
            setStatus("状态：USB 调试：复制电脑命令并在电脑终端运行", "#D8B36C");
        } else if (supportsKernel(CHAIN_99491, kernel)) {
            setStatus("状态：内核已匹配 " + kernelAdapterShort(kernel)
                    + "，等待检查 Shizuku", "#D8B36C");
        } else {
            setStatus("状态：当前内核未匹配内置载荷", "#D88F8F");
        }
        if (EXTERNAL_125_PACKS.contains(kernel)) {
            append("[*] 检测到外置内核适配包: " + kernelAdapterLabel(kernel) + "\n");
        }
        append("提示：Shizuku 或无线调试通道任选其一；重启后请至少等待 5 分钟再提权。\n");
        restoreRootSuccessHero();
        probeRootState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        long t = sp.getLong("pair_result_time", 0);
        if (t > lastPairResultTime) {
            lastPairResultTime = t;
            boolean ok = sp.getBoolean("pair_result_ok", false);
            String err = sp.getString("pair_result_error", "");
            if (ok) {
                append("[*] 无线调试配对成功\n");
                setStatus("状态：配对成功，请点「2. 连接无线调试」", "#A8D5BA");
            } else {
                append("[-] 无线调试配对失败"
                        + (err == null || err.isEmpty() ? "" : ": " + err) + "\n");
                setStatus("状态：配对失败，请重试", "#D88F8F");
            }
        }
        maybeAutoConnectAfterPair();
        probeRootState();
    }

    @Override
    protected void onDestroy() {
        stopPairDiscovery();
        stopConnectDiscovery();
        if (execDialog != null) {
            try { execDialog.dismiss(); } catch (Throwable ignored) {}
            cleanupExecDialog();
        }
        super.onDestroy();
    }

    private void loadManagers() {
        managers.clear();
        for (String[] c : MANAGER_CANDIDATES) {
            boolean installed = false;
            String version = "";
            try {
                PackageInfo pi = getPackageManager().getPackageInfo(c[1], 0);
                installed = true;
                version = pi.versionName;
            } catch (Throwable ignored) {
                // Kept in the list as "未安装" so supported managers stay visible.
            }
            managers.add(new ManagerInfo(c[0], c[1], c[2], version, installed, c[3]));
        }
        selectedManager = -1;
        String saved = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("manager", "");
        for (int i = 0; i < managers.size(); i++) {
            if (managers.get(i).installed && managers.get(i).pkg.equals(saved)) {
                selectedManager = i;
                break;
            }
        }
        if (selectedManager < 0) {
            for (int i = 0; i < managers.size(); i++) {
                if (managers.get(i).installed) {
                    selectedManager = i;
                    break;
                }
            }
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static String currentKernel() {
        try {
            StructUtsname u = Os.uname();
            if (u.release != null && u.release.length() > 0) return u.release;
        } catch (Throwable ignored) {}
        return System.getProperty("os.version", "unknown");
    }

    private static String deviceName() {
        return Build.MANUFACTURER + " " + Build.MODEL;
    }

    private static String kernelReleaseForShort(String shortCode) {
        for (String[] k : KERNELS) {
            if (k[0].contains("-" + shortCode)) return k[0];
        }
        return "";
    }

    private static String kernelShortOf(String release) {
        if (release == null || release.isEmpty()) return "—";
        int gi = release.indexOf("-g");
        if (gi >= 0) {
            String tail = release.substring(gi + 2);
            int dash = tail.indexOf('-');
            return "g" + (dash > 0 ? tail.substring(0, dash) : tail);
        }
        return release;
    }

    /** 99491 125-family kernels: any embedded adapter or external pack. */
    private static boolean is125Kernel(String release) {
        return Assets.isEmbedded125(release) || EXTERNAL_125_PACKS.contains(release);
    }

    private static String kernelAdapterLabel(String release) {
        if (EXTERNAL_125_PACKS.contains(release)) {
            return "外置适配包 / " + kernelShortOf(release);
        }
        String tag = Assets.embedded125Tag(release);
        if (tag != null) return kernelShortOf(release) + " / " + tag;
        return "g142";
    }

    private static String kernelAdapterShort(String release) {
        if (EXTERNAL_125_PACKS.contains(release)) {
            return "外置适配包（" + kernelShortOf(release) + "）";
        }
        String tag = Assets.embedded125Tag(release);
        if (tag != null) return kernelShortOf(release) + "（" + tag + "）";
        return "g142";
    }

    /** Scan optional future-kernel packs under files/kernels/<uname-r>/. */
    private void scanExternalKernelPacks() {
        EXTERNAL_125_PACKS.clear();
        File base = getExternalFilesDir(null);
        if (base == null) return;
        File root = new File(base, "kernels");
        File[] dirs = root.listFiles();
        if (dirs == null) return;
        for (File d : dirs) {
            if (d.isDirectory() && Assets.has125Pack(d)) {
                EXTERNAL_125_PACKS.add(d.getName());
            }
        }
    }

    private void loadTargetSelection() {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        String savedName = sp.getString("target_model_name", null);
        String savedCode = sp.getString("target_model_code", null);
        String savedShort = sp.getString("target_kernel_short", null);
        String savedRelease = sp.getString("target_kernel_release", null);
        String actual = currentKernel();
        boolean actualKnown = false;
        for (String[] r : MODEL_VERSIONS) {
            if (r[1].equals(Build.MODEL)
                    && actual.equals(kernelReleaseForShort(r[2]))) {
                actualKnown = true;
                break;
            }
        }
        if (savedName != null && savedCode != null && savedShort != null
                && savedRelease != null && !savedRelease.isEmpty()
                && (savedRelease.equals(actual) || !actualKnown)) {
            targetModelName = savedName;
            targetModelCode = savedCode;
            targetKernelShort = savedShort;
            targetKernelRelease = savedRelease;
            return;
        }
        for (String[] r : MODEL_VERSIONS) {
            if (!r[1].equals(Build.MODEL)) continue;
            String release = kernelReleaseForShort(r[2]);
            if (actual.equals(release)) {
                targetModelName = r[0];
                targetModelCode = r[1];
                targetKernelShort = r[2];
                targetKernelRelease = release;
                return;
            }
        }
        targetModelName = tr("当前设备", "Current device");
        targetModelCode = Build.MODEL;
        targetKernelShort = "—";
        targetKernelRelease = actual;
    }

    private void saveTargetSelection() {
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("target_model_name", targetModelName)
                .putString("target_model_code", targetModelCode)
                .putString("target_kernel_short", targetKernelShort)
                .putString("target_kernel_release", targetKernelRelease)
                .apply();
    }

    private GradientDrawable rounded(int color, int strokeColor) {
        return rounded(color, strokeColor, 16);
    }

    private GradientDrawable rounded(int color, int strokeColor, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(dp(1), strokeColor);
        return g;
    }

    private GradientDrawable cardBackground() {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{C_CARD_TOP, C_CARD_BOTTOM});
        g.setCornerRadius(dp(22));
        g.setStroke(dp(1), C_STROKE);
        return g;
    }

    private Drawable buttonBackground(int bg) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},
                rounded(bg == C_ACCENT
                                ? C_ACCENT_DISABLED : C_BTN_DISABLED,
                        0, 15));
        int pressed = (bg == C_ACCENT)
                ? C_ACCENT_PRESSED : C_BTN_PRESSED;
        states.addState(new int[]{android.R.attr.state_pressed},
                rounded(pressed, 0, 15));
        states.addState(new int[0],
                rounded(bg, bg == C_ACCENT ? 0 : C_STROKE, 15));
        return states;
    }

    private GradientDrawable circleButtonBackground(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        g.setStroke(dp(1), C_STROKE);
        return g;
    }

    private Drawable iconButtonBackground() {
        if (magic9LightUi()) return timerButtonBackground(false);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},
                circleButtonBackground(C_BTN_DISABLED));
        states.addState(new int[]{android.R.attr.state_pressed},
                circleButtonBackground(C_BTN_PRESSED));
        states.addState(new int[0], circleButtonBackground(C_BTN));
        return states;
    }

    private Button makeIconButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(magic9LightUi() ? timerPrimary() : C_TEXT);
        b.setTextSize(18);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setIncludeFontPadding(false);
        b.setStateListAnimator(null);
        b.setBackground(iconButtonBackground());
        return b;
    }

    private GradientDrawable dotIndicator(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    private LinearLayout addCard(LinearLayout parent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(magic9LightUi() ? magicGlassCard() : cardBackground());
        int p = dp(18);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        parent.addView(card, lp);
        return card;
    }

    private void addSection(LinearLayout card, String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(this);
        bar.setBackground(rounded(C_ACCENT, 0, 2));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(14), dp(2));
        blp.rightMargin = dp(8);
        row.addView(bar, blp);
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(magic9LightUi() ? timerSecondary() : C_MUTED);
        t.setTextSize(magic9LightUi() ? 17 : 12);
        t.setTypeface(Typeface.create("sans-serif-medium",
                magic9LightUi() ? Typeface.BOLD : Typeface.NORMAL));
        t.setLetterSpacing(magic9LightUi() ? 0f : 0.08f);
        row.addView(t);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(2);
        rlp.bottomMargin = dp(10);
        card.addView(row, rlp);
    }

    private void addNote(LinearLayout card, String text) {
        final TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(magic9LightUi() ? timerSecondary() : C_MUTED);
        t.setTextSize(12);
        t.setLineSpacing(0f, 1.25f);
        t.setPadding(0, dp(2), 0, dp(4));
        boolean collapsible = text != null && (text.length() > 44 || text.indexOf('\n') >= 0);
        if (collapsible) {
            t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.END);
            final boolean[] expanded = {false};
            final TextView toggle = new TextView(this);
            toggle.setText("展开 ▾");
            toggle.setTextColor(magic9LightUi() ? Color.parseColor("#1FA84E") : C_ACCENT);
            toggle.setTextSize(11);
            toggle.setTypeface(Typeface.DEFAULT_BOLD);
            toggle.setGravity(Gravity.END);
            toggle.setPadding(0, dp(1), dp(2), dp(4));
            View.OnClickListener click = new View.OnClickListener() {
                public void onClick(View v) {
                    expanded[0] = !expanded[0];
                    if (expanded[0]) {
                        t.setMaxLines(Integer.MAX_VALUE);
                        t.setEllipsize(null);
                        toggle.setText("收起 ▴");
                    } else {
                        t.setMaxLines(2);
                        t.setEllipsize(TextUtils.TruncateAt.END);
                        toggle.setText("展开 ▾");
                    }
                }
            };
            toggle.setOnClickListener(click);
            t.setOnClickListener(click);
            card.addView(t);
            card.addView(toggle);
        } else {
            card.addView(t);
        }
    }

    /** Add a small manual expand/collapse toggle followed by its content view. */
    private TextView addCollapseToggle(final LinearLayout parent, final View content,
                                       final String collapsedLabel, final String expandedLabel) {
        content.setVisibility(View.GONE);
        final TextView toggle = new TextView(this);
        toggle.setText(collapsedLabel + " ▾");
        toggle.setTextColor(magic9LightUi() ? Color.parseColor("#1FA84E") : C_ACCENT);
        toggle.setTextSize(12);
        toggle.setTypeface(Typeface.DEFAULT_BOLD);
        toggle.setGravity(Gravity.END);
        toggle.setPadding(0, dp(6), dp(2), dp(6));
        toggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean show = content.getVisibility() != View.VISIBLE;
                content.setVisibility(show ? View.VISIBLE : View.GONE);
                toggle.setText((show ? expandedLabel : collapsedLabel) + (show ? " ▴" : " ▾"));
            }
        });
        parent.addView(toggle);
        parent.addView(content);
        return toggle;
    }

    /** A large, prominent primary action button. */
    private void styleHeroButton(Button b) {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable disabled = new GradientDrawable();
        disabled.setColor(Color.parseColor("#99B8C4BC"));
        disabled.setCornerRadius(dp(30));
        disabled.setStroke(dp(1), Color.parseColor("#66FFFFFF"));
        states.addState(new int[]{-android.R.attr.state_enabled}, disabled);
        GradientDrawable pressed = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#1BB95A"), Color.parseColor("#0D8A45")});
        pressed.setCornerRadius(dp(30));
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        GradientDrawable normal = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#3FE07A"), Color.parseColor("#12A150")});
        normal.setCornerRadius(dp(30));
        normal.setStroke(dp(2), Color.parseColor("#CCFFFFFF"));
        states.addState(new int[0], normal);
        b.setBackground(states);
        b.setTextColor(Color.WHITE);
        b.setTextSize(23);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setMinHeight(dp(104));
        b.setPadding(dp(24), dp(22), dp(24), dp(22));
        b.setElevation(dp(6));
    }

    private TextView addPair(LinearLayout card, String key, String value, int valueColor) {
        TextView k = new TextView(this);
        k.setText(key);
        k.setTextColor(magic9LightUi() ? timerSecondary() : C_MUTED);
        k.setTextSize(10);
        k.setLetterSpacing(0.06f);
        k.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        k.setPadding(0, dp(5), 0, 0);
        card.addView(k);
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(timerTextColor(valueColor));
        v.setTextSize(13);
        v.setTypeface(Typeface.MONOSPACE);
        v.setPadding(0, 0, 0, dp(2));
        card.addView(v);
        return v;
    }

    private Button makeButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(magic9LightUi() ? timerPrimary() : fg);
        b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setBackground(magic9LightUi()
                ? timerButtonBackground(bg == C_ACCENT) : buttonBackground(bg));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        b.setMinHeight(0);
        b.setMinWidth(0);
        b.setIncludeFontPadding(false);
        b.setStateListAnimator(null);
        return b;
    }

    private CheckBox addPrefCheck(LinearLayout parent, final SharedPreferences prefs,
                                  final String key, String label, boolean defaultValue) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label);
        cb.setTextColor(timerPrimary());
        cb.setTextSize(14);
        cb.setChecked(prefs.getBoolean(key, defaultValue));
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton button, boolean checked) {
                prefs.edit().putBoolean(key, checked).apply();
            }
        });
        parent.addView(cb);
        return cb;
    }

    private void addKernelRow(LinearLayout card, String currentKernel, String[] item) {
        boolean current = item[0].equals(currentKernel);
        boolean verified = "1".equals(item[3]);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rounded(current ? C_ROW_CURRENT : C_ROW,
                current ? C_ACCENT_DIM : C_STROKE));
        int p = dp(8);
        row.setPadding(p, p, p, p);

        TextView line1 = new TextView(this);
        line1.setText((current ? "● " : "○ ") + item[0]);
        line1.setTypeface(Typeface.MONOSPACE);
        line1.setTextSize(10);
        line1.setTextColor(current ? C_ACCENT : (verified ? C_TEXT : C_MUTED));
        row.addView(line1);

        TextView line2 = new TextView(this);
        line2.setText((current ? "当前设备 · " : "") + item[1]
                + " · 漏洞 CVE-2026-99491 · " + item[2]);
        line2.setTextSize(11);
        line2.setTextColor(current ? C_ACCENT : C_MUTED);
        line2.setPadding(0, dp(2), 0, 0);
        row.addView(line2);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        card.addView(row, lp);
    }

    private LinearLayout makeQuickCardBase() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(C_CARD, C_STROKE, 18));
        int p = dp(12);
        card.setPadding(p, p, p, p);
        card.setClickable(true);
        card.setFocusable(true);
        return card;
    }

    private TextView quickText(String text, int color, int sizeSp) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(color);
        v.setTextSize(sizeSp);
        v.setLineSpacing(0f, 1.1f);
        return v;
    }

    private void updateQuickModel() {
        if (quickModelValue != null) {
            quickModelValue.setText(targetModelName);
        }
        if (quickModelCaption != null) {
            String preferred = preferredChainForKernel(targetKernelRelease);
            String suffix;
            if (preferred == null) {
                suffix = tr("未内置载荷", "no bundled payload");
                quickModelCaption.setTextColor(C_RED);
            } else if (!targetKernelRelease.equals(currentKernel())) {
                suffix = tr("与当前不一致", "does not match current");
                quickModelCaption.setTextColor(C_WARN);
            } else {
                suffix = tr("点击切换", "Tap to change");
                quickModelCaption.setTextColor(C_MUTED);
            }
            quickModelCaption.setText(targetKernelShort + " · " + suffix);
        }
    }

    private void addQuickRow(LinearLayout root) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout model = makeQuickCardBase();
        TextView ml = quickText(tr("选择机型", "SELECT MODEL"), C_MUTED, 9);
        ml.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        model.addView(ml);
        quickModelValue = quickText(targetModelName, C_TEXT, 14);
        quickModelValue.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        quickModelValue.setPadding(0, dp(6), 0, 0);
        model.addView(quickModelValue);
        quickModelCaption = quickText("", C_MUTED, 9);
        quickModelCaption.setPadding(0, dp(4), 0, 0);
        model.addView(quickModelCaption);
        model.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showModelChooser();
            }
        });
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = dp(7);
        row.addView(model, l1);

        LinearLayout db = makeQuickCardBase();
        TextView dl = quickText(tr("检查数据库", "DATABASE"), C_MUTED, 9);
        dl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        db.addView(dl);
        TextView dv = quickText(tr("机型 / 内核", "Models / kernels"), C_TEXT, 14);
        dv.setPadding(0, dp(6), 0, 0);
        db.addView(dv);
        TextView dc = quickText(tr("支持列表", "supported list"), C_MUTED, 9);
        dc.setPadding(0, dp(4), 0, 0);
        db.addView(dc);
        db.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showDatabaseDialog();
            }
        });
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l2.rightMargin = dp(7);
        row.addView(db, l2);

        LinearLayout adapt = makeQuickCardBase();
        TextView al = quickText(tr("适配手机", "SELF-ADAPT"), C_MUTED, 9);
        al.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        adapt.addView(al);
        TextView av = quickText(tr("提取 boot", "Extract boot"), C_TEXT, 14);
        av.setPadding(0, dp(6), 0, 0);
        adapt.addView(av);
        TextView ac = quickText(tr("自助适配", "local toolchain"), C_MUTED, 9);
        ac.setPadding(0, dp(4), 0, 0);
        adapt.addView(ac);
        adapt.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showAdaptDialog();
            }
        });
        row.addView(adapt, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(14);
        root.addView(row, rlp);
        updateQuickModel();
    }

    private LinearLayout makeSuccessHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{C_HERO_BG_TOP, C_HERO_BG_BOTTOM});
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), C_HERO_STROKE);
        hero.setBackground(bg);
        int p = dp(18);
        hero.setPadding(p, p, p, p);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout badges = new LinearLayout(this);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setGravity(Gravity.CENTER_VERTICAL);

        TextView lkm = new TextView(this);
        lkm.setText("LKM");
        lkm.setTextColor(C_HERO_BADGE_FG);
        lkm.setTextSize(12);
        lkm.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        lkm.setBackground(rounded(C_HERO_BADGE, 0, 20));
        lkm.setPadding(dp(12), dp(4), dp(12), dp(4));
        badges.addView(lkm);

        TextView mode = new TextView(this);
        mode.setText(tr("临时 root", "Temporary root"));
        mode.setTextColor(C_HERO_STATE_TEXT);
        mode.setTextSize(12);
        mode.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mode.setBackground(rounded(C_HERO_STATE_BG, 0, 20));
        mode.setPadding(dp(12), dp(4), dp(12), dp(4));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        mlp.leftMargin = dp(8);
        badges.addView(mode, mlp);
        left.addView(badges);

        TextView title = new TextView(this);
        title.setText(tr("提权成功", "Root succeeded"));
        title.setTextColor(C_HERO_TEXT);
        title.setTextSize(27);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setPadding(0, dp(8), 0, 0);
        left.addView(title);

        TextView ver = new TextView(this);
        ver.setText(tr("版本: ", "Version: ") + appVersionShort());
        ver.setTextColor(C_HERO_MUTED);
        ver.setTextSize(12);
        ver.setPadding(0, dp(4), 0, 0);
        left.addView(ver);

        hero.addView(left, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        ImageView check = new ImageView(this);
        int icon = getResources().getIdentifier(
                "ic_success_check", "drawable", getPackageName());
        if (icon != 0) check.setImageResource(icon);
        check.setColorFilter(C_HERO_CHECK);
        check.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        check.setAdjustViewBounds(true);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(94), dp(94));
        clp.leftMargin = dp(12);
        hero.addView(check, clp);
        return hero;
    }

    private String appVersionShort() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionName == null ? "?" : pi.versionName;
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String readBootId() {
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    new FileInputStream("/proc/sys/kernel/random/boot_id"), "UTF-8"));
            try {
                String s = r.readLine();
                return s == null ? "" : s.trim();
            } finally {
                r.close();
            }
        } catch (Throwable t) {
            return "";
        }
    }

    private void showRootSuccessHero() {
        if (successHero != null) successHero.setVisibility(View.VISIBLE);
        if (statusLabel != null) statusLabel.setVisibility(View.GONE);
        if (status != null) status.setVisibility(View.GONE);
        String boot = readBootId();
        if (!boot.isEmpty()) {
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putString("root_success_boot", boot).apply();
        }
    }

    private void probeRootState() {
        if (rootProbeRunning) return;
        if (successHero != null && successHero.getVisibility() == View.VISIBLE) return;
        if (execDialog != null) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastRootProbeTime < 4000) return;
        lastRootProbeTime = now;
        rootProbeRunning = true;
        new Thread(new Runnable() {
            public void run() {
                boolean rooted = false;
                boolean module = false;
                boolean direct = false;
                boolean viaShell = false;
                boolean viaAdb = false;
                try {
                    module = rootModuleLoadedNow();
                    if (!module && !Shell.isUsb() && Shell.ready()) {
                        String id = Shell.exec("su -c id 2>&1");
                        viaShell = id.contains("uid=0");
                    }
                    if (!module && !viaShell) {
                        viaAdb = checkRootViaLocalAdb();
                    }
                    if (!module && !viaShell && !viaAdb) {
                        direct = directSuRoot();
                    }
                    rooted = module || direct || viaShell || viaAdb;
                } catch (Throwable ignored) {}
                rootProbeRunning = false;
                if (rooted) {
                    ui.post(new Runnable() {
                        public void run() {
                            showRootSuccessHero();
                        }
                    });
                }
            }
        }).start();
    }

    private boolean checkRootViaLocalAdb() {
        if (!LocalAdb.isConnected()) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastLocalAdbProbeTime < 30000) return false;
            lastLocalAdbProbeTime = now;
            SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
            String host = sp.getString("adb_host", "127.0.0.1");
            String portText = sp.getString("adb_connect_port", "5555");
            int port;
            try {
                port = Integer.parseInt(portText);
            } catch (Throwable t) {
                port = 5555;
            }
            try {
                if (!LocalAdb.connect(host, port)) return false;
            } catch (Throwable t) {
                return false;
            }
        }
        if (!LocalAdb.isConnected()) return false;
        String mod = LocalAdb.exec(
                "grep -Ei 'kernelsu|ksu|apatch|magisk' /proc/modules 2>/dev/null");
        if (mod.contains("kernelsu") || mod.contains("ksu")
                || mod.contains("apatch")
                || mod.contains("magisk")) {
            return true;
        }
        return LocalAdb.exec("su -c id 2>&1").contains("uid=0");
    }

    private static boolean rootModuleLoadedNow() {
        String[] suPaths = {
                "/system/bin/su", "/system/xbin/su", "/sbin/su",
                "/su/bin/su", "/magisk/.core/bin/su"
        };
        for (String path : suPaths) {
            try {
                if (new File(path).exists()) return true;
            } catch (Throwable ignored) {}
        }
        String[] moduleDirs = {
                "kernelsu", "kernelsu_lkm", "ksu", "apatch", "magisk"
        };
        for (String module : moduleDirs) {
            try {
                if (new File("/sys/module/" + module).exists()) return true;
            } catch (Throwable ignored) {}
        }
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    new FileInputStream("/proc/modules"), "UTF-8"));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    String name = line.trim().split("\\s+")[0]
                            .toLowerCase(Locale.ROOT);
                    if (name.contains("kernelsu") || name.contains("ksu")
                            || name.contains("apatch")
                            || name.contains("magisk")) {
                        return true;
                    }
                }
            } finally {
                r.close();
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean directSuRoot() {
        Process p = null;
        try {
            p = new ProcessBuilder("su", "-c", "id")
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(15, TimeUnit.SECONDS)) {
                p.destroy();
                return false;
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    p.getInputStream(), "UTF-8"));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    if (line.contains("uid=0")) return true;
                }
            } finally {
                r.close();
            }
        } catch (Throwable ignored) {
            if (p != null) p.destroy();
        }
        return false;
    }

    private void restoreRootSuccessHero() {
        String saved = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("root_success_boot", "");
        String now = readBootId();
        if (!saved.isEmpty() && saved.equals(now)) {
            if (successHero != null) successHero.setVisibility(View.VISIBLE);
            if (statusLabel != null) statusLabel.setVisibility(View.GONE);
            if (status != null) status.setVisibility(View.GONE);
        }
    }

    private void showModelChooser() {
        final List<String> names = new ArrayList<>();
        for (String[] r : MODEL_VERSIONS) {
            if (!names.contains(r[0])) names.add(r[0]);
        }
        final String[] items = names.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(tr("选择机型", "Choose model"))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        showKernelChooser(names.get(which));
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private void showKernelChooser(final String modelName) {
        final List<String> shorts = new ArrayList<>();
        final List<String> labels = new ArrayList<>();
        for (String[] r : MODEL_VERSIONS) {
            if (!r[0].equals(modelName)) continue;
            String release = kernelReleaseForShort(r[2]);
            String status = kernelStatus(release);
            String chains = chainListForKernel(release);
            shorts.add(r[2]);
            labels.add(r[2] + " · " + trStatus(status)
                    + (chains.isEmpty()
                    ? " · " + tr("未内置载荷", "no bundled payload")
                    : " · " + chains)
                    + "\n" + release);
        }
        new AlertDialog.Builder(this)
                .setTitle(modelName + " · " + tr("内核版本", "kernel version"))
                .setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        String shortCode = shorts.get(which);
                        String release = kernelReleaseForShort(shortCode);
                        String code = "";
                        for (String[] r : MODEL_VERSIONS) {
                            if (r[0].equals(modelName) && r[2].equals(shortCode)) {
                                code = r[1];
                                break;
                            }
                        }
                        targetModelName = modelName;
                        targetModelCode = code;
                        targetKernelShort = shortCode;
                        targetKernelRelease = release;
                        String preferred = preferredChainForKernel(release);
                        if (preferred != null) {
                            selectedChain = preferred;
                            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                    .putString("chain", selectedChain).apply();
                            refreshChainRows();
                        }
                        saveTargetSelection();
                        updateQuickModel();
                        updateChannelButtons();
                        append("\n[*] " + tr("已选择机型", "Selected model") + ": "
                                + modelName + " / " + shortCode + "\n");
                        String message;
                        if (preferred == null) {
                            message = tr("该版本未内置载荷；正在检查 Shizuku",
                                    "No bundled payload for this version; checking Shizuku");
                        } else if (!release.equals(currentKernel())) {
                            message = tr("所选版本与当前内核不一致；正在检查 Shizuku",
                                    "Selected version does not match current kernel; checking Shizuku");
                        } else {
                            message = tr("已选择，正在检查 Shizuku",
                                    "Selected; checking Shizuku");
                        }
                        Toast.makeText(MainActivity.this,
                                message,
                                Toast.LENGTH_SHORT).show();
                        check();
                    }
                })
                .setNegativeButton(tr("返回", "Back"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        showModelChooser();
                    }
                })
                .show();
    }

    private static String kernelStatus(String release) {
        for (String[] k : KERNELS) {
            if (k[0].equals(release)) return k[2];
        }
        if (EXTERNAL_125_PACKS.contains(release)) return "外置适配包";
        return "未在数据库";
    }

    private static String preferredChainForKernel(String release) {
        if (REL.equals(release)) return CHAIN_99491;
        if (supportsKernel(CHAIN_98260, release)) return CHAIN_98260;
        if (supportsKernel(CHAIN_53361, release)) return CHAIN_53361;
        if (supportsKernel(CHAIN_99491, release)) return CHAIN_99491;
        return null;
    }

    private static String chainListForKernel(String release) {
        StringBuilder sb = new StringBuilder();
        if (supportsKernel(CHAIN_99491, release)) appendChainName(sb, "99491");
        if (supportsKernel(CHAIN_98260, release)) appendChainName(sb, "98260");
        if (supportsKernel(CHAIN_53361, release)) appendChainName(sb, "53361");
        return sb.toString();
    }

    private static void appendChainName(StringBuilder sb, String name) {
        if (sb.length() > 0) sb.append(" / ");
        sb.append(name);
    }

    private String trStatus(String status) {
        if ("已验证".equals(status)) return tr("已验证", "verified");
        if ("实验适配".equals(status)) return tr("实验适配", "experimental");
        if ("外置适配包".equals(status)) return tr("外置适配包", "external pack");
        return tr(status, "not in database");
    }

    private void showDatabaseDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append(tr("当前设备", "Current device")).append(": ").append(deviceName()).append("\n");
        sb.append(tr("当前内核", "Current kernel")).append(": ").append(currentKernel()).append("\n");
        sb.append(tr("当前内核状态", "Kernel status")).append(": ")
                .append(trStatus(kernelStatus(currentKernel()))).append("\n\n");
        sb.append(tr("漏洞链支持", "Chain support")).append(":\n");
        sb.append("99491: ").append(supportsKernel(CHAIN_99491, currentKernel())
                ? tr("支持", "supported") : tr("不支持", "not supported")).append("\n");
        sb.append("98260: ").append(supportsKernel(CHAIN_98260, currentKernel())
                ? tr("支持", "supported") : tr("不支持", "not supported")).append("\n");
        sb.append("53361: ").append(supportsKernel(CHAIN_53361, currentKernel())
                ? tr("支持", "supported") : tr("不支持", "not supported")).append("\n");
        if (!EXTERNAL_125_PACKS.isEmpty()) {
            sb.append(tr("外置 125 适配包", "External 125 packs")).append(": ")
                    .append(TextUtils.join(", ", EXTERNAL_125_PACKS)).append("\n");
        }
        sb.append("\n");
        sb.append(tr("机型 / 内核库", "Model / kernel database")).append(":\n");
        for (String[] r : MODEL_VERSIONS) {
            String release = kernelReleaseForShort(r[2]);
            sb.append("· ").append(r[0]).append(" (").append(r[1]).append(")  ")
                    .append(r[2]).append(" · ").append(trStatus(kernelStatus(release)))
                    .append("\n");
        }
        sb.append("\n").append(tr("当前目标", "Selected target")).append(": ")
                .append(targetModelName).append(" / ").append(targetKernelShort);
        ScrollView scroll = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setText(sb.toString());
        tv.setTextColor(C_TEXT);
        tv.setTextSize(12);
        tv.setLineSpacing(0f, 1.25f);
        int p = dp(18);
        tv.setPadding(p, p, p, p);
        scroll.addView(tv);
        new AlertDialog.Builder(this)
                .setTitle(tr("检查数据库", "Check database"))
                .setView(scroll)
                .setPositiveButton(tr("关闭", "Close"), null)
                .show();
    }

    private void showAdaptDialog() {
        if (!Shell.ready()) {
            showDialog(tr("适配手机", "Self-adapt"),
                    tr("请先连接 Shizuku 或无线调试，再尝试提取当前 boot.img。",
                            "Connect Shizuku or wireless debugging before extracting boot.img."));
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(tr("自助适配", "Self-adapt"))
                .setMessage(tr(
                        "将连接当前 Shizuku/Shell 通道，尝试读取当前槽位的 boot.img，"
                                + "并在 /sdcard/Download/DSH-Go/自助适配/ 下生成 boot.img、设备信息与校验文件。\n\n"
                                + "Shizuku 只有 shell 权限；如果当前没有临时 root，读取 boot 分区会失败。\n"
                                + "该工具不会仅凭 boot.img 自动生成新的漏洞利用，生成的文件主要用于备份和后续适配。",
                        "The app will use the current Shizuku/shell channel to try reading the "
                                + "current slot's boot.img and create boot.img, device info, and a "
                                + "verification file under /sdcard/Download/DSH-Go/self-adapt/.\n\n"
                                + "Shizuku has shell-only privileges. Without temporary root, reading "
                                + "the boot partition will fail. This tool does not automatically "
                                + "generate a new exploit from boot.img; files are for backup and "
                                + "manual adaptation."))
                .setPositiveButton(tr("开始", "Start"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        startSelfAdapt();
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private void startSelfAdapt() {
        append("\n--- " + tr("自助适配", "Self-adapt") + " ---\n");
        Toast.makeText(this, tr("正在尝试提取当前 boot…", "Trying to extract current boot…"),
                Toast.LENGTH_SHORT).show();
        ui.postDelayed(new Runnable() {
            public void run() {
                new Thread(new Runnable() {
                    public void run() {
                        final String base = "/sdcard/Download/DSH-Go/自助适配/"
                                + Build.MODEL + "/" + currentKernel();
                        String slot = firstLine(Shell.exec("getprop ro.boot.slot_suffix")).trim();
                        String boot = "/dev/block/by-name/boot" + slot;
                        String cmd = "mkdir -p '" + base + "'; "
                                + "(su -c 'dd if=" + boot + " of=\"" + base
                                + "/boot.img\" bs=1M' 2>&1 || dd if=" + boot
                                + " of=\"" + base + "/boot.img\" bs=1M 2>&1)";
                        final String out = Shell.exec(cmd);
                        boolean ok = Shell.exec("test -s '" + base + "/boot.img' && echo OK")
                                .contains("OK");
                        if (ok) {
                            String sha = firstLine(Shell.exec("sha256sum '" + base
                                    + "/boot.img' 2>/dev/null"));
                            String info = "{\n"
                                    + "  \"model\": \"" + Build.MODEL + "\",\n"
                                    + "  \"device\": \"" + deviceName() + "\",\n"
                                    + "  \"kernel\": \"" + currentKernel() + "\",\n"
                                    + "  \"security_patch\": \"" + Build.VERSION.SECURITY_PATCH + "\",\n"
                                    + "  \"slot\": \"" + slot + "\",\n"
                                    + "  \"target_model\": \"" + targetModelName + "\",\n"
                                    + "  \"target_kernel\": \"" + targetKernelRelease + "\",\n"
                                    + "  \"boot_sha256\": \"" + sha + "\"\n"
                                    + "}\n";
                            Shell.exec("cat > '" + base + "/adapt-info.json' <<'EOF'\n"
                                    + info + "EOF\n");
                            Shell.exec("cat > '" + base + "/README.txt' <<'EOF'\n"
                                    + tr("自助适配资料：\n\n"
                                    + "boot.img：当前槽位 boot 分区镜像。\n"
                                    + "adapt-info.json：设备、内核、目标机型和 SHA-256。\n"
                                    + "README.txt：本说明。\n\n"
                                    + "注意：这不会自动生成新的漏洞利用或 profile。\n",
                                    "Self-adapt files:\n\n"
                                    + "boot.img: current slot boot image.\n"
                                    + "adapt-info.json: device, kernel, target model, SHA-256.\n"
                                    + "README.txt: this note.\n\n"
                                    + "Note: this does not generate a new exploit or profile.\n")
                                    + "EOF\n");
                            ui.post(new Runnable() {
                                public void run() {
                                    append("[*] " + tr("已保存", "Saved") + ": " + base + "\n");
                                    new AlertDialog.Builder(MainActivity.this)
                                            .setTitle(tr("适配资料已生成", "Adapt files created"))
                                            .setMessage(tr("已生成：", "Created:") + "\n"
                                                    + base + "/boot.img\n"
                                                    + base + "/adapt-info.json\n"
                                                    + base + "/README.txt\n\n"
                                                    + tr("注意：不会自动生成新的漏洞利用。",
                                                    "Note: no new exploit is generated."))
                                            .setPositiveButton(tr("知道了", "OK"), null)
                                            .show();
                                }
                            });
                        } else {
                            ui.post(new Runnable() {
                                public void run() {
                                    append("[-] " + tr("boot 提取失败", "boot extraction failed")
                                            + ": " + firstLine(out) + "\n");
                                    new AlertDialog.Builder(MainActivity.this)
                                            .setTitle(tr("需要临时 root", "Temporary root required"))
                                            .setMessage(tr(
                                                    "当前 Shizuku 只有 shell 权限，不能读取 boot 分区。\n\n"
                                                            + "请先完成一次临时 root 再试，或把 boot.img 手动放入：\n"
                                                            + base + "\n\n"
                                                            + "错误信息：" + firstLine(out),
                                                    "Shizuku has shell-only privileges and cannot "
                                                            + "read the boot partition.\n\n"
                                                            + "Complete a temporary root first, or "
                                                            + "place boot.img manually in:\n"
                                                            + base + "\n\nError: " + firstLine(out)))
                                            .setPositiveButton(tr("继续提权", "Continue rooting"),
                                                    new DialogInterface.OnClickListener() {
                                                        public void onClick(DialogInterface d, int w) {
                                                            run();
                                                        }
                                                    })
                                            .setNegativeButton(tr("关闭", "Close"), null)
                                            .show();
                                }
                            });
                        }
                    }
                }).start();
            }
        }, 150);
    }

    private void addModelRow(LinearLayout card, String name, String code,
                             String note, String kernelShort) {
        boolean current = Build.MODEL != null
                && (code.equalsIgnoreCase(Build.MODEL)
                || code.toUpperCase(Locale.ROOT).contains(Build.MODEL.toUpperCase(Locale.ROOT)));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rounded(current ? C_ROW_CURRENT : C_ROW,
                current ? C_ACCENT_DIM : C_STROKE));
        int p = dp(10);
        row.setPadding(p, p, p, p);

        TextView line1 = new TextView(this);
        line1.setText((current ? "● " : "○ ") + name + "（" + code + "）");
        line1.setTextColor(current ? C_ACCENT : C_TEXT);
        line1.setTextSize(13);
        line1.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(line1);

        TextView line2 = new TextView(this);
        line2.setText(note + " · 内核 " + kernelShort + " · CVE-2026-99491");
        line2.setTextColor(current ? C_ACCENT : C_MUTED);
        line2.setTextSize(11);
        line2.setPadding(0, dp(2), 0, 0);
        row.addView(line2);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        card.addView(row, lp);
    }

    private void configureMagic9Defaults() {
        if (!"MLY-AN00".equals(Build.MODEL)) return;
        targetModelName = "荣耀 Magic9";
        targetModelCode = "MLY-AN00";
        String actual = currentKernel();
        String matchedShort = null;
        String matchedRelease = null;
        for (String[] r : MODEL_VERSIONS) {
            if (!r[0].equals("荣耀 Magic9")) continue;
            String release = kernelReleaseForShort(r[2]);
            if (actual.equals(release)) {
                matchedShort = r[2];
                matchedRelease = release;
                break;
            }
        }
        if (matchedShort == null && is125Kernel(actual)) {
            matchedShort = kernelShortOf(actual);
            matchedRelease = actual;
        }
        if (matchedShort == null) {
            matchedShort = "g890797";
            matchedRelease = REL_125;
        }
        targetKernelShort = matchedShort;
        targetKernelRelease = matchedRelease;
        String preferred = preferredChainForKernel(targetKernelRelease);
        if (preferred != null) {
            selectedChain = preferred;
        } else if (!CHAIN_99491.equals(selectedChain) && !CHAIN_98260.equals(selectedChain)
                && !CHAIN_53361.equals(selectedChain)) {
            selectedChain = CHAIN_99491;
        }
        boolean validManager = selectedManager >= 0 && selectedManager < managers.size()
                && managers.get(selectedManager).installed;
        if (!validManager) {
            selectedManager = -1;
            for (int i = 0; i < managers.size(); i++) {
                ManagerInfo m = managers.get(i);
                if (m.installed && KERNELSU_PKG.equals(m.pkg)) {
                    selectedManager = i;
                    break;
                }
            }
            if (selectedManager < 0) {
                for (int i = 0; i < managers.size(); i++) {
                    if (managers.get(i).installed) { selectedManager = i; break; }
                }
            }
        }
        saveTargetSelection();
        if (selectedManager >= 0) {
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putString("manager", managers.get(selectedManager).pkg).apply();
        }
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("chain", selectedChain).apply();
    }

    private GradientDrawable magicGlassCard() {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#E6FFFFFF"), Color.parseColor("#B3FFFFFF")});
        g.setCornerRadius(dp(22));
        g.setStroke(dp(1), Color.parseColor("#99FFFFFF"));
        return g;
    }

    /** Magic9-specific one-screen flow, visually inspired by the public TimerRoot UI. */
    private void buildMagic9Ui() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        root.setPadding(p, p, p, p);
        scroll.addView(root);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageButton powerBtn = new ImageButton(this);
        int powerIcon = getResources().getIdentifier("ic_power", "drawable", getPackageName());
        if (powerIcon != 0) powerBtn.setImageResource(powerIcon);
        powerBtn.setColorFilter(C_RED);
        powerBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        powerBtn.setBackground(iconButtonBackground());
        powerBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        powerBtn.setContentDescription(tr("电源菜单", "Power menu"));
        powerBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showPowerMenu();
            }
        });
        topRow.addView(powerBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        View topSpacer = new View(this);
        topRow.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1f));
        Button settingsBtn = makeIconButton("⚙");
        settingsBtn.setContentDescription(tr("设置", "Settings"));
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showSettingsDialog();
            }
        });
        topRow.addView(settingsBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout.LayoutParams topRowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        topRowLp.bottomMargin = dp(10);
        root.addView(topRow, topRowLp);

        TextView eyebrow = new TextView(this);
        eyebrow.setText("HENRYROOT  /  MAGIC9 TEMP ROOT");
        eyebrow.setTextColor(C_ACCENT);
        eyebrow.setTextSize(10);
        eyebrow.setLetterSpacing(0.14f);
        eyebrow.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText("HenryRoot");
        title.setTextColor(timerPrimary());
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setPadding(0, dp(4), 0, 0);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("荣耀 Magic9 临时 Root · KernelSU 官方版 · 仅本次开机有效");
        sub.setTextColor(timerSecondary());
        sub.setTextSize(12);
        sub.setLetterSpacing(0.02f);
        sub.setPadding(0, dp(4), 0, dp(18));
        root.addView(sub);

        successHero = makeSuccessHero();
        successHero.setVisibility(View.GONE);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14);
        root.addView(successHero, heroLp);

        statusLabel = new TextView(this);
        statusLabel.setText(tr("当前状态", "Current status"));
        statusLabel.setTextColor(timerSecondary());
        statusLabel.setTextSize(10);
        statusLabel.setLetterSpacing(0.1f);
        statusLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        stlp.bottomMargin = dp(6);
        root.addView(statusLabel, stlp);

        status = new TextView(this);
        status.setText(tr("等待操作", "Waiting"));
        status.setTextColor(magic9LightUi() ? timerSecondary() : C_MUTED);
        status.setTextSize(20);
        status.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.setPadding(dp(16), dp(14), dp(16), dp(14));
        status.setBackground(magicGlassCard());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = dp(12);
        root.addView(status, slp);


        // ---- 漏洞链 ----
        LinearLayout chainCard = addCard(root);
        addSection(chainCard, "漏洞模型（漏洞链）");
        chainSummary = new TextView(this);
        chainSummary.setTextColor(timerPrimary());
        chainSummary.setTextSize(13);
        chainSummary.setTypeface(Typeface.DEFAULT_BOLD);
        chainSummary.setPadding(0, 0, 0, dp(2));
        chainCard.addView(chainSummary);
        LinearLayout chainContent = new LinearLayout(this);
        chainContent.setOrientation(LinearLayout.VERTICAL);
        chainList = new LinearLayout(this);
        chainList.setOrientation(LinearLayout.VERTICAL);
        chainContent.addView(chainList);
        chainSupport = new TextView(this);
        chainSupport.setTextColor(timerSecondary());
        chainSupport.setTextSize(11);
        chainSupport.setLineSpacing(0f, 1.25f);
        chainSupport.setPadding(0, dp(4), 0, dp(2));
        chainContent.addView(chainSupport);
        chainTime = new TextView(this);
        chainTime.setTextColor(timerSecondary());
        chainTime.setTextSize(11);
        chainTime.setLineSpacing(0f, 1.25f);
        chainTime.setPadding(0, dp(4), 0, dp(2));
        chainContent.addView(chainTime);
        addCollapseToggle(chainCard, chainContent, "切换漏洞链 / 支持机型", "收起漏洞链");
        addNote(chainCard, tr(
                "CVE-2026-53361 / 98260 为实验备用链，在 AAP-AN00 上尚未验证成功，"
                        + "失败可能导致重启，请谨慎。\nUSB 调试模式目前只支持 99491。",
                "CVE-2026-53361 / 98260 are experimental fallback chains and are not yet "
                        + "verified on AAP-AN00. A failure may reboot the phone.\n"
                        + "USB command mode currently supports 99491 only."));

        LinearLayout chcard = addCard(root);
        addSection(chcard, tr("运行通道", "Execution channel"));
        channelSummary = new TextView(this);
        channelSummary.setTextColor(timerPrimary());
        channelSummary.setTextSize(13);
        channelSummary.setTypeface(Typeface.DEFAULT_BOLD);
        channelSummary.setPadding(0, 0, 0, dp(2));
        chcard.addView(channelSummary);
        channelList = new LinearLayout(this);
        channelList.setOrientation(LinearLayout.VERTICAL);
        addCollapseToggle(chcard, channelList, "切换运行通道", "收起运行通道");
        addNote(chcard, tr(
                "Shizuku：启动并授权 Shizuku 后使用。\n"
                        + "无线调试：在开发者选项开启无线调试，首次输入配对码完成配对，然后输入连接端口即可免 Shizuku 运行。\n"
                        + "USB 调试：复制命令到电脑终端运行，由电脑通过 USB ADB 直接完成提权，不需要 Shizuku。",
                "Shizuku: start and authorize Shizuku first.\n"
                        + "Wireless debugging: enable wireless debugging in Developer options, "
                        + "pair with the code, then enter the connect port to run without Shizuku.\n"
                        + "USB debugging: copy the command and run it on the PC over USB ADB; "
                        + "Shizuku is not required."));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        checkBtn = makeButton(tr("1. 检查 Shizuku", "1. Check Shizuku"), C_BTN, C_TEXT);
        permBtn = makeButton(tr("2. 请求授权", "2. Request permission"), C_BTN, C_TEXT);
        LinearLayout.LayoutParams rlp1 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rlp1.rightMargin = dp(8);
        LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(checkBtn, rlp1);
        row.addView(permBtn, rlp2);
        LinearLayout.LayoutParams rowlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rowlp.bottomMargin = dp(8);
        root.addView(row, rowlp);

        runBtn = makeButton("开始提权", C_ACCENT, C_ACCENT_FG);
        styleHeroButton(runBtn);
        LinearLayout.LayoutParams runlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        runlp.topMargin = dp(4);
        runlp.bottomMargin = dp(18);
        root.addView(runBtn, runlp);

        // ---- 越狱后处理（修复、关闭调试与系统清理选项统一放在此卡片） ----
        final android.content.SharedPreferences debugPrefs =
                getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        LinearLayout postCard = addCard(root);
        addSection(postCard, "越狱后处理");
        addNote(postCard, "Root 成功后按顺序执行下方选项。越狱不会刷写分区，仅本次开机有效。");
        Button postRootBtn = makeButton("Root 验证与管理", C_BTN, C_TEXT);
        Button selinuxPostBtn = makeButton("SELinux 状态与模式", C_BTN, C_TEXT);
        postCard.addView(postRootBtn);
        postCard.addView(selinuxPostBtn);
        addPrefCheck(postCard, debugPrefs, "auto_fix_camera", "相机 / 相册修复（推荐）", true);
        addPrefCheck(postCard, debugPrefs, "auto_uninstall_telemetry", "卸载荣耀遥测（HiView 三件 + CHR，推荐）", true);
        addPrefCheck(postCard, debugPrefs, "auto_uninstall_carrier_telemetry", "卸载运营商信息收集（RegService / UEInfoCheck / AutoRegSms，推荐）", true);
        addPrefCheck(postCard, debugPrefs, "auto_uninstall_anti_cheat", "卸载行为认证 / 反作弊（HnBehaviorAuth / Bot 检测）", true);
        LinearLayout advanced = new LinearLayout(this);
        advanced.setOrientation(LinearLayout.VERTICAL);
        addPrefCheck(advanced, debugPrefs, "auto_disable_dev_options", "关闭开发者模式", false);
        addPrefCheck(advanced, debugPrefs, "auto_disable_usb_debug", "关闭 USB 调试", false);
        addPrefCheck(advanced, debugPrefs, "auto_disable_wireless_debug", "关闭无线调试", false);
        addPrefCheck(advanced, debugPrefs, "auto_disable_security_popup", "禁用安全弹窗（风险 / 病毒 / 反诈检测）", false);
        addPrefCheck(advanced, debugPrefs, "auto_uninstall_security_guard", "卸载杀毒插件（HnSecurityPluginBase，保留 SecurityServer）", false);
        addPrefCheck(advanced, debugPrefs, "auto_soft_reboot", "越狱后软重启（保留内核临时 Root）", false);
        addCollapseToggle(postCard, advanced, "更多选项（调试 / 弹窗 / 杀毒插件 / 软重启）", "收起更多选项");
        addNote(postCard, "默认：相机修复（实测 KernelSU 官方版也需修复）、卸载荣耀遥测、运营商信息收集与行为认证。SecurityServer 保留不卸载。可随时点下方“恢复已卸载模块”；关闭调试可能使 USB ADB 断开。");
        Button restoreModulesBtn = makeButton("恢复已卸载模块", C_BTN, C_TEXT);
        postCard.addView(restoreModulesBtn);
        restoreModulesBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { restoreUninstalledModules(); }
        });

        // ---- 临时 root 管理工具 ----
        LinearLayout mcard = addCard(root);
        addSection(mcard, "Root 管理器选择");
        managerSummary = new TextView(this);
        managerSummary.setTextColor(timerPrimary());
        managerSummary.setTextSize(13);
        managerSummary.setTypeface(Typeface.DEFAULT_BOLD);
        managerSummary.setPadding(0, dp(2), 0, dp(2));
        mcard.addView(managerSummary);
        managerList = new LinearLayout(this);
        managerList.setOrientation(LinearLayout.VERTICAL);
        addCollapseToggle(mcard, managerList, "切换 Root 管理器", "收起管理器列表");
        addNote(mcard, tr(
                "内置原版 KernelSU v3.3.2 官方载荷（ksud + android16-6.12 LKM）；KernelSU Next 从已安装 APK 提取匹配载荷。切换后从下一次提权开始生效。",
                "Bundled official KernelSU v3.3.2 payload (ksud + android16-6.12 LKM); "
                        + "KernelSU Next extracts its matching payload from the installed APK. "
                        + "Switching takes effect from the next root run."));

        // ---- 内核载荷 ----
        LinearLayout kcard = addCard(root);
        addSection(kcard, tr("内核载荷", "Kernel payload"));
        String kernel = currentKernel();
        addPair(kcard, tr("设备", "Device"), deviceName(), C_TEXT);
        kernelValue = addPair(kcard, tr("当前内核", "Current kernel"), kernel, C_TEXT);
        vulnValue = addPair(kcard, tr("当前漏洞链", "Selected chain"), "", C_TEXT);
        payloadValue = addPair(kcard, tr("载荷来源", "Payload source"), "", C_TEXT);
        modeValue = addPair(kcard, tr("利用模式", "Exploit mode"), "", C_TEXT);
        addNote(kcard, tr("已验证 2 个 · 上游实验适配 " + (KERNELS.length - 2) + " 个",
                "2 verified · " + (KERNELS.length - 2) + " upstream experimental"));
        addNote(kcard, tr(
                "主链 99491 内置 g142 与 HOneClick 125 家族 16 个内核适配（AAP-125 实机验证）；也支持外置内核适配包；"
                        + "未知新内核可把 125 适配包放到 files/kernels/<uname-r>/（详见文档）。"
                        + "备用链 53361 支持 g142，98260 支持 g142 / g3a7ac / gfde。",
                "Main chain 99491 bundles g142, g890797 (AAP-125) and g52d15df (MLM-125). "
                        + "For a future kernel, drop a 125 pack into files/kernels/<uname-r>/. "
                        + "Fallback chain 53361 supports g142; 98260 supports g142 / g3a7ac / gfde."));
        addNote(kcard, tr("内置载荷在 APK 内；外置适配包目录可通过 Shizuku/ADB 写入应用外部目录。",
                "Embedded payloads ship in the APK; external packs are read from the app external dir."));

        // ---- 清理 ----
        LinearLayout ccard = addCard(root);
        addSection(ccard, tr("临时文件清理", "Temporary file cleanup"));
        addNote(ccard, tr(
                "清理 /data/local/tmp 中由临时 root 产生的文件：99491/53361 工作目录、脚本、载荷缓存，以及 MagicRoot/旧版 Root 工具 等工具残留和启动镜像转储。\n不会删除 /data/adb、KernelSU 管理器数据和个人文件；当前开机的安全标记会保留。",
                "Removes temporary-root files under /data/local/tmp: 99491/53361 work dirs, "
                        + "scripts, payload caches, MagicRoot/旧版 Root 工具 leftovers, and boot "
                        + "image dumps.\n/data/adb, manager data, and personal files are kept; "
                        + "the current-boot safety marker is preserved."));
        cleanBtn = makeButton(tr("清理临时文件", "Clean temporary files"), C_BTN, C_TEXT);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(6);
        ccard.addView(cleanBtn, clp);

        // ---- 日志 ----
        LinearLayout lcard = addCard(root);
        addSection(lcard, tr("运行日志", "Run log"));
        log = new TextView(this);
        log.setTextColor(timerPrimary());
        log.setTextSize(10);
        log.setTypeface(Typeface.MONOSPACE);
        log.setLineSpacing(0f, 1.1f);
        lcard.addView(log);

        setMagic9Content(scroll, lcard);
        refreshChainRows();
        refreshChannelRows();
        refreshManagerRows();

        checkBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Shell.isAdb()) showPairMethodDialog();
                else if (Shell.isUsb()) showUsbHelpDialog();
                else check();
            }
        });
        permBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Shell.isAdb()) showConnectMethodDialog();
                else if (Shell.isUsb()) copyUsbCommand(true);
                else reqPerm();
            }
        });
        runBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { run(); }
        });
        cleanBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { confirmCleanup(); }
        });
        postRootBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showPostRootActions(); }
        });
        selinuxPostBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showSelinuxStatus(); }
        });
    }

    private boolean magic9LightUi() {
        return "MLY-AN00".equals(Build.MODEL);
    }

    private int timerPrimary() { return Color.parseColor("#1A1A1E"); }
    private int timerSecondary() { return Color.parseColor("#4A4A52"); }

    private int timerTextColor(int color) {
        if (!magic9LightUi()) return color;
        if (color == C_ACCENT) return Color.parseColor("#1FA84E");
        if (color == C_WARN) return Color.parseColor("#C97F00");
        if (color == C_RED) return Color.parseColor("#E03434");
        if (color == C_MUTED) return timerSecondary();
        return timerPrimary();
    }

    private GradientDrawable timerRowBackground(boolean selected) {
        return rounded(Color.parseColor(selected ? "#403FE07A" : "#66FFFFFF"),
                Color.parseColor(selected ? "#991FA84E" : "#66FFFFFF"), 16);
    }

    private Drawable timerButtonBackground(final boolean primary) {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(Color.parseColor(primary ? "#1FA858" : "#E5FFFFFF"));
        pressed.setCornerRadius(dp(18));
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        GradientDrawable normal = new GradientDrawable();
        if (primary) {
            normal = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.parseColor("#3FE07A"), Color.parseColor("#1FB85C")});
        } else {
            normal.setColor(Color.parseColor("#A8FFFFFF"));
            normal.setStroke(dp(1), Color.parseColor("#66FFFFFF"));
        }
        normal.setCornerRadius(dp(18));
        states.addState(new int[0], normal);
        return states;
    }

    /** HenryRoot landscape host with 主页 / 记录 / 终端 / 关于 bottom navigation. */
    private void setMagic9Content(final ScrollView homePage, LinearLayout logCard) {
        ViewGroup parent = (ViewGroup) logCard.getParent();
        if (parent != null) parent.removeView(logCard);

        final FrameLayout frame = new FrameLayout(this);
        ImageView background = new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int bg = getResources().getIdentifier("bg_landscape", "drawable", getPackageName());
        if (bg != 0) background.setImageResource(bg);
        background.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        frame.addView(background, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        FrameLayout.LayoutParams pageLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        pageLp.bottomMargin = dp(66);
        frame.addView(homePage, pageLp);

        // ---------- 记录页：越狱历史 + 本次运行日志 ----------
        final ScrollView recordPage = new ScrollView(this);
        recordPage.setVerticalScrollBarEnabled(false);
        LinearLayout recordRoot = new LinearLayout(this);
        recordRoot.setOrientation(LinearLayout.VERTICAL);
        recordRoot.setPadding(dp(20), dp(18), dp(20), dp(20));
        recordPage.addView(recordRoot);
        TextView recordTitle = new TextView(this);
        recordTitle.setText("记录");
        recordTitle.setTextColor(timerPrimary());
        recordTitle.setTextSize(28);
        recordTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        recordRoot.addView(recordTitle);
        TextView recordSub = new TextView(this);
        recordSub.setText("越狱 / 软重启历史与本次运行日志");
        recordSub.setTextColor(timerSecondary());
        recordSub.setTextSize(12);
        recordSub.setPadding(0, dp(4), 0, dp(14));
        recordRoot.addView(recordSub);
        LinearLayout recordCard = addCard(recordRoot);
        addSection(recordCard, "越狱 / 软重启记录");
        addNote(recordCard, "每次 Root 成功、失败、相机修复、系统清理与软重启都会自动追加记录；最新记录显示在最上方。");
        recordText = new TextView(this);
        recordText.setTextSize(11.5f);
        recordText.setTypeface(Typeface.MONOSPACE);
        recordText.setTextColor(timerPrimary());
        recordText.setLineSpacing(0f, 1.25f);
        recordText.setPadding(0, dp(4), 0, dp(8));
        recordText.setText(historyText().isEmpty() ? "暂无越狱记录" : historyText());
        recordCard.addView(recordText);
        LinearLayout recordActions = new LinearLayout(this);
        recordActions.setOrientation(LinearLayout.HORIZONTAL);
        Button copyRecordBtn = makeButton("复制记录", C_BTN, C_TEXT);
        Button clearRecordBtn = makeButton("清空记录", C_BTN, C_TEXT);
        LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        actionLp.rightMargin = dp(8);
        recordActions.addView(copyRecordBtn, actionLp);
        recordActions.addView(clearRecordBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        recordCard.addView(recordActions);
        recordRoot.addView(logCard);
        LinearLayout logActions = new LinearLayout(this);
        logActions.setOrientation(LinearLayout.HORIZONTAL);
        Button copyLogBtn = makeButton("复制本次日志", C_BTN, C_TEXT);
        Button clearLogBtn = makeButton("清空本次日志", C_BTN, C_TEXT);
        logActions.addView(copyLogBtn, actionLp);
        logActions.addView(clearLogBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        logCard.addView(logActions);
        recordPage.setVisibility(View.GONE);
        frame.addView(recordPage, pageLp);

        // ---------- 终端页：ADB shell / su ----------
        final ScrollView terminalPage = new ScrollView(this);
        terminalPage.setVerticalScrollBarEnabled(false);
        terminalScroll = terminalPage;
        LinearLayout termRoot = new LinearLayout(this);
        termRoot.setOrientation(LinearLayout.VERTICAL);
        termRoot.setPadding(dp(20), dp(18), dp(20), dp(20));
        terminalPage.addView(termRoot);
        TextView termTitle = new TextView(this);
        termTitle.setText("终端");
        termTitle.setTextColor(timerPrimary());
        termTitle.setTextSize(28);
        termTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        termRoot.addView(termTitle);
        TextView termSub = new TextView(this);
        termSub.setText("ADB shell · 通过当前执行通道");
        termSub.setTextColor(timerSecondary());
        termSub.setTextSize(12);
        termSub.setPadding(0, dp(4), 0, dp(14));
        termRoot.addView(termSub);
        LinearLayout termCard = addCard(termRoot);
        addSection(termCard, "ADB shell");
        addNote(termCard, "通过 Shizuku / 无线调试通道执行 shell 命令。若通道未就绪，请先到主页完成检查与授权；开启 su 后以 Root 身份执行。");
        terminalOutput = new TextView(this);
        terminalOutput.setTextSize(11.5f);
        terminalOutput.setTypeface(Typeface.MONOSPACE);
        terminalOutput.setTextColor(timerPrimary());
        terminalOutput.setLineSpacing(0f, 1.2f);
        terminalOutput.setPadding(dp(12), dp(12), dp(12), dp(12));
        terminalOutput.setBackground(rounded(Color.parseColor("#80FFFFFF"),
                Color.parseColor("#B3FFFFFF"), 12));
        terminalOutput.setText("HenryRoot ADB shell\n输入命令后点击“执行”。\n");
        LinearLayout.LayoutParams outLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(300));
        outLp.topMargin = dp(6);
        outLp.bottomMargin = dp(8);
        termCard.addView(terminalOutput, outLp);
        terminalInput = new EditText(this);
        terminalInput.setSingleLine(true);
        terminalInput.setHint("输入命令，例如 getprop ro.build.version.release");
        terminalInput.setHintTextColor(timerSecondary());
        terminalInput.setTextColor(timerPrimary());
        terminalInput.setTextSize(14);
        terminalInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        terminalInput.setBackground(rounded(Color.parseColor("#99FFFFFF"),
                Color.parseColor("#CCFFFFFF"), 12));
        termCard.addView(terminalInput, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        terminalSu = new CheckBox(this);
        terminalSu.setText("以 root 执行（su -c）");
        terminalSu.setTextColor(timerPrimary());
        terminalSu.setTextSize(14);
        termCard.addView(terminalSu);
        LinearLayout termActions = new LinearLayout(this);
        termActions.setOrientation(LinearLayout.HORIZONTAL);
        Button runTermBtn = makeButton("执行 ADB Shell", C_ACCENT, C_ACCENT_FG);
        Button clearTermBtn = makeButton("清空终端", C_BTN, C_TEXT);
        termActions.addView(runTermBtn, actionLp);
        termActions.addView(clearTermBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        termCard.addView(termActions);
        terminalPage.setVisibility(View.GONE);
        frame.addView(terminalPage, pageLp);

        // ---------- 关于页 ----------
        final ScrollView aboutPage = new ScrollView(this);
        aboutPage.setVerticalScrollBarEnabled(false);
        LinearLayout aboutRoot = new LinearLayout(this);
        aboutRoot.setOrientation(LinearLayout.VERTICAL);
        aboutRoot.setPadding(dp(20), dp(18), dp(20), dp(20));
        aboutPage.addView(aboutRoot);
        TextView aboutTitle = new TextView(this);
        aboutTitle.setText("关于");
        aboutTitle.setTextColor(timerPrimary());
        aboutTitle.setTextSize(28);
        aboutTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        aboutRoot.addView(aboutTitle);
        TextView aboutSub = new TextView(this);
        aboutSub.setText("HenryRoot · 荣耀 Magic9 临时 Root");
        aboutSub.setTextColor(timerSecondary());
        aboutSub.setTextSize(12);
        aboutSub.setPadding(0, dp(4), 0, dp(14));
        aboutRoot.addView(aboutSub);
        LinearLayout appCard = addCard(aboutRoot);
        addSection(appCard, "HenryRoot");
        addPair(appCard, "版本", appVersionLabel(), C_ACCENT);
        addPair(appCard, "包名", getPackageName(), C_TEXT);
        addNote(appCard, "面向荣耀 Magic9 的临时 Root 工具：基于 HonorTempRoot v1.41 的 Magic9 专用修改，保留 CVE-2026-99491 主链，使用原版 KernelSU 官方管理器与载荷，并加入相机 / 相册保护、越狱后处理、记录与 ADB shell 终端。");
        LinearLayout projectCard = addCard(aboutRoot);
        addSection(projectCard, "Magic9 临时 Root 项目");
        addNote(projectCard, "主要针对 Magic9（MLY-AN00，MagicOS 11 / Android 17，内核 g142）适配：\n"
                + "• 99491 主链 + 原版 KernelSU v3.3.2 最新官方载荷\n"
                + "• Root 后相机 / 相册保护，保持 SELinux Enforcing\n"
                + "• 越狱后处理：开发者模式 / 调试开关 / 安全弹窗 / 系统模块 / 软重启\n"
                + "• 不刷写 boot、init_boot 等分区，重启后临时 Root 失效");
        addNote(projectCard, "后续如有新的 Magic9 适配或参考项目，会在此页补充。");
        LinearLayout refCard = addCard(aboutRoot);
        addSection(refCard, "参考项目与致谢");
        addNote(refCard, "本分支主要基于 Magic9 临时 Root 方案，并参考以下公开项目：");
        Button honorBtn = makeButton("HonorTempRoot（上游漏洞链）", C_BTN, C_TEXT);
        Button honeBtn = makeButton("HOneClick（载荷来源参考）", C_BTN, C_TEXT);
        Button kernelSuBtn = makeButton("KernelSU 官方（Root 管理器）", C_BTN, C_TEXT);
        refCard.addView(honorBtn);
        refCard.addView(honeBtn);
        refCard.addView(kernelSuBtn);
        honorBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openDownloadUrl("https://github.com/LJ6776/HonorTempRoot", "HonorTempRoot"); }
        });
        honeBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openDownloadUrl("https://github.com/superboyyy/HOneClick", "HOneClick"); }
        });
        kernelSuBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openDownloadUrl("https://github.com/tiann/KernelSU/releases/latest", "KernelSU"); }
        });
        addNote(refCard, "源码许可与构建信息见发布包内的 README、PROVENANCE 与许可文件。");
        aboutPage.setVisibility(View.GONE);
        frame.addView(aboutPage, pageLp);

        // ---------- 底部导航 ----------
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER);
        bottom.setPadding(dp(6), dp(6), dp(6), dp(6));
        bottom.setBackground(magicGlassCard());
        final Button homeTab = makeButton("主页", C_BTN, C_TEXT);
        final Button recordTab = makeButton("记录", C_BTN, C_TEXT);
        final Button terminalTab = makeButton("终端", C_BTN, C_TEXT);
        final Button aboutTab = makeButton("关于", C_BTN, C_TEXT);
        final Button[] tabs = {homeTab, recordTab, terminalTab, aboutTab};
        LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tabLp.leftMargin = dp(3);
        tabLp.rightMargin = dp(3);
        for (Button tab : tabs) bottom.addView(tab, tabLp);
        FrameLayout.LayoutParams bottomLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(60), Gravity.BOTTOM);
        bottomLp.leftMargin = dp(16);
        bottomLp.rightMargin = dp(16);
        bottomLp.bottomMargin = dp(8);
        frame.addView(bottom, bottomLp);

        homeTab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                homePage.setVisibility(View.VISIBLE);
                recordPage.setVisibility(View.GONE);
                terminalPage.setVisibility(View.GONE);
                aboutPage.setVisibility(View.GONE);
                selectBottomTab(homeTab, tabs);
            }
        });
        recordTab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                homePage.setVisibility(View.GONE);
                recordPage.setVisibility(View.VISIBLE);
                terminalPage.setVisibility(View.GONE);
                aboutPage.setVisibility(View.GONE);
                selectBottomTab(recordTab, tabs);
                refreshRecordText();
            }
        });
        terminalTab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                homePage.setVisibility(View.GONE);
                recordPage.setVisibility(View.GONE);
                terminalPage.setVisibility(View.VISIBLE);
                aboutPage.setVisibility(View.GONE);
                selectBottomTab(terminalTab, tabs);
            }
        });
        aboutTab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                homePage.setVisibility(View.GONE);
                recordPage.setVisibility(View.GONE);
                terminalPage.setVisibility(View.GONE);
                aboutPage.setVisibility(View.VISIBLE);
                selectBottomTab(aboutTab, tabs);
            }
        });
        selectBottomTab(homeTab, tabs);

        copyRecordBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                android.content.ClipboardManager cm = (android.content.ClipboardManager)
                        getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("HenryRoot 记录",
                        historyText().isEmpty() ? recordText.getText() : historyText()));
                Toast.makeText(MainActivity.this, "记录已复制", Toast.LENGTH_SHORT).show();
            }
        });
        clearRecordBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                        .putString("root_history", "").apply();
                refreshRecordText();
                Toast.makeText(MainActivity.this, "越狱记录已清空", Toast.LENGTH_SHORT).show();
            }
        });
        copyLogBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                android.content.ClipboardManager cm = (android.content.ClipboardManager)
                        getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(
                        "HenryRoot 日志", buf.toString()));
                Toast.makeText(MainActivity.this, "日志已复制", Toast.LENGTH_SHORT).show();
            }
        });
        clearLogBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                buf.setLength(0);
                log.setText("");
            }
        });
        runTermBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { runTerminalCommand(); }
        });
        clearTermBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                terminalOutput.setText("HenryRoot ADB shell\n");
            }
        });
        setContentView(frame);
    }

    private void selectBottomTab(Button selected, Button[] tabs) {
        for (Button b : tabs) {
            boolean on = b == selected;
            if (magic9LightUi()) {
                b.setBackground(timerButtonBackground(on));
            } else {
                b.setBackground(buttonBackground(on ? C_ROW_CURRENT : C_BTN));
            }
            b.setTextColor(magic9LightUi() ? timerPrimary() : C_TEXT);
        }
    }

    private void refreshRecordText() {
        if (recordText == null) return;
        String h = historyText();
        recordText.setText(h.isEmpty() ? "暂无越狱记录" : h);
    }

    private String historyText() {
        return getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("root_history", "");
    }

    private synchronized void addRootRecord(String text) {
        String time = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
        String old = historyText();
        String updated = "[" + time + "] " + text + (old.isEmpty() ? "" : "\n" + old);
        String[] lines = updated.split("\n");
        if (lines.length > 80) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 80; i++) {
                if (i > 0) sb.append("\n");
                sb.append(lines[i]);
            }
            updated = sb.toString();
        }
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("root_history", updated).apply();
        ui.post(new Runnable() {
            public void run() { refreshRecordText(); }
        });
    }

    private void runTerminalCommand() {
        if (terminalInput == null || terminalOutput == null) return;
        final String cmd = terminalInput.getText().toString().trim();
        if (cmd.isEmpty()) return;
        if (!Shell.ready()) {
            terminalOutput.append("\n$ " + cmd + "\n[!] 执行通道未就绪，请先到主页授权 Shizuku 或无线调试。\n");
            return;
        }
        final boolean useSu = terminalSu != null && terminalSu.isChecked();
        terminalInput.setText("");
        terminalOutput.append("\n$ " + cmd + "\n");
        new Thread(new Runnable() {
            public void run() {
                String quoted = "'" + cmd.replace("'", "'\\''") + "'";
                String full = useSu ? "su -c " + quoted + " 2>&1" : cmd + " 2>&1";
                String out = Shell.exec(full);
                final String show = out == null ? "" : out;
                ui.post(new Runnable() {
                    public void run() {
                        if (terminalOutput != null) {
                            terminalOutput.append(show);
                            if (!show.endsWith("\n")) terminalOutput.append("\n");
                        }
                    }
                });
            }
        }).start();
    }

    /** The verified Magic9 camera fix: patch only the camera HAL's socket rules. */
    private synchronized String fixCameraAfterRoot() {
        StringBuilder sb = new StringBuilder();
        String id = firstLine(Shell.exec("su -c id 2>&1"));
        if (!id.contains("uid=0")) {
            sb.append("[相机保护] 未检测到可用 Root: ").append(id).append("\nCAMERA_FAILED\n");
            return sb.toString();
        }
        sb.append("[相机保护] 补齐 hal_camera_default SELinux socket 权限\n");
        String[] patches = {
                "allow hal_camera_default hal_camera_default socket { create getattr read write ioctl bind connect }",
                "allow hal_camera_default hal_camera_default unix_stream_socket create"
        };
        for (String stmt : patches) {
            String out = Shell.exec("su -c '/data/adb/ksud sepolicy patch \"" + stmt + "\"' 2>&1");
            if (out.contains("__ERR__")) sb.append(out);
        }
        Shell.exec("am force-stop com.hihonor.camera 2>&1");
        Shell.exec("su -c \"kill -9 $(pidof vendor.qti.camera.provider-service_64) $(pidof cameraserver) 2>/dev/null\" 2>&1");
        int devices = 0;
        for (int i = 0; i < 40; i++) {
            try { Thread.sleep(1500L); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            String count = firstLine(Shell.exec("dumpsys media.camera | sed -n 's/^Number of camera devices: //p' | head -1 2>/dev/null"));
            try { devices = Integer.parseInt(count.trim()); } catch (Throwable ignored) { devices = 0; }
            if (devices > 0) break;
        }
        String se = firstLine(Shell.exec("su -c getenforce 2>&1"));
        if (devices > 0) {
            sb.append("[相机保护] CAMERA_READY devices=").append(devices)
                    .append(" SELinux=").append(se).append("\n");
        } else {
            sb.append("[相机保护] CAMERA_FAILED devices=0 SELinux=").append(se).append("\n");
        }
        return sb.toString();
    }

    /** Root success maintenance: camera fix always first, then selected cleanups. */
    private void applyPostRootMaintenance() {
        final android.content.SharedPreferences prefs =
                getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        final boolean cameraFix = prefs.getBoolean("auto_fix_camera", true);
        final boolean disableDev = prefs.getBoolean("auto_disable_dev_options", false);
        final boolean usb = prefs.getBoolean("auto_disable_usb_debug", false);
        final boolean wireless = prefs.getBoolean("auto_disable_wireless_debug", false);
        final boolean popup = prefs.getBoolean("auto_disable_security_popup", false);
        final boolean telemetry = prefs.getBoolean("auto_uninstall_telemetry", true);
        final boolean carrierTelemetry = prefs.getBoolean("auto_uninstall_carrier_telemetry", true);
        final boolean guard = prefs.getBoolean("auto_uninstall_security_guard", false);
        final boolean antiCheat = prefs.getBoolean("auto_uninstall_anti_cheat", true);
        final boolean softReboot = prefs.getBoolean("auto_soft_reboot", false);
        append("[*] 已请求 Root 后维护：相机修复=" + cameraFix + "，开发者模式关闭=" + disableDev
                + "，USB 调试关闭=" + usb + "，无线调试关闭=" + wireless
                + "，安全弹窗=" + popup + "，卸载 HiView 遥测=" + telemetry
                + "，卸载运营商信息收集=" + carrierTelemetry
                + "，卸载反作弊=" + antiCheat + "，卸载杀毒插件=" + guard
                + "，软重启=" + softReboot + "\n");
        ui.postDelayed(new Runnable() {
            public void run() {
                new Thread(new Runnable() {
                    public void run() {
                        StringBuilder summary = new StringBuilder("越狱后处理：");
                        if (cameraFix) {
                            append("[*] Root 后相机 / 相册保护开始…\n");
                            String cameraResult = fixCameraAfterRoot();
                            append(cameraResult + "\n");
                            summary.append(cameraResult.contains("CAMERA_READY")
                                    ? "相机已修复；" : "相机修复失败；");
                        } else {
                            append("[*] 已按勾选跳过相机修复\n");
                        }
                        if (telemetry) {
                            append("[*] 卸载荣耀遥测组件…\n");
                            String h1 = uninstallPackage("com.hihonor.hiview");
                            String h2 = uninstallPackage("com.hihonor.hiviewpush");
                            String h3 = uninstallPackage("com.hihonor.hiviewtunnel");
                            String h4 = uninstallPackage("com.hihonor.android.chr");
                            append("[*] HiView: " + h1 + "\n");
                            append("[*] HiViewPush: " + h2 + "\n");
                            append("[*] HiViewTunnel: " + h3 + "\n");
                            append("[*] HnChrService（用户体验计划）: " + h4 + "\n");
                            summary.append("荣耀遥测已处理；");
                        }
                        if (carrierTelemetry) {
                            append("[*] 卸载运营商信息收集组件…\n");
                            String c1 = uninstallPackage("com.hihonor.regservice");
                            String c2 = uninstallPackage("com.hihonor.android.UEInfoCheck");
                            String c3 = uninstallPackage("com.hihonor.android.AutoRegSms");
                            append("[*] RegService: " + c1 + "\n");
                            append("[*] UEInfoCheck: " + c2 + "\n");
                            append("[*] AutoRegSms: " + c3 + "\n");
                            summary.append("运营商信息收集已处理；");
                        }
                        if (antiCheat) {
                            append("[*] 卸载行为认证 / 反作弊模块…\n");
                            String a1 = uninstallPackage("com.hihonor.behaviorauth");
                            append("[*] 行为认证 / Bot 检测（HwBehaviorBotDetector）: " + a1 + "\n");
                            summary.append("行为认证 / 反作弊已处理；");
                        }
                        if (guard) {
                            append("[*] 卸载杀毒插件 HnSecurityPluginBase（保留 SecurityServer）…\n");
                            String g1 = uninstallPackage("com.hihonor.securitypluginbase");
                            append("[*] 杀毒插件 HnSecurityPluginBase: " + g1 + "\n");
                            summary.append("杀毒插件已处理；");
                        }
                        if (popup) {
                            String out = Shell.exec("su -c 'settings put global app_check_risk 0; "
                                    + "settings put system hsm_antivirus 0; "
                                    + "settings put global fraud_cloud_security_check 0; "
                                    + "settings put global wifi_cloud_security_check 0; "
                                    + "settings put secure adb_install_need_confirm 0; "
                                    + "settings put secure install_non_market_apps 1' 2>&1");
                            append("[*] 安全弹窗检测开关已关闭\n" + out + "\n");
                            summary.append("安全弹窗已关闭；");
                        }
                        if (disableDev) {
                            String out = Shell.exec("su -c 'settings put global development_settings_enabled 0' 2>&1");
                            append("[*] 开发者模式已关闭\n" + out + "\n");
                            summary.append("开发者模式已关闭；");
                        }
                        if (wireless) {
                            String out = Shell.exec("su -c 'settings put global adb_wifi_enabled 0' 2>&1");
                            append("[*] 无线调试已关闭\n" + out + "\n");
                            summary.append("无线调试已关闭；");
                        }
                        if (usb) {
                            String out = Shell.exec("su -c 'settings put global adb_enabled 0' 2>&1");
                            append("[*] USB 调试已关闭（ADB 通道可能断开）\n" + out + "\n");
                            summary.append("USB 调试已关闭；");
                        }
                        if (softReboot) {
                            String out = Shell.exec("su -c 'nohup sh -c \"sleep 2; setprop ctl.restart zygote\" >/dev/null 2>&1 &' 2>&1");
                            append("[*] 越狱后软重启已触发（仅重启 Android 用户空间，临时 Root 保留）\n"
                                    + out + "\n");
                            summary.append("软重启已触发");
                        }
                        addRootRecord(summary.toString());
                    }
                }).start();
            }
        }, 2500L);
    }

    private String uninstallPackage(String pkg) {
        String out = Shell.exec("su -c 'pm uninstall -k --user 0 " + pkg + "' 2>&1");
        String list = Shell.exec("pm list packages");
        boolean installed = false;
        if (list != null) {
            for (String line : list.split("\n")) {
                if (line.trim().equals("package:" + pkg)) { installed = true; break; }
            }
        }
        boolean ok = out.contains("Success") || !installed;
        return pkg + ": " + firstLine(out) + (ok ? "（已卸载）" : "（未卸载，可能受系统保护）");
    }

    private void restoreUninstalledModules() {
        if (!Shell.ready()) {
            setStatus(Shell.isAdb() ? "状态：无线调试未连接" : "状态：Shizuku 未就绪", "#D88F8F");
            showDialog("需要执行通道", "请先完成 Shizuku / 无线调试的检查与授权，再恢复已卸载模块。");
            return;
        }
        new Thread(new Runnable() {
            public void run() {
                String out = Shell.exec("su -c 'cmd package install-existing --user 0 "
                        + "com.hihonor.hiview; "
                        + "cmd package install-existing --user 0 com.hihonor.hiviewpush; "
                        + "cmd package install-existing --user 0 com.hihonor.hiviewtunnel; "
                        + "cmd package install-existing --user 0 com.hihonor.android.chr; "
                        + "cmd package install-existing --user 0 com.hihonor.behaviorauth; "
                        + "cmd package install-existing --user 0 com.hihonor.regservice; "
                        + "cmd package install-existing --user 0 com.hihonor.android.UEInfoCheck; "
                        + "cmd package install-existing --user 0 com.hihonor.android.AutoRegSms; "
                        + "cmd package install-existing --user 0 com.hihonor.securitypluginbase; "
                        + "cmd package install-existing --user 0 com.hihonor.securityserver; "
                        + "pm enable --user 0 com.hihonor.securityserver' 2>&1");
                append("[*] 恢复已卸载模块：\n" + out + "\n");
                addRootRecord("恢复系统模块：" + (out.contains("Failure") ? "部分失败，见日志" : "完成"));
                ui.post(new Runnable() {
                    public void run() {
                        showDialog("恢复已卸载模块", out.trim()
                                + "\n\n已尽量恢复 HiView / CHR 遥测、运营商信息收集、行为认证与杀毒插件；SecurityServer 保持启用。");
                    }
                });
            }
        }).start();
    }

    /** TimerRoot-like post-root verification and manager handoff. */
    private void showPostRootActions() {
        if (!Shell.ready()) {
            setStatus(Shell.isAdb() ? "状态：无线调试未连接" : "状态：Shizuku 未就绪", "#D88F8F");
            showDialog("需要执行通道", "请先完成通道检查与授权，再验证 Root 状态。");
            return;
        }
        new Thread(new Runnable() {
            public void run() {
                final String module = Shell.exec("grep '^kernelsu ' /proc/modules 2>/dev/null");
                final String su = Shell.exec("su -c id 2>&1");
                final String se = Shell.exec("su -c getenforce 2>&1");
                ui.post(new Runnable() {
                    public void run() {
                        boolean rooted = module.contains("kernelsu") && su.contains("uid=0");
                        String message = (rooted ? "✓ 原版 KernelSU 已加载，su 可用。"
                                : "当前未验证到可用的 KernelSU Root。")
                                + "\n\nsu：" + firstLine(su)
                                + "\nSELinux：" + firstLine(se)
                                + "\n\n打开管理器后可处理超级用户授权与模块；此操作不会重新运行漏洞。";
                        AlertDialog.Builder dialog = new AlertDialog.Builder(MainActivity.this)
                                .setTitle("越狱后处理")
                                .setMessage(message)
                                .setNegativeButton("关闭", null);
                        if (selectedManager >= 0 && selectedManager < managers.size()
                                && managers.get(selectedManager).installed) {
                            final String pkg = managers.get(selectedManager).pkg;
                            dialog.setPositiveButton("打开 Root 管理器", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface d, int w) { openManager(pkg); }
                            });
                        }
                        dialog.show();
                    }
                });
            }
        }).start();
    }

    /** SELinux status and explicit user-confirmed mode switch, like TimerRoot's tool. */
    private void showSelinuxStatus() {
        if (!Shell.ready()) {
            showDialog("需要 Root 通道", "请先完成 Shizuku / 无线调试授权。只有当前已有 Root 才能切换 SELinux。");
            return;
        }
        new Thread(new Runnable() {
            public void run() {
                final String current = firstLine(Shell.exec("su -c getenforce 2>&1"));
                ui.post(new Runnable() {
                    public void run() {
                        final boolean permissive = current.contains("Permissive");
                        final boolean enforcing = current.contains("Enforcing");
                        if (!permissive && !enforcing) {
                            showDialog("SELinux 状态", "未能读取状态：\n" + current);
                            return;
                        }
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("SELinux 状态与模式")
                                .setMessage("当前：" + current + "\n\n切换模式只影响当前开机，可能降低系统隔离或改变应用行为。请确认你知道自己在做什么。")
                                .setPositiveButton(permissive ? "恢复 Enforcing" : "设为 Permissive",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface d, int w) {
                                                final String value = permissive ? "1" : "0";
                                                new Thread(new Runnable() {
                                                    public void run() {
                                                        String out = Shell.exec("su -c 'setenforce " + value
                                                                + "; getenforce' 2>&1");
                                                        append("[SELinux] " + out + "\n");
                                                        setStatus("状态：SELinux " + firstLine(out),
                                                                "#D8B36C");
                                                        ui.post(new Runnable() {
                                                            public void run() {
                                                                showDialog("SELinux 已处理", "当前状态：" + firstLine(out));
                                                            }
                                                        });
                                                    }
                                                }).start();
                                            }
                                        })
                                .setNegativeButton("仅查看，不更改", null)
                                .show();
                    }
                });
            }
        }).start();
    }

    private void buildUi() {
        if ("MLY-AN00".equals(Build.MODEL)) {
            buildMagic9Ui();
            return;
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{C_BG_TOP, C_BG}));
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        root.setPadding(p, p, p, p);
        scroll.addView(root);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageButton powerBtn = new ImageButton(this);
        int powerIcon = getResources().getIdentifier("ic_power", "drawable", getPackageName());
        if (powerIcon != 0) powerBtn.setImageResource(powerIcon);
        powerBtn.setColorFilter(C_RED);
        powerBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        powerBtn.setBackground(iconButtonBackground());
        powerBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        powerBtn.setContentDescription(tr("电源菜单", "Power menu"));
        powerBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showPowerMenu();
            }
        });
        topRow.addView(powerBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        View topSpacer = new View(this);
        topRow.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1f));
        Button settingsBtn = makeIconButton("⚙");
        settingsBtn.setContentDescription(tr("设置", "Settings"));
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showSettingsDialog();
            }
        });
        topRow.addView(settingsBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout.LayoutParams topRowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        topRowLp.bottomMargin = dp(10);
        root.addView(topRow, topRowLp);

        TextView eyebrow = new TextView(this);
        eyebrow.setText("HENRYROOT  /  MAGIC9 TEMP ROOT");
        eyebrow.setTextColor(C_ACCENT);
        eyebrow.setTextSize(10);
        eyebrow.setLetterSpacing(0.14f);
        eyebrow.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText("HenryRoot");
        title.setTextColor(C_TEXT);
        title.setTextSize(29);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        title.setPadding(0, dp(4), 0, 0);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText(tr("仅本次开机有效 · 重启后需重新执行",
                "Valid for this boot only · rerun after reboot"));
        sub.setTextColor(C_MUTED);
        sub.setTextSize(12);
        sub.setLetterSpacing(0.02f);
        sub.setPadding(0, dp(4), 0, dp(18));
        root.addView(sub);

        successHero = makeSuccessHero();
        successHero.setVisibility(View.GONE);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14);
        root.addView(successHero, heroLp);

        statusLabel = new TextView(this);
        statusLabel.setText(tr("当前状态", "Current status"));
        statusLabel.setTextColor(C_MUTED);
        statusLabel.setTextSize(10);
        statusLabel.setLetterSpacing(0.1f);
        statusLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        stlp.bottomMargin = dp(6);
        root.addView(statusLabel, stlp);

        status = new TextView(this);
        status.setText(tr("等待操作", "Waiting"));
        status.setTextColor(magic9LightUi() ? timerSecondary() : C_MUTED);
        status.setTextSize(14);
        status.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        status.setPadding(dp(16), dp(14), dp(16), dp(14));
        status.setBackground(rounded(C_ROW, C_STROKE, 18));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = dp(12);
        root.addView(status, slp);

        addQuickRow(root);

        // ---- 漏洞链 ----
        LinearLayout chainCard = addCard(root);
        addSection(chainCard, tr("漏洞链", "Exploit chains"));
        chainList = new LinearLayout(this);
        chainList.setOrientation(LinearLayout.VERTICAL);
        chainCard.addView(chainList);
        chainSupport = new TextView(this);
        chainSupport.setTextColor(C_MUTED);
        chainSupport.setTextSize(11);
        chainSupport.setLineSpacing(0f, 1.25f);
        chainSupport.setPadding(0, dp(4), 0, dp(2));
        chainCard.addView(chainSupport);
        chainTime = new TextView(this);
        chainTime.setTextColor(C_MUTED);
        chainTime.setTextSize(11);
        chainTime.setLineSpacing(0f, 1.25f);
        chainTime.setPadding(0, dp(4), 0, dp(2));
        chainCard.addView(chainTime);
        addNote(chainCard, tr(
                "CVE-2026-53361 / 98260 为实验备用链，在 AAP-AN00 上尚未验证成功，"
                        + "失败可能导致重启，请谨慎。\nUSB 调试模式目前只支持 99491。",
                "CVE-2026-53361 / 98260 are experimental fallback chains and are not yet "
                        + "verified on AAP-AN00. A failure may reboot the phone.\n"
                        + "USB command mode currently supports 99491 only."));

        LinearLayout chcard = addCard(root);
        addSection(chcard, tr("运行通道", "Execution channel"));
        channelSummary = new TextView(this);
        channelSummary.setTextColor(timerPrimary());
        channelSummary.setTextSize(13);
        channelSummary.setTypeface(Typeface.DEFAULT_BOLD);
        channelSummary.setPadding(0, 0, 0, dp(2));
        chcard.addView(channelSummary);
        channelList = new LinearLayout(this);
        channelList.setOrientation(LinearLayout.VERTICAL);
        addCollapseToggle(chcard, channelList, "切换运行通道", "收起运行通道");
        addNote(chcard, tr(
                "Shizuku：启动并授权 Shizuku 后使用。\n"
                        + "无线调试：在开发者选项开启无线调试，首次输入配对码完成配对，然后输入连接端口即可免 Shizuku 运行。\n"
                        + "USB 调试：复制命令到电脑终端运行，由电脑通过 USB ADB 直接完成提权，不需要 Shizuku。",
                "Shizuku: start and authorize Shizuku first.\n"
                        + "Wireless debugging: enable wireless debugging in Developer options, "
                        + "pair with the code, then enter the connect port to run without Shizuku.\n"
                        + "USB debugging: copy the command and run it on the PC over USB ADB; "
                        + "Shizuku is not required."));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        checkBtn = makeButton(tr("1. 检查 Shizuku", "1. Check Shizuku"), C_BTN, C_TEXT);
        permBtn = makeButton(tr("2. 请求授权", "2. Request permission"), C_BTN, C_TEXT);
        LinearLayout.LayoutParams rlp1 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rlp1.rightMargin = dp(8);
        LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(checkBtn, rlp1);
        row.addView(permBtn, rlp2);
        LinearLayout.LayoutParams rowlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rowlp.bottomMargin = dp(8);
        root.addView(row, rowlp);

        runBtn = makeButton(tr("开始提权", "Start root"), C_ACCENT, C_ACCENT_FG);
        runBtn.setTextSize(20);
        runBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        runBtn.setMinHeight(dp(72));
        runBtn.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams runlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        runlp.bottomMargin = dp(14);
        root.addView(runBtn, runlp);

        // ---- 临时 root 管理工具 ----
        LinearLayout mcard = addCard(root);
        addSection(mcard, tr("临时 root 管理工具", "Temporary root manager"));
        managerSummary = new TextView(this);
        managerSummary.setTextColor(C_TEXT);
        managerSummary.setTextSize(12);
        managerSummary.setPadding(0, dp(2), 0, dp(6));
        mcard.addView(managerSummary);
        managerList = new LinearLayout(this);
        managerList.setOrientation(LinearLayout.VERTICAL);
        mcard.addView(managerList);
        addNote(mcard, tr(
                "KernelSU 使用内置原版 v3.3.2 最新官方载荷；KernelSU Next 会在提权时从已安装的 APK 中提取匹配的 ksud 和 LKM。未安装项可点击打开下载页，安装后重新打开 APP 即可选择。切换后从下一次提权开始生效。",
                "KernelSU uses the bundled official v3.3.2 payload; KernelSU Next extracts the "
                        + "ksud and LKM from its installed APK. Tap an uninstalled manager "
                        + "to open its download page; reopen the app after installing. Switching "
                        + "takes effect from the next root run."));

        // ---- 内核载荷 ----
        LinearLayout kcard = addCard(root);
        addSection(kcard, tr("内核载荷", "Kernel payload"));
        String kernel = currentKernel();
        addPair(kcard, tr("设备", "Device"), deviceName(), C_TEXT);
        kernelValue = addPair(kcard, tr("当前内核", "Current kernel"), kernel, C_TEXT);
        vulnValue = addPair(kcard, tr("当前漏洞链", "Selected chain"), "", C_TEXT);
        payloadValue = addPair(kcard, tr("载荷来源", "Payload source"), "", C_TEXT);
        modeValue = addPair(kcard, tr("利用模式", "Exploit mode"), "", C_TEXT);
        addNote(kcard, tr("已验证 2 个 · 上游实验适配 " + (KERNELS.length - 2) + " 个",
                "2 verified · " + (KERNELS.length - 2) + " upstream experimental"));
        addNote(kcard, tr(
                "主链 99491 内置 g142 与 HOneClick 125 家族 16 个内核适配（AAP-125 实机验证）；也支持外置内核适配包；"
                        + "未知新内核可把 125 适配包放到 files/kernels/<uname-r>/（详见文档）。"
                        + "备用链 53361 支持 g142，98260 支持 g142 / g3a7ac / gfde。",
                "Main chain 99491 bundles g142, g890797 (AAP-125) and g52d15df (MLM-125). "
                        + "For a future kernel, drop a 125 pack into files/kernels/<uname-r>/. "
                        + "Fallback chain 53361 supports g142; 98260 supports g142 / g3a7ac / gfde."));
        addNote(kcard, tr("内置载荷在 APK 内；外置适配包目录可通过 Shizuku/ADB 写入应用外部目录。",
                "Embedded payloads ship in the APK; external packs are read from the app external dir."));

        // ---- 清理 ----
        LinearLayout ccard = addCard(root);
        addSection(ccard, tr("临时文件清理", "Temporary file cleanup"));
        addNote(ccard, tr(
                "清理 /data/local/tmp 中由临时 root 产生的文件：99491/53361 工作目录、脚本、载荷缓存，以及 MagicRoot/旧版 Root 工具 等工具残留和启动镜像转储。\n不会删除 /data/adb、KernelSU 管理器数据和个人文件；当前开机的安全标记会保留。",
                "Removes temporary-root files under /data/local/tmp: 99491/53361 work dirs, "
                        + "scripts, payload caches, MagicRoot/旧版 Root 工具 leftovers, and boot "
                        + "image dumps.\n/data/adb, manager data, and personal files are kept; "
                        + "the current-boot safety marker is preserved."));
        cleanBtn = makeButton(tr("清理临时文件", "Clean temporary files"), C_BTN, C_TEXT);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(6);
        ccard.addView(cleanBtn, clp);

        // ---- 日志 ----
        LinearLayout lcard = addCard(root);
        addSection(lcard, tr("运行日志", "Run log"));
        log = new TextView(this);
        log.setTextColor(C_TEXT);
        log.setTextSize(10);
        log.setTypeface(Typeface.MONOSPACE);
        log.setLineSpacing(0f, 1.1f);
        lcard.addView(log);

        setContentView(scroll);
        refreshChainRows();
        refreshChannelRows();
        refreshManagerRows();

        checkBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Shell.isAdb()) showPairMethodDialog();
                else if (Shell.isUsb()) showUsbHelpDialog();
                else check();
            }
        });
        permBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Shell.isAdb()) showConnectMethodDialog();
                else if (Shell.isUsb()) copyUsbCommand(true);
                else reqPerm();
            }
        });
        runBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { run(); }
        });
        cleanBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { confirmCleanup(); }
        });
    }

    private void refreshChainRows() {
        if (chainList == null) return;
        chainList.removeAllViews();
        final String[] keys = {CHAIN_99491, CHAIN_98260, CHAIN_53361};
        final String[] titles = {"CVE-2026-99491", "CVE-2026-98260", "CVE-2026-53361"};
        final String[] subtitles = {
                tr("主链 · 2026-11-19 · g142/g890797 已验证 · 125 家族 16 内核",
                        "Main · 2026-11-19 · g142/g890797 verified · g52d15df upstream"),
                tr("实验备用 · 公开 2026-10-06 · g142/g3a7ac/gfde",
                        "Fallback · published 2026-10-06 · g142/g3a7ac/gfde"),
                tr("实验备用 · 公开 2026-07-04 · 仅 g142",
                        "Fallback · published 2026-07-04 · g142 only")
        };
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            boolean on = key.equals(selectedChain);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(magic9LightUi() ? timerRowBackground(on)
                    : rounded(on ? C_ROW_CURRENT : C_ROW,
                    on ? C_ACCENT_DIM : C_STROKE, 14));
            int p = dp(14);
            row.setPadding(p, p, p, p);

            View dot = new View(this);
            dot.setBackground(dotIndicator(on ? C_ACCENT : C_MUTED));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
            dlp.rightMargin = dp(10);
            row.addView(dot, dlp);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(this);
            title.setText(titles[i]);
            title.setTextColor(timerTextColor(on ? C_ACCENT : C_TEXT));
            title.setTextSize(14);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            col.addView(title);
            TextView sub = new TextView(this);
            sub.setText(subtitles[i]);
            sub.setTextColor(timerTextColor(!CHAIN_99491.equals(key) ? C_WARN : C_MUTED));
            sub.setTextSize(11);
            sub.setPadding(0, dp(2), 0, 0);
            col.addView(sub);
            row.addView(col);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (runBtn != null && !runBtn.isEnabled()) return;
                    selectChain(key);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(6);
            chainList.addView(row, lp);
        }
        refreshChainInfo();
        refreshChainSupport();
        refreshChainTime();
        if (managerList != null) refreshManagerRows();
    }

    private void refreshChainSupport() {
        if (chainSupport == null) return;
        if (CHAIN_53361.equals(selectedChain)) {
            chainSupport.setText(tr("支持机型（CVE-2026-53361）：\n"
                            + "仅 g142 固件：荣耀 WIN（AAP-AN00）、荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00）、"
                            + "荣耀 Magic9（MLY-AN00，仅 g142 版本）\n"
                            + "需 KernelSU 官方管理器；当前尚未在 AAP-AN00 上验证成功",
                    "Supported models (CVE-2026-53361):\n"
                            + "g142 firmware only: Honor WIN (AAP-AN00), Honor MagicPad 3 Pro "
                            + "13.3-inch (YLP-W00), Honor Magic9 (MLY-AN00, g142 only)\n"
                            + "Requires official KernelSU; not yet verified on AAP-AN00"));
        } else if (CHAIN_98260.equals(selectedChain)) {
            chainSupport.setText(tr("支持机型（CVE-2026-98260）：\n"
                            + "已验证：荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00，g142 / g3a7ac / gfde）\n"
                            + "实验适配：荣耀 WIN（AAP-AN00，g142）、荣耀 Magic9（MLY-AN00，g142 / g3a7ac）、"
                            + "荣耀 Magic8 Pro（BKQ-AN10，g3a7ac）、荣耀 WIN RT2（BRT-AN00，g3a7ac）\n"
                            + "需 KernelSU 官方管理器；当前尚未在 AAP-AN00 上验证成功",
                    "Supported models (CVE-2026-98260):\n"
                            + "Verified: Honor MagicPad 3 Pro 13.3-inch (YLP-W00, "
                            + "g142 / g3a7ac / gfde)\n"
                            + "Experimental: Honor WIN (AAP-AN00, g142), Honor Magic9 "
                            + "(MLY-AN00, g142 / g3a7ac), Honor Magic8 Pro (BKQ-AN10, g3a7ac), "
                            + "Honor WIN RT2 (BRT-AN00, g3a7ac)\n"
                            + "Requires official KernelSU; not yet verified on AAP-AN00"));
        } else {
            chainSupport.setText(tr("支持机型（CVE-2026-99491）：\n"
                            + "已验证：荣耀 WIN（AAP-AN00）、荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00）、"
                            + "荣耀 Magic9（MLY-AN00，g890797）\n"
                            + "上游适配：荣耀 Magic9 超能版 / Magic9（MLM-125，g52d15df）\n"
                            + "外置适配包：任意新内核放入 files/kernels/<uname-r>/ 即可走 125 链\n"
                            + "实验适配：荣耀 Magic9 Pro Max、荣耀 Magic8 Pro Air、"
                            + "荣耀 Magic8 Pro、荣耀 WIN RT、荣耀 WIN RT2、荣耀 GT、荣耀 X70",
                    "Supported models (CVE-2026-99491):\n"
                            + "Verified: Honor WIN (AAP-AN00), Honor MagicPad 3 Pro 13.3-inch "
                            + "(YLP-W00), Honor Magic9 (MLY-AN00, g890797)\n"
                            + "Upstream: Honor Magic9 Super Edition / Magic9 (MLM-125, g52d15df)\n"
                            + "External pack: drop a 125 pack into files/kernels/<uname-r>/\n"
                            + "Experimental: Honor Magic9 Pro Max, "
                            + "Honor Magic8 Pro Air, Honor Magic8 Pro, Honor WIN RT, "
                            + "Honor WIN RT2, Honor GT, Honor X70"));
        }
    }

    private static String cveIdForChain(String chain) {
        if (CHAIN_98260.equals(chain)) return "CVE-2026-98260";
        if (CHAIN_53361.equals(chain)) return "CVE-2026-53361";
        return "CVE-2026-99491";
    }

    private static String cveDateForChain(String chain) {
        if (CHAIN_98260.equals(chain)) return CVE_DATE_98260;
        if (CHAIN_53361.equals(chain)) return CVE_DATE_53361;
        return CVE_DATE_99491;
    }

    private static long dayDiff(String fromDate, String toDate) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setLenient(false);
            Date a = f.parse(fromDate);
            Date b = f.parse(toDate);
            return Math.round((b.getTime() - a.getTime()) / 86400000.0);
        } catch (Throwable t) {
            return Long.MIN_VALUE;
        }
    }

    private void refreshChainTime() {
        if (chainTime == null) return;
        String patch = Build.VERSION.SECURITY_PATCH;
        if (patch == null || patch.isEmpty()) patch = "未知";
        String buildDate = "未知";
        try {
            buildDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(Build.TIME));
        } catch (Throwable ignored) {}
        String cve = cveIdForChain(selectedChain);
        String cveDate = cveDateForChain(selectedChain);
        long patchDiff = dayDiff(cveDate, patch);
        long buildDiff = dayDiff(cveDate, buildDate);
        if (englishUi) {
            StringBuilder en = new StringBuilder();
            en.append("Age reference (date-only estimate; verify on the device)\n");
            en.append("Security patch ").append(patch)
                    .append(" · system build ").append(buildDate).append("\n");
            en.append(cve).append(" published ").append(cveDate);
            if (patchDiff != Long.MIN_VALUE) {
                en.append("\nSecurity patch is ").append(Math.abs(patchDiff))
                        .append(" days ").append(patchDiff >= 0 ? "after" : "before")
                        .append(" publication");
                if (buildDiff != Long.MIN_VALUE) {
                    en.append("; system build is ").append(Math.abs(buildDiff))
                            .append(" days ").append(buildDiff >= 0 ? "after" : "before")
                            .append(" publication");
                }
                if (buildDiff != Long.MIN_VALUE) {
                    en.append("\nRough estimate: ");
                    if (patchDiff < 0 && buildDiff < 0) {
                        en.append("possibly unpatched");
                    } else if (patchDiff > 0 && buildDiff > 0) {
                        en.append("possibly patched, verify on device");
                    } else if (patchDiff == 0 || buildDiff == 0) {
                        en.append("dates are close, verify on device");
                    } else {
                        en.append("date signals disagree, verify on device");
                    }
                }
            } else {
                en.append("\nSecurity patch date unknown; cannot estimate");
            }
            chainTime.setText(en.toString());
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("时效性参考（仅按日期粗略判断，最终以实机验证为准）\n");
        sb.append("本机安全补丁 ").append(patch)
                .append(" · 系统构建 ").append(buildDate).append("\n");
        sb.append(cve).append(" 公开 ").append(cveDate);
        if (patchDiff != Long.MIN_VALUE) {
            sb.append("\n安全补丁").append(patchDiff >= 0 ? "晚于" : "早于")
                    .append("公开 ").append(Math.abs(patchDiff)).append(" 天");
            if (buildDiff != Long.MIN_VALUE) {
                sb.append("；系统构建").append(buildDiff >= 0 ? "晚于" : "早于")
                        .append("公开 ").append(Math.abs(buildDiff)).append(" 天");
            }
            if (buildDiff != Long.MIN_VALUE) {
                sb.append("\n粗略参考：");
                if (patchDiff < 0 && buildDiff < 0) {
                    sb.append("可能尚未修复");
                } else if (patchDiff > 0 && buildDiff > 0) {
                    sb.append("可能已修复，但仍需实测");
                } else if (patchDiff == 0 || buildDiff == 0) {
                    sb.append("日期接近，需实测");
                } else {
                    sb.append("日期判断不一致，需实测");
                }
            }
        } else {
            sb.append("\n安全补丁日期未知，无法按日期判断");
        }
        chainTime.setText(sb.toString());
    }

    private void refreshChainInfo() {
        String kernel = currentKernel();
        boolean matched = supportsKernel(selectedChain, kernel);
        if (chainSummary != null) {
            String cve = cveIdForChain(selectedChain);
            String kind = CHAIN_99491.equals(selectedChain)
                    ? tr("主链 · g142/g890797 已验证 · 125 家族 16 内核", "Main · g142/g890797 verified · 16 embedded 125 kernels")
                    : tr("实验备用链", "Experimental fallback");
            chainSummary.setText("当前：" + cve + " · " + kind + (matched ? "" : tr(" · 内核不匹配", " · kernel mismatch")));
        }
        if (kernelValue != null) {
            kernelValue.setTextColor(timerTextColor(matched ? C_ACCENT : C_RED));
        }
        if (vulnValue != null) {
            if (CHAIN_53361.equals(selectedChain)) {
                vulnValue.setText(matched
                        ? tr("CVE-2026-53361（实验备用）", "CVE-2026-53361 (experimental fallback)")
                        : tr("当前内核未匹配 53361 支持的 g142",
                                "Current kernel is not g142 supported by 53361"));
                vulnValue.setTextColor(timerTextColor(matched ? C_WARN : C_RED));
            } else if (CHAIN_98260.equals(selectedChain)) {
                vulnValue.setText(matched
                        ? tr("CVE-2026-98260（实验备用）", "CVE-2026-98260 (experimental fallback)")
                        : tr("当前内核未匹配 98260 支持的版本",
                                "Current kernel is not supported by 98260"));
                vulnValue.setTextColor(timerTextColor(matched ? C_WARN : C_RED));
            } else {
                vulnValue.setText(matched
                        ? tr("CVE-2026-99491（KASLR 辅助 CVE-2026-98499）",
                                "CVE-2026-99491 (KASLR assist CVE-2026-98499)")
                        : tr("未匹配内置载荷", "No matching bundled payload"));
                vulnValue.setTextColor(timerTextColor(matched ? C_ACCENT : C_RED));
            }
        }
        if (modeValue != null) {
            if (CHAIN_53361.equals(selectedChain)) {
                modeValue.setText(tr("AF_UNIX GC → cred → LKM（实验）",
                        "AF_UNIX GC → cred → LKM (experimental)"));
                modeValue.setTextColor(timerTextColor(C_WARN));
            } else if (CHAIN_98260.equals(selectedChain)) {
                modeValue.setText(tr("timerqueue UAF → cred → LKM（实验）",
                        "timerqueue UAF → cred → LKM (experimental)"));
                modeValue.setTextColor(timerTextColor(C_WARN));
            } else {
                modeValue.setText(tr("real_cred（已验证）", "real_cred (verified)"));
                modeValue.setTextColor(timerTextColor(C_TEXT));
            }
        }
    }

    private static boolean supportsKernel(String chain, String kernel) {
        if (CHAIN_53361.equals(chain)) return REL.equals(kernel);
        if (CHAIN_99491.equals(chain)) {
            return REL.equals(kernel) || is125Kernel(kernel);
        }
        if (CHAIN_98260.equals(chain)) {
            for (String k : KERNELS_98260) {
                if (k.equals(kernel)) return true;
            }
            return false;
        }
        return false;
    }

    private void selectChain(final String key) {
        if (CHAIN_53361.equals(key)) {
            new AlertDialog.Builder(this)
                    .setTitle("启用 CVE-2026-53361 备用链")
                    .setMessage("这是一条实验备用链，当前仅支持 g142 内核 + KernelSU 官方管理器。\n\n"
                            + "该链此前在 AAP-AN00 上尚未验证成功，可能引起内核 panic 或重启；"
                            + "失败后必须完整重启手机。\n\n"
                            + "USB 调试模式目前仍只支持 CVE-2026-99491。\n\n"
                            + "确认启用？")
                    .setPositiveButton("启用", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            applyChain(key);
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
            return;
        }
        if (CHAIN_98260.equals(key)) {
            new AlertDialog.Builder(this)
                    .setTitle("启用 CVE-2026-98260 备用链")
                    .setMessage("这是一条实验备用链，当前支持 g142 / g3a7ac / gfde 内核 + "
                            + "KernelSU 官方管理器。\n\n"
                            + "公开验证只确认了 MagicPad 3 Pro 13.3（YLP-W00）；其他同内核机型"
                            + "尚未实机验证，可能失败、触发 panic 或重启。\n\n"
                            + "USB 调试模式目前仍只支持 CVE-2026-99491。\n\n"
                            + "确认启用？")
                    .setPositiveButton("启用", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            applyChain(key);
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
            return;
        }
        applyChain(key);
    }

    private void applyChain(String key) {
        if (!CHAIN_99491.equals(key) && !CHAIN_53361.equals(key)
                && !CHAIN_98260.equals(key)) return;
        selectedChain = key;
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("chain", key).apply();
        refreshChainRows();
        if (CHAIN_53361.equals(key)) {
            setStatus("状态：CVE-2026-53361 备用链已启用（实验）", "#D8B36C");
            append("[*] 漏洞链: CVE-2026-53361（实验备用）\n");
        } else if (CHAIN_98260.equals(key)) {
            setStatus("状态：CVE-2026-98260 备用链已启用（实验）", "#D8B36C");
            append("[*] 漏洞链: CVE-2026-98260（实验备用）\n");
        } else {
            setStatus("状态：CVE-2026-99491 主链已启用", "#A8D5BA");
            append("[*] 漏洞链: CVE-2026-99491\n");
        }
    }

    private void refreshManagerRows() {
        if (managerList == null) return;
        managerList.removeAllViews();

        ManagerInfo sel = null;
        if (selectedManager >= 0 && selectedManager < managers.size()
                && managers.get(selectedManager).installed) {
            sel = managers.get(selectedManager);
        }
        if (sel == null) {
            for (int i = 0; i < managers.size(); i++) {
                if (managers.get(i).installed) {
                    selectedManager = i;
                    sel = managers.get(i);
                    break;
                }
            }
        }
        if (managerSummary != null) {
            managerSummary.setText(sel == null
                    ? tr("当前选择：无（请先安装兼容管理器）",
                            "Selected: none (install a compatible manager)")
                    : tr("当前选择：", "Selected: ") + sel.name + "  " + sel.version);
        }

        for (int i = 0; i < managers.size(); i++) {
            final int idx = i;
            final ManagerInfo m = managers.get(i);
            boolean on = sel != null && i == selectedManager;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setBackground(magic9LightUi() ? timerRowBackground(on)
                    : rounded(on ? C_ROW_CURRENT : C_ROW,
                    on ? C_ACCENT_DIM : C_STROKE));
            int p = dp(10);
            row.setPadding(p, p, p, p);

            TextView t = new TextView(this);
            t.setText((on ? "● " : (m.installed ? "○ " : "↓ ")) + m.name + "  "
                    + (m.installed ? m.version
                    : tr("未安装 · 点击下载", "not installed · tap to download"))
                    + "\n   " + m.pkg);
            t.setTextColor(timerTextColor(on ? C_ACCENT : (m.installed ? C_TEXT : C_WARN)));
            t.setTextSize(12);
            t.setTypeface(Typeface.MONOSPACE);
            t.setLineSpacing(0f, 1.15f);
            row.addView(t);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (!m.installed) {
                        showDownloadDialog(m);
                        return;
                    }
                    if (!runBtn.isEnabled()) return;
                    selectedManager = idx;
                    getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                            .putString("manager", m.pkg).apply();
                    refreshManagerRows();
                    append("[*] 已选择管理器: " + m.name + " (" + m.pkg + ")\n");
                }
            });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(6);
            managerList.addView(row, lp);
        }

        if (payloadValue != null) {
            if (sel == null) {
                payloadValue.setText(tr("未检测到已安装的管理器",
                        "No installed root manager detected"));
                payloadValue.setTextColor(timerTextColor(C_RED));
            } else if (!CHAIN_99491.equals(selectedChain)) {
                if (KERNELSU_PKG.equals(sel.pkg)) {
                    payloadValue.setText(CHAIN_98260.equals(selectedChain)
                            ? tr("CVE-2026-98260 内嵌 harness + KernelSU LKM",
                            "CVE-2026-98260 embedded harness + KernelSU LKM")
                            : tr("CVE-2026-53361 内嵌 harness（g142）+ KernelSU LKM",
                            "CVE-2026-53361 embedded harness (g142) + KernelSU LKM"));
                    payloadValue.setTextColor(timerTextColor(C_WARN));
                } else {
                    payloadValue.setText(tr("备用链仅支持 KernelSU 官方管理器",
                            "Fallback chains require official KernelSU"));
                    payloadValue.setTextColor(timerTextColor(C_RED));
                }
            } else if (KERNELSU_PKG.equals(sel.pkg)) {
                payloadValue.setText(tr("KernelSU v3.3.2 LKM（32767，内置最新官方载荷）",
                        "KernelSU v3.3.2 LKM (32767, latest bundled official payload)"));
                payloadValue.setTextColor(timerTextColor(C_TEXT));
            } else {
                payloadValue.setText(tr("运行时从 " + sel.name + " APK 提取 ksud + LKM",
                        "Extract ksud + LKM from the " + sel.name + " APK at run time"));
                payloadValue.setTextColor(timerTextColor(C_TEXT));
            }
        }
    }

    private void refreshChannelRows() {
        if (channelList == null) return;
        channelList.removeAllViews();
        final String[] names = {
                "Shizuku",
                tr("无线调试（免 Shizuku）", "Wireless debugging (no Shizuku)"),
                tr("USB 调试（电脑命令）", "USB debugging (PC command)")
        };
        final int[] modes = {Shell.MODE_SHIZUKU, Shell.MODE_ADB, Shell.MODE_USB};
        for (int i = 0; i < modes.length; i++) {
            final int idx = i;
            boolean on = Shell.getMode() == modes[i];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(magic9LightUi() ? timerRowBackground(on)
                    : rounded(on ? C_ROW_CURRENT : C_ROW,
                    on ? C_ACCENT_DIM : C_STROKE, 14));
            int p = dp(14);
            row.setPadding(p, p, p, p);

            View dot = new View(this);
            dot.setBackground(dotIndicator(on ? C_ACCENT : C_MUTED));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
            dlp.rightMargin = dp(10);
            row.addView(dot, dlp);

            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setTextColor(timerTextColor(on ? C_ACCENT : C_TEXT));
            t.setTextSize(14);
            t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            row.addView(t);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (!runBtn.isEnabled()) return;
                    int mode = modes[idx];
                    if (mode != Shell.MODE_ADB) {
                        stopPairDiscovery();
                        stopConnectDiscovery();
                        PairNotifier.cancelPairing(MainActivity.this);
                    }
                    Shell.setMode(mode);
                    getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                            .putInt("channel", mode).apply();
                    refreshChannelRows();
                    append("[*] 运行通道: " + names[idx] + "\n");
                    if (mode == Shell.MODE_ADB) {
                        if (LocalAdb.isConnected()) {
                            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                        } else {
                            setStatus("状态：无线调试未连接，请先配对/连接", "#D8B36C");
                        }
                    } else if (mode == Shell.MODE_USB) {
                        setStatus("状态：USB 调试：复制电脑命令并在电脑终端运行", "#D8B36C");
                    } else {
                        setStatus("状态：已切换到 Shizuku 通道，请检查/授权", "#D8B36C");
                    }
                }
            });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(6);
            channelList.addView(row, lp);
        }
        if (channelSummary != null) {
            int m = Shell.getMode();
            String cur = m == Shell.MODE_ADB ? tr("无线调试", "Wireless debugging")
                    : (m == Shell.MODE_USB ? tr("USB 调试（电脑命令）", "USB debugging (PC command)")
                    : "Shizuku");
            channelSummary.setText(tr("当前通道：", "Channel: ") + cur);
        }
        updateChannelButtons();
    }

    private void updateChannelButtons() {
        if (checkBtn == null || permBtn == null) return;
        if (Shell.isAdb()) {
            checkBtn.setText(tr("1. 配对无线调试", "1. Pair wireless debugging"));
            permBtn.setText(tr("2. 连接无线调试", "2. Connect wireless debugging"));
            if (runBtn != null) runBtn.setText(tr("开始提权", "Start root"));
        } else if (Shell.isUsb()) {
            checkBtn.setText(tr("1. USB 调试说明", "1. USB debugging help"));
            permBtn.setText(tr("2. 复制 Windows 命令", "2. Copy Windows command"));
            if (runBtn != null) runBtn.setText(tr("复制 Linux/macOS 命令", "Copy Linux/macOS command"));
        } else {
            checkBtn.setText(tr("1. 检查 Shizuku", "1. Check Shizuku"));
            permBtn.setText(tr("2. 请求授权", "2. Request permission"));
            if (runBtn != null) runBtn.setText(tr("开始提权", "Start root"));
        }
        if (runBtn != null) {
            if (preferredChainForKernel(targetKernelRelease) == null) {
                runBtn.setText(tr("该版本无内置载荷", "No bundled payload for this version"));
            } else if (!targetKernelRelease.equals(currentKernel())) {
                runBtn.setText(tr("所选内核与当前不一致", "Selected kernel mismatch"));
            }
        }
    }

    private EditText addDialogField(LinearLayout box, String label, String value,
                                    String hint, int inputType) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(C_MUTED);
        tv.setTextSize(11);
        tv.setPadding(0, dp(8), 0, dp(2));
        box.addView(tv);
        EditText et = new EditText(this);
        et.setText(value);
        et.setHint(hint);
        et.setInputType(inputType);
        et.setTextColor(C_TEXT);
        et.setHintTextColor(C_MUTED);
        et.setTextSize(14);
        box.addView(et);
        return et;
    }

    private void showPairDialog() {
        final SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        box.setPadding(p, p, p, p);
        TextView msg = new TextView(this);
        msg.setText("先在系统设置 → 开发者选项 → 无线调试 →「使用配对码配对设备」，"
                + "把弹窗中的 IP、配对端口和 6 位配对码填入。\n"
                + "配对完成后，连接端口在无线调试主页，再点「2. 连接无线调试」。");
        msg.setTextColor(C_MUTED);
        msg.setTextSize(12);
        msg.setLineSpacing(0f, 1.15f);
        box.addView(msg);
        final EditText host = addDialogField(box, "IP 地址 / 主机",
                sp.getString("adb_host", "127.0.0.1"),
                "例如 192.168.1.20 或 127.0.0.1",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        final EditText port = addDialogField(box, "配对端口",
                "", "配对弹窗显示的端口",
                InputType.TYPE_CLASS_NUMBER);
        final EditText code = addDialogField(box, "6 位配对码", "", "配对码",
                InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
                .setTitle("配对无线调试")
                .setView(box)
                .setPositiveButton("配对", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        final String h = host.getText().toString().trim();
                        final String ps = port.getText().toString().trim();
                        final String c = code.getText().toString().trim();
                        int pt;
                        try { pt = Integer.parseInt(ps); } catch (Throwable t) { pt = -1; }
                        final int pairPort = pt;
                        if (h.isEmpty() || pt <= 0 || pt > 65535 || c.length() != 6) {
                            showDialog("输入不完整", "请检查 IP/主机、配对端口和 6 位配对码。");
                            return;
                        }
                        sp.edit().putString("adb_host", h)
                                .putString("adb_pair_port", ps).apply();
                        setStatus("状态：正在配对无线调试…", "#D8B36C");
                        append("[*] 正在配对无线调试 " + h + ":" + pt + "…\n");
                        new Thread(new Runnable() {
                            public void run() {
                                try {
                                    boolean ok = LocalAdb.pair(h, pairPort, c);
                                    if (ok) {
                                        sp.edit().putBoolean("pair_result_ok", true)
                                                .putString("pair_result_error", "")
                                                .putLong("pair_result_time",
                                                        System.currentTimeMillis()).apply();
                                        append("[*] 无线调试配对成功，正在自动查找连接端口…\n");
                                        setStatus("状态：配对成功，正在自动查找连接端口…", "#D8B36C");
                                        ui.post(new Runnable() {
                                            public void run() {
                                                maybeAutoConnectAfterPair();
                                            }
                                        });
                                    } else {
                                        sp.edit().putBoolean("pair_result_ok", false)
                                                .putString("pair_result_error", "ADB 未接受配对")
                                                .putLong("pair_result_time",
                                                        System.currentTimeMillis()).apply();
                                        append("[-] 无线调试配对失败\n");
                                        setStatus("状态：配对失败", "#D88F8F");
                                    }
                                } catch (Throwable t) {
                                    sp.edit().putBoolean("pair_result_ok", false)
                                            .putString("pair_result_error", t.toString())
                                            .putLong("pair_result_time",
                                                    System.currentTimeMillis()).apply();
                                    append("[-] 配对异常: " + t + "\n");
                                    setStatus("状态：配对失败，请查看日志", "#D88F8F");
                                }
                            }
                        }).start();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private String pcManagerToken() {
        if (selectedManager >= 0 && selectedManager < managers.size()) {
            String pkg = managers.get(selectedManager).pkg;
            if (KERNELSU_PKG.equals(pkg)) return "kernelsu";
            if ("com.rifsxd.ksunext".equals(pkg)) return "ksunext";
        }
        return "kernelsu";
    }

    private String appVersionLabel() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return "v" + pi.versionName + "（" + pi.getLongVersionCode() + "）";
        } catch (Throwable t) {
            return "未知";
        }
    }

    private String appUpdateDate() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(pi.lastUpdateTime));
        } catch (Throwable t) {
            return "未知";
        }
    }

    private void showSettingsDialog() {
        final Dialog[] holder = new Dialog[1];
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.parseColor("#B8000000"));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBackground());
        card.setPadding(0, dp(18), 0, 0);
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {}
        });

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        int hp = dp(20);
        header.setPadding(hp, 0, dp(14), dp(8));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView kicker = new TextView(this);
        kicker.setText("HONOR TEMPROOT");
        kicker.setTextColor(C_ACCENT);
        kicker.setTextSize(9);
        kicker.setLetterSpacing(0.14f);
        kicker.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(kicker);
        TextView title = new TextView(this);
        title.setText(tr("设置", "Settings"));
        title.setTextColor(C_TEXT);
        title.setTextSize(26);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        title.setPadding(0, dp(2), 0, 0);
        titleCol.addView(title);
        header.addView(titleCol);

        final Button close = makeIconButton("×");
        close.setTextSize(22);
        close.setContentDescription(tr("关闭", "Close"));
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(dp(38), dp(38)));
        card.addView(header);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        content.setPadding(cp, dp(4), cp, dp(12));
        sc.addView(content);

        addSettingsSection(content, tr("外观", "GENERAL"));
        addSettingsRow(content, tr("语言", "Language"),
                tr("切换界面语言", "Switch the interface language"),
                englishUi ? "English" : "简体中文",
                new View.OnClickListener() {
                    public void onClick(View v) { showLanguageDialog(); }
                });
        addSettingsRow(content, tr("主题", "Theme"),
                tr("深色 / 浅色", "Dark / Light"),
                lightTheme ? tr("浅色", "Light") : tr("深色", "Dark"),
                new View.OnClickListener() {
                    public void onClick(View v) { showThemeDialog(); }
                });

        addSettingsSection(content, tr("工具", "TOOLS"));
        addSettingsRow(content, tr("运行软件下载", "Runtime tools download"),
                tr("Shizuku、Shizuku-Next 与 KernelSU 系管理器",
                        "Shizuku, Shizuku-Next, and KernelSU-family managers"),
                null,
                new View.OnClickListener() {
                    public void onClick(View v) { showRuntimeDownloadsDialog(); }
                });
        settingsLogPath = addSettingsRow(content, tr("日志保存位置", "Log save location"),
                logPathSummary(), tr("更改", "Change"),
                new View.OnClickListener() {
                    public void onClick(View v) { showLogLocationDialog(); }
                });
        addSettingsRow(content, tr("发送日志", "Share logs"),
                tr("分享当前运行日志文本", "Share the current log text"),
                null,
                new View.OnClickListener() {
                    public void onClick(View v) { shareLogs(); }
                });
        addSettingsRow(content, tr("清除缓存", "Clear cache"),
                tr("清理缓存与已解压载荷，保留日志",
                        "Clear cache and extracted payloads; keep logs"),
                null,
                new View.OnClickListener() {
                    public void onClick(View v) { confirmClearCache(); }
                });

        addSettingsSection(content, tr("关于", "ABOUT"));
        addSettingsRow(content, tr("关于本软件", "About this app"),
                tr("检查更新与 GitHub 项目", "Updates and the GitHub repository"),
                appVersionLabel(),
                new View.OnClickListener() {
                    public void onClick(View v) { showAboutDialog(); }
                });

        card.addView(sc, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        View footerLine = new View(this);
        footerLine.setBackgroundColor(C_STROKE);
        card.addView(footerLine, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(hp, dp(10), dp(18), dp(10));
        TextView footerHint = new TextView(this);
        footerHint.setText(tr("仅本次开机有效", "Valid for this boot only"));
        footerHint.setTextColor(C_MUTED);
        footerHint.setTextSize(10);
        footer.addView(footerHint, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView footerClose = new TextView(this);
        footerClose.setText(tr("关闭", "Close"));
        footerClose.setTextColor(C_ACCENT);
        footerClose.setTextSize(12);
        footerClose.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        footerClose.setPadding(dp(12), dp(8), dp(4), dp(8));
        footerClose.setClickable(true);
        footerClose.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        footer.addView(footerClose);
        card.addView(footer);

        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int cardW = screenW - dp(32);
        int cardH = (int) (screenH * 0.80f);
        overlay.addView(card, new FrameLayout.LayoutParams(cardW, cardH, Gravity.CENTER));
        overlay.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });

        dialog.setContentView(overlay);
        holder[0] = dialog;
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
    }

    private void addSettingsSection(LinearLayout parent, String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(this);
        bar.setBackground(rounded(C_ACCENT, 0, 2));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(12), dp(2));
        blp.rightMargin = dp(8);
        row.addView(bar, blp);
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(C_MUTED);
        text.setTextSize(10);
        text.setLetterSpacing(0.1f);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(8);
        parent.addView(row, lp);
    }

    private TextView addSettingsRow(LinearLayout parent, String title, String subtitle,
                                    String trailing, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(settingsRowBackground());
        int p = dp(12);
        row.setPadding(p, p, dp(10), p);
        row.setClickable(true);
        row.setFocusable(true);

        View dot = new View(this);
        dot.setBackground(dotIndicator(C_ACCENT));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(6), dp(6));
        dlp.rightMargin = dp(11);
        row.addView(dot, dlp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(C_TEXT);
        titleView.setTextSize(14);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        col.addView(titleView);
        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(C_MUTED);
        subtitleView.setTextSize(10);
        subtitleView.setLineSpacing(0f, 1.15f);
        subtitleView.setPadding(0, dp(3), 0, 0);
        col.addView(subtitleView);
        row.addView(col);

        if (trailing != null && !trailing.isEmpty()) {
            TextView value = new TextView(this);
            value.setText(trailing);
            value.setTextColor(C_MUTED);
            value.setTextSize(11);
            value.setPadding(dp(8), 0, dp(4), 0);
            row.addView(value);
        }
        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextColor(C_MUTED);
        arrow.setTextSize(20);
        arrow.setPadding(0, 0, 0, 0);
        row.addView(arrow);

        row.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        parent.addView(row, lp);
        return subtitleView;
    }

    private Drawable settingsRowBackground() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                rounded(C_ROW_CURRENT, C_ACCENT_DIM, 16));
        states.addState(new int[0], rounded(C_ROW, 0, 16));
        return states;
    }

    private void addSettingsButton(LinearLayout box, String label, View.OnClickListener click) {
        Button b = makeButton(label, C_BTN, C_TEXT);
        box.addView(b, dialogButtonParams());
        b.setOnClickListener(click);
    }

    private void showLanguageDialog() {
        final String[] items = {"简体中文", "English"};
        new AlertDialog.Builder(this)
                .setTitle(tr("语言", "Language"))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("ui_english", which == 1).apply();
                        recreate();
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private void showThemeDialog() {
        final String[] items = {tr("深色", "Dark"), tr("浅色", "Light")};
        new AlertDialog.Builder(this)
                .setTitle(tr("主题", "Theme"))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("ui_light", which == 1).apply();
                        recreate();
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private String logLocation() {
        return getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("log_location", "app");
    }

    private String currentLogLocationPath() {
        if ("download".equals(logLocation())) {
            return "/sdcard/Download/DSH-Go/logs";
        }
        if ("custom".equals(logLocation())) {
            Uri uri = logTreeUri();
            if (uri != null) return treeUriToPath(uri);
            return tr("未选择文件夹", "No folder selected");
        }
        return appLogDir().getAbsolutePath();
    }

    private Uri logTreeUri() {
        String value = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("log_tree_uri", "");
        if (value == null || value.isEmpty()) return null;
        try {
            return Uri.parse(value);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String treeUriToPath(Uri treeUri) {
        try {
            String id = DocumentsContract.getTreeDocumentId(treeUri);
            if (id.startsWith("primary:")) {
                return "/storage/emulated/0/" + id.substring("primary:".length());
            }
            if (id.startsWith("raw:")) return id.substring("raw:".length());
            return id;
        } catch (Throwable t) {
            return treeUri.toString();
        }
    }

    private void chooseLogDirectory() {
        try {
            Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            startActivityForResult(picker, REQ_LOG_DIR);
        } catch (Throwable t) {
            showDialog(tr("无法打开目录选择器", "Cannot open folder picker"),
                    String.valueOf(t));
        }
    }

    private void updateSettingsLogPath() {
        if (settingsLogPath != null) {
            settingsLogPath.setText(logPathSummary());
        }
    }

    private String logPathSummary() {
        return currentLogLocationPath()
                + "\n" + tr("点击更改保存位置", "Tap to change the location");
    }

    private File appLogDir() {
        File base = getExternalFilesDir(null);
        return new File(base == null ? getFilesDir() : base, "logs");
    }

    private String logFileName() {
        return "honortemproot-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                + ".txt";
    }

    private String logSnapshot() {
        return "HenryRoot " + appVersionLabel() + "\n"
                + "Device: " + deviceName() + "\n"
                + "Kernel: " + currentKernel() + "\n"
                + "--------------------------------\n"
                + (buf.length() == 0 ? tr("暂无日志", "(no logs)") : buf.toString());
    }

    private void shareLogs() {
        String text = logSnapshot();
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "HenryRoot " + appVersionLabel());
        send.putExtra(Intent.EXTRA_TEXT, text);
        try {
            startActivity(Intent.createChooser(send, tr("发送日志", "Share logs")));
        } catch (Throwable t) {
            showDialog(tr("发送失败", "Share failed"), String.valueOf(t));
        }
    }

    private boolean saveLogFile(String location) {
        String text = logSnapshot();
        String name = logFileName();
        try {
            if ("download".equals(location)) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/DSH-Go/logs");
                Uri uri = getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new IllegalStateException("MediaStore insert failed");
                OutputStream out = getContentResolver().openOutputStream(uri);
                if (out == null) throw new IllegalStateException("openOutputStream failed");
                try {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                } finally {
                    out.close();
                }
                Toast.makeText(this, tr("日志已保存到 DSH-Go/logs", "Log saved to DSH-Go/logs"),
                        Toast.LENGTH_LONG).show();
            } else if ("custom".equals(location)) {
                Uri tree = logTreeUri();
                if (tree == null) {
                    throw new IllegalStateException(tr(
                            "还没有选择自定义目录", "No custom folder selected"));
                }
                Uri parent = DocumentsContract.buildDocumentUriUsingTree(
                        tree, DocumentsContract.getTreeDocumentId(tree));
                Uri document = DocumentsContract.createDocument(
                        getContentResolver(), parent, "text/plain", name);
                if (document == null) {
                    throw new IllegalStateException("DocumentsContract.createDocument failed");
                }
                OutputStream out = getContentResolver().openOutputStream(document, "w");
                if (out == null) {
                    throw new IllegalStateException("openOutputStream failed");
                }
                try {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                } finally {
                    out.close();
                }
                Toast.makeText(this, tr("日志已保存：", "Log saved: ")
                                + currentLogLocationPath(),
                        Toast.LENGTH_LONG).show();
            } else {
                File dir = appLogDir();
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IllegalStateException("mkdir " + dir);
                }
                File file = new File(dir, name);
                FileOutputStream out = new FileOutputStream(file);
                try {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                } finally {
                    out.close();
                }
                Toast.makeText(this, tr("日志已保存：", "Log saved: ") + file.getAbsolutePath(),
                        Toast.LENGTH_LONG).show();
            }
            return true;
        } catch (Throwable t) {
            showDialog(tr("保存日志失败", "Failed to save log"), String.valueOf(t));
            return false;
        }
    }

    private void showLogLocationDialog() {
        final String loc = logLocation();
        final AlertDialog[] holder = new AlertDialog[1];
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(18);
        box.setPadding(p, p, p, p);

        TextView current = new TextView(this);
        current.setText(tr("当前路径：", "Current path: ") + currentLogLocationPath());
        current.setTextColor(C_MUTED);
        current.setTextSize(10);
        current.setTypeface(Typeface.MONOSPACE);
        current.setLineSpacing(0f, 1.2f);
        current.setPadding(0, 0, 0, dp(10));
        box.addView(current);

        addLogLocationRow(box, tr("应用日志目录", "App log directory"),
                appLogDir().getAbsolutePath(), "app".equals(loc),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putString("log_location", "app").apply();
                        if (holder[0] != null) holder[0].dismiss();
                        updateSettingsLogPath();
                        saveLogFile("app");
                    }
                });
        addLogLocationRow(box, tr("DSH-Go 日志目录", "DSH-Go log directory"),
                "/sdcard/Download/DSH-Go/logs", "download".equals(loc),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putString("log_location", "download").apply();
                        if (holder[0] != null) holder[0].dismiss();
                        updateSettingsLogPath();
                        saveLogFile("download");
                    }
                });
        if (logTreeUri() != null) {
            addLogLocationRow(box, tr("自定义目录", "Custom directory"),
                    treeUriToPath(logTreeUri()), "custom".equals(loc),
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                    .putString("log_location", "custom").apply();
                            if (holder[0] != null) holder[0].dismiss();
                            updateSettingsLogPath();
                            saveLogFile("custom");
                        }
                    });
        }
        addLogLocationRow(box, tr("＋ 选择其他位置…", "＋ Choose another location…"),
                tr("打开系统目录选择器", "Open the system folder picker"), false,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        chooseLogDirectory();
                    }
                });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(tr("日志保存位置", "Log save location"))
                .setView(box)
                .setNegativeButton(tr("取消", "Cancel"), null)
                .create();
        holder[0] = dialog;
        dialog.show();
    }

    private void addLogLocationRow(LinearLayout parent, String title, String subtitle,
                                   boolean selected, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rounded(selected ? C_ROW_CURRENT : C_ROW,
                selected ? C_ACCENT_DIM : C_STROKE, 14));
        int p = dp(14);
        row.setPadding(p, p, p, p);
        row.setClickable(true);
        row.setFocusable(true);

        TextView t = new TextView(this);
        t.setText(title + (selected ? "  ✓" : ""));
        t.setTextColor(selected ? C_ACCENT : C_TEXT);
        t.setTextSize(14);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextColor(C_MUTED);
        s.setTextSize(10);
        s.setTypeface(Typeface.MONOSPACE);
        s.setLineSpacing(0f, 1.15f);
        s.setPadding(0, dp(3), 0, 0);
        row.addView(s);

        row.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        parent.addView(row, lp);
    }

    private void confirmClearCache() {
        new AlertDialog.Builder(this)
                .setTitle(tr("清除缓存", "Clear cache"))
                .setMessage(tr("将删除 APP 缓存和已解压的提权载荷，不会删除日志、适配资料或用户文件。",
                        "App cache and extracted root payloads will be removed. Logs, adapt files, and user files are kept."))
                .setPositiveButton(tr("清除", "Clear"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        clearCacheNow();
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private void clearCacheNow() {
        deleteRecursive(getCacheDir());
        deleteRecursive(getExternalCacheDir());
        File ext = getExternalFilesDir(null);
        if (ext != null) {
            deleteRecursive(new File(ext, "bin"));
            deleteRecursive(new File(ext, "bin53361"));
            deleteRecursive(new File(ext, "bin98260"));
        }
        append("\n[*] " + tr("已清除缓存", "Cache cleared") + "\n");
        Toast.makeText(this, tr("已清除缓存", "Cache cleared"), Toast.LENGTH_SHORT).show();
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteRecursive(c);
        }
        try { f.delete(); } catch (Throwable ignored) {}
    }

    private void showPowerMenu() {
        final String[] labels = new String[]{
                tr("关机", "Power off"),
                tr("重启", "Reboot"),
                tr("软重启", "Soft reboot"),
                tr("关闭屏幕", "Turn screen off"),
                tr("重启至恢复模式", "Reboot to recovery"),
                tr("重启至 Fastboot", "Reboot to fastboot")
        };
        new AlertDialog.Builder(this)
                .setTitle(tr("电源", "Power"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        confirmPowerAction(which);
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private void confirmPowerAction(final int which) {
        String title;
        String message;
        final String cmd;
        switch (which) {
            case 0:
                title = tr("关机", "Power off");
                message = tr("将关闭手机；临时 root 和本次开机的内核模块状态会丢失。确认继续？",
                        "The phone will power off. Temporary root and the current boot's kernel module state will be lost. Continue?");
                cmd = "svc power shutdown";
                break;
            case 1:
                title = tr("重启", "Reboot");
                message = tr("将重启手机；临时 root 会失效。确认继续？",
                        "The phone will reboot. Temporary root will be lost. Continue?");
                cmd = "svc power reboot";
                break;
            case 2:
                title = tr("软重启", "Soft reboot");
                message = tr("将重启 Android 框架（软重启）；部分设备需要 root 权限才能执行。确认继续？",
                        "Android framework will soft reboot. Some devices require root. Continue?");
                cmd = "setprop ctl.restart zygote";
                break;
            case 3:
                title = tr("关闭屏幕", "Turn screen off");
                message = tr("只关闭屏幕，不会结束当前进程。确认继续？",
                        "Only the screen will be turned off. Running processes stay alive. Continue?");
                cmd = "input keyevent 223";
                break;
            case 4:
                title = tr("重启至恢复模式", "Reboot to recovery");
                message = tr("将重启到 Recovery；临时 root 会失效。确认继续？",
                        "The phone will reboot to recovery. Temporary root will be lost. Continue?");
                cmd = "svc power reboot recovery";
                break;
            default:
                title = tr("重启至 Fastboot", "Reboot to fastboot");
                message = tr("将重启到 Fastboot / Bootloader；临时 root 会失效。确认继续？",
                        "The phone will reboot to fastboot/bootloader. Temporary root will be lost. Continue?");
                cmd = "svc power reboot fastboot";
                break;
        }
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(tr("执行", "Run"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        executePowerAction(cmd, title);
                    }
                })
                .setNegativeButton(tr("取消", "Cancel"), null)
                .show();
    }

    private void executePowerAction(final String cmd, final String title) {
        if (!Shell.ready()) {
            showDialog(tr("无法执行", "Cannot run"),
                    tr("请先连接 Shizuku 或无线调试。",
                            "Connect Shizuku or wireless debugging first."));
            return;
        }
        append("\n--- " + title + " ---\n");
        new Thread(new Runnable() {
            public void run() {
                try {
                    String out = Shell.exec("su -c '" + cmd + "' 2>/dev/null || " + cmd);
                    append(firstLine(out) + "\n");
                } catch (Throwable t) {
                    append("[-] " + title + ": " + t + "\n");
                }
            }
        }).start();
    }

    private LinearLayout.LayoutParams dialogButtonParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        return lp;
    }

    private String packageInstallSummary(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            PackageInfo pi = pm.getPackageInfo(pkg, 0);
            String label;
            try {
                label = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
            } catch (Throwable t) {
                label = pkg;
            }
            return tr("已安装：", "Installed: ") + label + " "
                    + (pi.versionName == null ? "" : pi.versionName);
        } catch (Throwable t) {
            return tr("未安装", "Not installed");
        }
    }

    private void showRuntimeDownloadsDialog() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, p, p, p);
        scroll.addView(content);

        TextView note = new TextView(this);
        note.setText(tr(
                "Shizuku 与 Shizuku-Next 使用同一个包名，安装前需要先卸载另一个。\n"
                        + "管理器下载会打开对应的官方发布页；已安装的软件也保留下载/更新入口。",
                "Shizuku and Shizuku-Next share the same package name; uninstall one before "
                        + "installing the other.\nManager buttons open the official release "
                        + "pages; installed apps still keep a download/update entry."));
        note.setTextColor(C_MUTED);
        note.setTextSize(11);
        note.setLineSpacing(0f, 1.25f);
        content.addView(note);

        String shizukuStatus = packageInstallSummary("moe.shizuku.privileged.api");
        addDownloadEntry(content, tr("Shizuku（官方）", "Shizuku (official)"),
                "moe.shizuku.privileged.api",
                shizukuStatus, SHIZUKU_URL);
        addDownloadEntry(content, tr("Shizuku-Next（分支）", "Shizuku-Next (fork)"),
                "moe.shizuku.privileged.api",
                shizukuStatus + tr("（与 Shizuku 同包名）", " (same package as Shizuku)"),
                SHIZUKU_NEXT_URL);

        for (ManagerInfo m : managers) {
            addDownloadEntry(content, m.name, m.pkg,
                    m.installed ? tr("已安装：", "Installed: ") + m.name + " " + m.version
                            : tr("未安装", "Not installed"),
                    m.url);
        }

        new AlertDialog.Builder(this)
                .setTitle(tr("运行软件下载", "Runtime tools download"))
                .setView(scroll)
                .setPositiveButton(tr("关闭", "Close"), null)
                .show();
    }

    private void addDownloadEntry(LinearLayout parent, String name, String pkg,
                                  String status, String url) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(C_ROW, C_STROKE, 14));
        int p = dp(12);
        row.setPadding(p, p, p, p);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textCol.setLayoutParams(tclp);
        TextView title = new TextView(this);
        title.setText(name);
        title.setTextColor(C_TEXT);
        title.setTextSize(13);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(title);
        TextView meta = new TextView(this);
        meta.setText(pkg + "\n" + status);
        meta.setTextColor(C_MUTED);
        meta.setTextSize(10);
        meta.setLineSpacing(0f, 1.15f);
        meta.setPadding(0, dp(2), 0, 0);
        textCol.addView(meta);
        row.addView(textCol);

        Button download = makeButton(tr("下载", "Download"), C_BTN, C_TEXT);
        download.setTextSize(12);
        download.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.leftMargin = dp(8);
        row.addView(download, dlp);
        download.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openDownloadUrl(url, name);
            }
        });

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(8);
        parent.addView(row, rlp);
    }

    private void openDownloadUrl(String url, String name) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            append("[*] 已打开 " + name + " 下载页\n");
        } catch (Throwable t) {
            showDialog("无法打开下载页", "请手动在浏览器打开：\n\n" + url);
        }
    }

    private void checkForUpdate() {
        final String current;
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            current = pi.versionName == null ? "0" : pi.versionName;
        } catch (Throwable t) {
            showDialog("检查更新失败", "无法读取当前版本。");
            return;
        }
        Toast.makeText(this, "正在检查更新…", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            public void run() {
                HttpURLConnection conn = null;
                BufferedReader br = null;
                try {
                    URL url = new URL("https://api.github.com/repos/" + UPDATE_REPO
                            + "/releases/latest");
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("Accept", "application/vnd.github+json");
                    conn.setRequestProperty("User-Agent", "HenryRoot/" + current);
                    int code = conn.getResponseCode();
                    if (code != 200) throw new IllegalStateException("GitHub HTTP " + code);
                    br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    JSONObject obj = new JSONObject(sb.toString());
                    final String tag = obj.optString("tag_name", "");
                    final String releaseName = obj.optString("name", tag);
                    final String htmlUrl = obj.optString("html_url", "");
                    final boolean newer = isNewerVersion(tag, current);
                    ui.post(new Runnable() {
                        public void run() {
                            showUpdateResult(newer, tag, releaseName, htmlUrl, current, null);
                        }
                    });
                } catch (final Throwable t) {
                    ui.post(new Runnable() {
                        public void run() {
                            showUpdateResult(false, "", "", "", current, t.toString());
                        }
                    });
                } finally {
                    try { if (br != null) br.close(); } catch (Throwable ignored) {}
                    if (conn != null) conn.disconnect();
                }
            }
        }).start();
    }

    private static boolean isNewerVersion(String remote, String current) {
        int[] a = versionParts(remote);
        int[] b = versionParts(current);
        int n = Math.max(a.length, b.length);
        for (int i = 0; i < n; i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int[] versionParts(String s) {
        if (s == null) s = "";
        s = s.replaceFirst("^[^0-9]*", "");
        String[] parts = s.split("[^0-9]+");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = parts[i].isEmpty() ? 0 : Integer.parseInt(parts[i]);
            } catch (Throwable t) {
                out[i] = 0;
            }
        }
        return out;
    }

    private void showUpdateResult(boolean newer, String tag, String releaseName,
                                  final String htmlUrl, String current, String error) {
        if (error != null) {
            showDialog("检查更新失败", "无法连接更新服务：\n\n" + error
                    + "\n\n当前版本：" + current);
            return;
        }
        if (newer) {
            AlertDialog.Builder b = new AlertDialog.Builder(this)
                    .setTitle("发现新版本")
                    .setMessage("当前版本：" + current + "\n最新版本：" + tag
                            + (releaseName == null || releaseName.isEmpty()
                            ? "" : "\n" + releaseName))
                    .setPositiveButton("下载更新", null)
                    .setNegativeButton("关闭", null);
            final AlertDialog dialog = b.show();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            openDownloadUrl(htmlUrl, "软件更新");
                            dialog.dismiss();
                        }
                    });
        } else {
            showDialog("已是最新版本", "当前版本：" + current
                    + (tag.isEmpty() ? "" : "\n最新发布版本：" + tag));
        }
    }

    private void showAboutDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(18);
        box.setPadding(p, p, p, p);
        String patch = Build.VERSION.SECURITY_PATCH;
        if (patch == null || patch.isEmpty()) patch = "—";
        String buildDate = "—";
        try {
            buildDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(Build.TIME));
        } catch (Throwable ignored) {}
        TextView info = new TextView(this);
        info.setText("HenryRoot\n"
                + tr("软件版本：", "Version: ") + appVersionLabel() + "\n"
                + tr("应用包名：", "Package: ") + getPackageName() + "\n"
                + tr("安全补丁：", "Security patch: ") + patch + "\n"
                + tr("系统构建：", "System build: ") + buildDate + "\n\n"
                + tr("临时 root 仅当前开机有效，重启后失效。\n"
                        + "仅用于本人或已获明确授权的设备上的安全研究与学习。\n\n"
                        + "更新在 GitHub Releases 发布。",
                        "Temporary root is valid for this boot only and is lost after reboot.\n"
                                + "Use only on your own or explicitly authorized devices.\n\n"
                                + "Updates are published on GitHub Releases."));
        info.setTextColor(C_TEXT);
        info.setTextSize(12);
        info.setLineSpacing(0f, 1.25f);
        info.setPadding(dp(14), dp(14), dp(14), dp(14));
        info.setBackground(rounded(C_ROW, C_STROKE, 14));
        box.addView(info);

        Button update = makeButton(tr("检查更新", "Check for updates"), C_BTN, C_TEXT);
        box.addView(update, dialogButtonParams());
        update.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                checkForUpdate();
            }
        });

        Button github = makeButton(tr("GitHub 项目", "GitHub repository"), C_BTN, C_TEXT);
        box.addView(github, dialogButtonParams());
        github.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openDownloadUrl(GITHUB_URL, "GitHub");
            }
        });

        new AlertDialog.Builder(this)
                .setTitle(tr("关于", "About"))
                .setView(box)
                .setPositiveButton(tr("关闭", "Close"), null)
                .show();
    }

    private void showUsbHelpDialog() {
        String msg = "USB 调试由电脑端通过 ADB 执行，不需要 Shizuku，也不需要在本 APP 里点“开始提权”。\n\n"
                + "1. 手机打开 USB 调试，连接电脑并允许调试。\n"
                + "2. 点“复制 Windows 命令”或“复制 Linux/macOS 命令”。\n"
                + "3. 在电脑终端粘贴执行（Windows 命令请在 PowerShell 中运行）。\n\n"
                + "命令会自动从手机拉取本 APP 生成的电脑端提权包，解压并运行 usb_root；"
                + "它会自动检查设备、部署 payload 并完成 99491 提权。\n\n"
                + "要求：电脑已安装 adb；手机已安装所选管理器。\n"
                + "同一开机周期只能执行一次；失败后请重启手机并等待 5 分钟。";
        new AlertDialog.Builder(this)
                .setTitle("USB 调试（电脑 ADB 直接提权）")
                .setMessage(msg)
                .setPositiveButton("复制 Windows 命令", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        copyUsbCommand(true);
                    }
                })
                .setNeutralButton("复制 Linux/macOS 命令", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        copyUsbCommand(false);
                    }
                })
                .setNegativeButton("关闭", null)
                .show();
    }

    private void copyUsbCommand(final boolean windows) {
        if (!CHAIN_99491.equals(selectedChain)) {
            setStatus("状态：USB 模式暂只支持 99491，备用链请使用手机内通道", "#D8B36C");
            showDialog("USB 模式", "备用漏洞链目前只支持手机内运行：\n\n"
                    + "请切换到 Shizuku 或无线调试通道后使用；\n"
                    + "USB 调试（电脑命令）当前只支持 CVE-2026-99491。");
            return;
        }
        final String token = pcManagerToken();
        setStatus("状态：正在生成电脑端提权包…", "#D8B36C");
        new Thread(new Runnable() {
            public void run() {
                try {
                    PcToolkit.buildZip(MainActivity.this);
                    final String cmd = windows
                            ? PcToolkit.windowsCommand(token)
                            : PcToolkit.unixCommand(token);
                    final String label = windows ? "Windows" : "Linux/macOS";
                    ui.post(new Runnable() {
                        public void run() {
                            ClipboardManager cm =
                                    (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText(
                                        "USB root command", cmd));
                            }
                            append("[*] 已复制 " + label + " 的 USB 提权命令\n");
                            Toast.makeText(MainActivity.this,
                                    label + " 电脑命令已复制", Toast.LENGTH_LONG).show();
                            setStatus("状态：USB 调试命令已复制，请在电脑终端运行", "#A8D5BA");
                        }
                    });
                } catch (Throwable t) {
                    final String err = t.toString();
                    ui.post(new Runnable() {
                        public void run() {
                            append("[-] 生成电脑端提权包失败: " + err + "\n");
                            setStatus("状态：生成电脑端提权包失败", "#D88F8F");
                            showDialog("生成失败",
                                    "无法生成电脑端提权包：\n\n" + err);
                        }
                    });
                }
            }
        }).start();
    }

    private void showPairMethodDialog() {
        try {
            new AlertDialog.Builder(this)
                    .setTitle("配对无线调试")
                    .setItems(new String[]{
                            "在通知栏输入配对码（自动发现）",
                            "手动输入 IP / 配对端口 / 配对码"
                    }, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int which) {
                            if (which == 0) startNotificationPairing();
                            else showPairDialog();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        } catch (Throwable t) {
            showPairDialog();
        }
    }

    private void startNotificationPairing() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pendingStartPair = true;
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
            return;
        }
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null && !nm.areNotificationsEnabled()) {
            append("[-] 通知未开启，无法在通知栏输入配对码\n");
            showDialog("通知未开启", "请允许本 APP 发送通知，或使用手动输入 IP / 端口 / 配对码。");
            return;
        }
        beginPairDiscovery();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_NOTIF || !pendingStartPair) return;
        pendingStartPair = false;
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startNotificationPairing();
        } else {
            append("[-] 没有通知权限\n");
            showDialog("需要通知权限", "要使用通知栏输入配对码，需要允许通知；也可以选择手动配对。");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_LOG_DIR || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        } catch (Throwable ignored) {}
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("log_tree_uri", uri.toString())
                .putString("log_location", "custom")
                .apply();
        updateSettingsLogPath();
        saveLogFile("custom");
    }

    private void beginPairDiscovery() {
        if (!LocalAdb.init(this)) {
            append("[-] ADB 组件初始化失败\n");
            setStatus("状态：ADB 组件初始化失败", "#D88F8F");
            return;
        }
        if (nsdManager == null) {
            nsdManager = (NsdManager) getSystemService(Context.NSD_SERVICE);
        }
        if (nsdManager == null) {
            append("[-] 系统不支持 mDNS 服务发现\n");
            setStatus("状态：系统不支持自动发现，请使用手动配对", "#D88F8F");
            return;
        }
        stopPairDiscovery();
        stopConnectDiscovery();
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .remove("adb_host")
                .remove("adb_pair_port")
                .apply();
        PairNotifier.cancelAll(this);
        append("[*] 正在搜索无线调试配对服务…\n");
        setStatus("状态：请打开系统配对页面，找到后通知栏会提示输入配对码", "#D8B36C");
        Toast.makeText(this,
                "请打开 设置→开发者选项→无线调试→使用配对码配对设备",
                Toast.LENGTH_LONG).show();

        pairDiscovery = new NsdManager.DiscoveryListener() {
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 启动 mDNS 失败: " + errorCode + "\n");
                setStatus("状态：配对服务搜索失败，请使用手动配对", "#D88F8F");
                pairDiscovery = null;
                pairDiscoveryRunning = false;
            }

            public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 停止 mDNS 失败: " + errorCode + "\n");
            }

            public void onDiscoveryStarted(String serviceType) {
                pairDiscoveryRunning = true;
            }

            public void onDiscoveryStopped(String serviceType) {
                pairDiscoveryRunning = false;
            }

            public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (!pairDiscoveryRunning) return;
                try {
                    nsdManager.resolveService(serviceInfo, new NsdManager.ResolveListener() {
                        public void onResolveFailed(NsdServiceInfo info, int errorCode) {
                            append("[-] 解析配对服务失败: " + errorCode + "\n");
                        }

                        public void onServiceResolved(NsdServiceInfo info) {
                            if (!pairDiscoveryRunning) return;
                            String host = "";
                            try {
                                if (info.getHost() != null) host = info.getHost().getHostAddress();
                            } catch (Throwable ignored) {}
                            int port = info.getPort();
                            if (host == null || host.isEmpty() || port <= 0) return;
                            String reachableHost = firstReachableHost(host, port);
                            if (reachableHost == null) {
                                append("[-] 忽略不可达的配对服务 " + host + ":" + port + "\n");
                                return;
                            }
                            pairDiscoveryRunning = false;
                            stopPairDiscovery();
                            handlePairingService(info, reachableHost);
                        }
                    });
                } catch (Throwable t) {
                    append("[-] 解析配对服务异常: " + t + "\n");
                }
            }

            public void onServiceLost(NsdServiceInfo serviceInfo) {
            }
        };
        pairDiscoveryRunning = true;
        try {
            nsdManager.discoverServices(NSD_PAIR_TYPE, NsdManager.PROTOCOL_DNS_SD, pairDiscovery);
        } catch (Throwable t) {
            append("[-] 启动 mDNS 异常: " + t + "\n");
            setStatus("状态：配对服务搜索失败，请使用手动配对", "#D88F8F");
            stopPairDiscovery();
            return;
        }
        pairDiscoveryTimeout = new Runnable() {
            public void run() {
                if (pairDiscoveryRunning) {
                    stopPairDiscovery();
                    append("[-] 等待配对服务超时\n");
                    setStatus("状态：等待配对服务超时，请重试", "#D88F8F");
                }
            }
        };
        ui.postDelayed(pairDiscoveryTimeout, 120000L);
    }

    private static boolean tcpReachable(String host, int port) {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), 1200);
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            try { socket.close(); } catch (Throwable ignored) {}
        }
    }

    /**
     * MagicOS/HyperOS/OxygenOS may bind the pairing daemon to the interface IP instead of
     * loopback. Try the advertised address first, then loopback at the same port.
     */
    private static String firstReachableHost(String host, int port) {
        if (tcpReachable(host, port)) return host;
        if (tcpReachable("127.0.0.1", port)) return "127.0.0.1";
        if (tcpReachable("::1", port)) return "::1";
        return null;
    }

    private void stopPairDiscovery() {
        if (pairDiscoveryTimeout != null) {
            ui.removeCallbacks(pairDiscoveryTimeout);
            pairDiscoveryTimeout = null;
        }
        if (nsdManager != null && pairDiscovery != null) {
            try { nsdManager.stopServiceDiscovery(pairDiscovery); } catch (Throwable ignored) {}
        }
        pairDiscovery = null;
        pairDiscoveryRunning = false;
    }

    private void handlePairingService(NsdServiceInfo info, String host) {
        int port = info.getPort();
        if (host == null || host.isEmpty() || port <= 0) {
            append("[-] 配对服务地址无效\n");
            setStatus("状态：配对服务地址无效，请重试", "#D88F8F");
            return;
        }
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("adb_host", host)
                .putString("adb_pair_port", String.valueOf(port)).apply();
        append("[*] 找到配对服务 " + host + ":" + port + "，等待通知栏输入配对码\n");
        setStatus("状态：找到配对服务，请在通知栏输入配对码", "#D8B36C");
        PairNotifier.postCodeRequest(this);
    }

    private void showConnectMethodDialog() {
        if (LocalAdb.isConnected()) {
            append("[*] 无线调试已连接\n");
            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            showDialog("已经连接", "当前无线调试已连接，可以直接点「3. 开始提权」。");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("连接无线调试")
                .setItems(new String[]{
                        "自动发现连接端口并连接（推荐）",
                        "手动输入 IP / 连接端口"
                }, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) {
                            stopPairDiscovery();
                            beginConnectDiscovery();
                        } else {
                            showConnectDialog();
                        }
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void maybeAutoConnectAfterPair() {
        if (!Shell.isAdb() || LocalAdb.isConnected()) return;
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        long pairTime = sp.getLong("pair_result_time", 0);
        if (!sp.getBoolean("pair_result_ok", false) || pairTime <= 0) return;
        if (pairTime <= lastAutoConnectPairTime) return;
        lastAutoConnectPairTime = pairTime;
        append("[*] 配对成功，正在自动查找无线调试连接端口…\n");
        beginConnectDiscovery();
    }

    private void beginConnectDiscovery() {
        if (LocalAdb.isConnected()) {
            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            return;
        }
        if (!LocalAdb.init(this)) {
            append("[-] ADB 组件初始化失败\n");
            setStatus("状态：ADB 组件初始化失败", "#D88F8F");
            return;
        }
        if (nsdManager == null) {
            nsdManager = (NsdManager) getSystemService(Context.NSD_SERVICE);
        }
        if (nsdManager == null) {
            append("[-] 系统不支持 mDNS 服务发现\n");
            setStatus("状态：系统不支持自动连接，请手动连接", "#D88F8F");
            return;
        }
        stopConnectDiscovery();
        append("[*] 正在搜索无线调试连接服务…\n");
        setStatus("状态：正在自动查找并连接无线调试…", "#D8B36C");
        connectDiscovery = new NsdManager.DiscoveryListener() {
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 启动连接服务搜索失败: " + errorCode + "\n");
                setStatus("状态：连接服务搜索失败，请手动连接", "#D88F8F");
                connectDiscovery = null;
                connectDiscoveryRunning = false;
            }

            public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 停止连接服务搜索失败: " + errorCode + "\n");
            }

            public void onDiscoveryStarted(String serviceType) {
                connectDiscoveryRunning = true;
            }

            public void onDiscoveryStopped(String serviceType) {
                connectDiscoveryRunning = false;
            }

            public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (!connectDiscoveryRunning) return;
                try {
                    nsdManager.resolveService(serviceInfo, new NsdManager.ResolveListener() {
                        public void onResolveFailed(NsdServiceInfo info, int errorCode) {
                            append("[-] 解析连接服务失败: " + errorCode + "\n");
                        }

                        public void onServiceResolved(NsdServiceInfo info) {
                            if (!connectDiscoveryRunning) return;
                            String host = "";
                            try {
                                if (info.getHost() != null) host = info.getHost().getHostAddress();
                            } catch (Throwable ignored) {}
                            int port = info.getPort();
                            if (host == null || host.isEmpty() || port <= 0) return;
                            String reachableHost = firstReachableHost(host, port);
                            if (reachableHost == null) {
                                append("[-] 忽略不可达的连接服务 " + host + ":" + port + "\n");
                                return;
                            }
                            connectDiscoveryRunning = false;
                            stopConnectDiscovery();
                            connectDiscovered(reachableHost, port);
                        }
                    });
                } catch (Throwable t) {
                    append("[-] 解析连接服务异常: " + t + "\n");
                }
            }

            public void onServiceLost(NsdServiceInfo serviceInfo) {
            }
        };
        connectDiscoveryRunning = true;
        try {
            nsdManager.discoverServices(NSD_CONNECT_TYPE, NsdManager.PROTOCOL_DNS_SD, connectDiscovery);
        } catch (Throwable t) {
            append("[-] 启动连接服务搜索异常: " + t + "\n");
            setStatus("状态：连接服务搜索失败，请手动连接", "#D88F8F");
            stopConnectDiscovery();
            return;
        }
        connectDiscoveryTimeout = new Runnable() {
            public void run() {
                if (connectDiscoveryRunning) {
                    stopConnectDiscovery();
                    append("[-] 等待无线调试连接服务超时\n");
                    setStatus("状态：未发现连接服务，请确认无线调试已开启后重试", "#D88F8F");
                }
            }
        };
        ui.postDelayed(connectDiscoveryTimeout, 30000L);
    }

    private void stopConnectDiscovery() {
        if (connectDiscoveryTimeout != null) {
            ui.removeCallbacks(connectDiscoveryTimeout);
            connectDiscoveryTimeout = null;
        }
        if (nsdManager != null && connectDiscovery != null) {
            try { nsdManager.stopServiceDiscovery(connectDiscovery); } catch (Throwable ignored) {}
        }
        connectDiscovery = null;
        connectDiscoveryRunning = false;
    }

    private void connectDiscovered(final String host, final int port) {
        setStatus("状态：正在连接无线调试…", "#D8B36C");
        append("[*] 发现无线调试连接服务 " + host + ":" + port + "，正在连接…\n");
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                try {
                    ok = LocalAdb.connect(host, port);
                } catch (Throwable t) {
                    err = t.toString();
                }
                if (ok) {
                    getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                            .putString("adb_host", host)
                            .putString("adb_connect_port", String.valueOf(port)).apply();
                    PairNotifier.cancelAll(MainActivity.this);
                    append("[*] 无线调试已连接\n");
                    setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                } else {
                    append("[-] 自动连接无线调试失败"
                            + (err.isEmpty() ? "（ADB 未接受连接）" : ": " + err) + "\n");
                    setStatus("状态：连接失败，请检查无线调试状态/配对", "#D88F8F");
                }
            }
        }).start();
    }

    private void showConnectDialog() {
        final SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        box.setPadding(p, p, p, p);
        TextView msg = new TextView(this);
        msg.setText("输入无线调试主页显示的 IP 地址和端口（连接端口，不是配对端口）。"
                + "首次使用前必须先用「1. 配对无线调试」完成配对。");
        msg.setTextColor(C_MUTED);
        msg.setTextSize(12);
        msg.setLineSpacing(0f, 1.15f);
        box.addView(msg);
        final EditText host = addDialogField(box, "IP 地址 / 主机",
                sp.getString("adb_host", "127.0.0.1"),
                "例如 192.168.1.20 或 127.0.0.1",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        final EditText port = addDialogField(box, "连接端口",
                "", "无线调试主页显示的端口",
                InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
                .setTitle("连接无线调试")
                .setView(box)
                .setPositiveButton("连接", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        final String h = host.getText().toString().trim();
                        final String ps = port.getText().toString().trim();
                        int pt;
                        try { pt = Integer.parseInt(ps); } catch (Throwable t) { pt = -1; }
                        final int connectPort = pt;
                        if (h.isEmpty() || pt <= 0 || pt > 65535) {
                            showDialog("输入不完整", "请检查 IP/主机和连接端口。");
                            return;
                        }
                        sp.edit().putString("adb_host", h)
                                .putString("adb_connect_port", ps).apply();
                        setStatus("状态：正在连接无线调试…", "#D8B36C");
                        append("[*] 正在连接无线调试 " + h + ":" + pt + "…\n");
                        new Thread(new Runnable() {
                            public void run() {
                                try {
                                    boolean ok = LocalAdb.connect(h, connectPort);
                                    if (ok) {
                                        append("[*] 无线调试已连接\n");
                                        setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                                    } else {
                                        append("[-] 无线调试连接失败（ADB 未接受连接）\n");
                                        setStatus("状态：连接失败，请检查端口/配对", "#D88F8F");
                                    }
                                } catch (Throwable t) {
                                    append("[-] 连接异常: " + t + "\n");
                                    setStatus("状态：连接失败，请查看日志", "#D88F8F");
                                }
                            }
                        }).start();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void setStatus(final String s, final String color) {
        ui.post(new Runnable() {
            public void run() {
                String text = s.startsWith("状态：") ? s.substring(3) : s;
                status.setText(text);
                if ("#A8D5BA".equals(color)) {
                    status.setTextColor(magic9LightUi() ? Color.parseColor("#1FA84E") : C_ACCENT);
                } else if ("#D8B36C".equals(color)) {
                    status.setTextColor(magic9LightUi() ? Color.parseColor("#C97F00") : C_WARN);
                } else if ("#D88F8F".equals(color)) {
                    status.setTextColor(magic9LightUi() ? Color.parseColor("#E03434") : C_RED);
                } else {
                    status.setTextColor(Color.parseColor(color));
                }
            }
        });
    }

    private void append(final String s) {
        ui.post(new Runnable() {
            public void run() {
                buf.append(s);
                log.setText(buf.toString());
                if (execLog != null) {
                    execLog.setText(buf.toString());
                    scrollExecToBottom();
                }
            }
        });
    }

    private void scrollExecToBottom() {
        if (execScroll == null) return;
        execScroll.post(new Runnable() {
            public void run() {
                if (execScroll != null) execScroll.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private void showExecDialog() {
        if (execDialog != null) return;
        try {
            Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);

            FrameLayout overlay = new FrameLayout(this);
            overlay.setBackgroundColor(Color.parseColor("#B8000000"));

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(cardBackground());
            int p = dp(18);
            card.setPadding(p, p, p, p);

            int screenH = getResources().getDisplayMetrics().heightPixels;
            FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    (int) (screenH * 0.64f),
                    Gravity.CENTER);
            clp.leftMargin = dp(20);
            clp.rightMargin = dp(20);
            overlay.addView(card, clp);

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            View dot = new View(this);
            dot.setBackground(dotIndicator(C_ACCENT));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
            dlp.rightMargin = dp(10);
            header.addView(dot, dlp);

            TextView title = new TextView(this);
            title.setText("代码执行");
            title.setTextColor(C_TEXT);
            title.setTextSize(15);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            header.addView(title, tlp);

            TextView state = new TextView(this);
            state.setText("运行中");
            state.setTextColor(C_ACCENT);
            state.setTextSize(11);
            state.setTypeface(Typeface.MONOSPACE);
            header.addView(state);
            card.addView(header);

            View divider = new View(this);
            divider.setBackgroundColor(C_STROKE);
            LinearLayout.LayoutParams divlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
            divlp.topMargin = dp(12);
            divlp.bottomMargin = dp(10);
            card.addView(divider, divlp);

            ScrollView sc = new ScrollView(this);
            sc.setVerticalScrollBarEnabled(false);
            TextView term = new TextView(this);
            term.setText(buf.toString());
            term.setTextColor(C_TEXT);
            term.setTextSize(11);
            term.setTypeface(Typeface.MONOSPACE);
            term.setLineSpacing(0f, 1.16f);
            term.setPadding(dp(2), dp(2), dp(2), dp(2));
            sc.addView(term);
            LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            card.addView(sc, logLp);

            TextView hint = new TextView(this);
            hint.setText("请保持亮屏，不要触摸屏幕或切换应用");
            hint.setTextColor(C_MUTED);
            hint.setTextSize(10);
            hint.setPadding(0, dp(10), 0, 0);
            card.addView(hint);

            dialog.setContentView(overlay);
            execDialog = dialog;
            execOverlay = overlay;
            execCard = card;
            execScroll = sc;
            execLog = term;
            execTitle = title;
            execStatus = state;
            dialog.show();

            Window w = dialog.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
                w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }
            scrollExecToBottom();
        } catch (Throwable t) {
            cleanupExecDialog();
            append("[-] 执行弹窗显示失败: " + t + "\n");
        }
    }

    private void finishExecSuccess() {
        showRootSuccessHero();
        if (execStatus != null) {
            execStatus.setText("成功");
            execStatus.setTextColor(C_ACCENT);
        }
        if (execTitle != null) execTitle.setText("执行完成");
        scrollExecToBottom();
        ui.postDelayed(new Runnable() {
            public void run() {
                slideExecDialogDown();
            }
        }, 750L);
    }

    private void finishExecFailure() {
        if (execStatus != null) {
            execStatus.setText("失败");
            execStatus.setTextColor(C_RED);
        }
        if (execTitle != null) execTitle.setText("提权失败");
        scrollExecToBottom();
        ui.postDelayed(new Runnable() {
            public void run() {
                fadeExecDialogOut(true);
            }
        }, 500L);
    }

    private void slideExecDialogDown() {
        if (execDialog == null) return;
        final Dialog dialog = execDialog;
        final View card = execCard;
        final View overlay = execOverlay;
        if (card == null || overlay == null) {
            closeExecDialogAfterAnimation(true, false);
            return;
        }
        float distance = getResources().getDisplayMetrics().heightPixels + dp(80);
        card.animate()
                .translationY(distance)
                .alpha(0f)
                .setDuration(560)
                .setInterpolator(new AccelerateInterpolator(1.5f))
                .start();
        overlay.animate().alpha(0f).setDuration(460).start();
        ui.postDelayed(new Runnable() {
            public void run() {
                closeExecDialogAfterAnimation(true, false);
            }
        }, 580L);
    }

    private void fadeExecDialogOut(final boolean showFailure) {
        if (execDialog == null) {
            if (showFailure) showFailureDialog();
            return;
        }
        if (execOverlay != null) {
            execOverlay.animate().alpha(0f).setDuration(220).start();
        }
        ui.postDelayed(new Runnable() {
            public void run() {
                closeExecDialogAfterAnimation(false, showFailure);
            }
        }, 240L);
    }

    private void closeExecDialogAfterAnimation(boolean success, boolean showFailure) {
        Dialog d = execDialog;
        if (d != null) {
            try { d.dismiss(); } catch (Throwable ignored) {}
        }
        cleanupExecDialog();
        if (success) {
            Toast.makeText(this, "提权成功 · 本次开机有效", Toast.LENGTH_LONG).show();
        } else if (showFailure) {
            showFailureDialog();
        }
    }

    private void cleanupExecDialog() {
        execDialog = null;
        execOverlay = null;
        execCard = null;
        execScroll = null;
        execLog = null;
        execTitle = null;
        execStatus = null;
    }

    private void showFailureDialog() {
        showDialog("提权失败",
                "本次提权没有成功，常见原因：\n\n"
                        + "1. 当前开机已经执行过一次（一次开机只能用一次）\n"
                        + "2. 当前开机留下过 PARKED 标记\n"
                        + "3. 开机时间太短或内存喷溅未命中\n\n"
                        + "请重启手机后等待至少 5 分钟再试一次，"
                        + "并确保先启动 Shizuku。\n"
                        + "如果是刚更新过内核模块后第一次运行，也可能需要重试。");
    }

    private static String firstLine(String s) {
        if (s == null) return "";
        int i = s.indexOf('\n');
        return (i >= 0 ? s.substring(0, i) : s).trim();
    }

    private void check() {
        append("\n--- 检查 Shizuku ---\n");
        String st = Shz.status();
        append(st);
        if (st.contains("pingBinder = false")) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#D88F8F");
        } else if (st.contains("permission = DENIED")) {
            setStatus("状态：已连上 Shizuku，但未授权，请点第 2 步", "#D8B36C");
        } else if (st.contains("permission = GRANTED")) {
            setReadyStatus();
            String up = firstLine(Shell.exec("cut -d. -f1 /proc/uptime 2>/dev/null"));
            append("[*] 开机时长: " + up + " 秒\n");
            probeRootState();
        }
    }

    private void setReadyStatus() {
        if (preferredChainForKernel(targetKernelRelease) == null) {
            setStatus(targetKernelShort + " " + tr("未内置载荷，无法提权",
                    "has no bundled payload; cannot root"), "#D88F8F");
        } else if (!targetKernelRelease.equals(currentKernel())) {
            setStatus(tr("所选内核与当前设备不一致", "Selected kernel does not match this device"),
                    "#D88F8F");
        } else {
            setStatus("状态：Shizuku 已就绪，可以点第 3 步提权", "#A8D5BA");
        }
    }

    private void reqPerm() {
        if (!Shz.pingOK()) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#D88F8F");
            return;
        }
        if (Shz.permGranted()) {
            setReadyStatus();
            probeRootState();
            return;
        }
        append("\n[*] 请求授权，请在 Shizuku 弹窗点「允许」\n");
        setStatus("状态：等待 Shizuku 授权弹窗…", "#D8B36C");
        Shz.requestPermission(REQ);
    }

    private void run() {
        // Relaxed matching: if the model/kernel selector is stale but the
        // actual running kernel has a payload, use the actual kernel directly.
        String actualRelease = currentKernel();
        if (!actualRelease.equals(targetKernelRelease)
                && preferredChainForKernel(actualRelease) != null) {
            append("[*] 已自动对齐当前内核: " + kernelAdapterLabel(actualRelease) + "\n");
            targetKernelRelease = actualRelease;
            targetKernelShort = kernelShortOf(actualRelease);
            if (targetModelName == null || targetModelName.isEmpty()) {
                targetModelName = tr("当前设备", "Current device");
            }
            if (targetModelCode == null || targetModelCode.isEmpty()) {
                targetModelCode = Build.MODEL;
            }
            saveTargetSelection();
            updateQuickModel();
        }
        String preferred = preferredChainForKernel(targetKernelRelease);
        if (preferred == null) {
            setStatus("状态：所选内核未内置载荷", "#D88F8F");
            showDialog("所选内核未内置载荷",
                    "所选目标：" + targetModelName + " / " + targetKernelShort
                            + "\n目标内核：\n" + targetKernelRelease
                            + "\n\n当前版本还没有内置该内核的提权载荷。"
                            + "请先切换到当前内核，或等待适配载荷接入。");
            return;
        }
        if (!targetKernelRelease.equals(currentKernel())) {
            setStatus("状态：所选内核与当前设备内核不一致", "#D88F8F");
            showDialog("内核版本不一致",
                    "所选目标：" + targetModelName + " / " + targetKernelShort
                            + "\n所选内核：\n" + targetKernelRelease
                            + "\n\n当前设备内核：\n" + currentKernel()
                            + "\n\n提权必须使用当前设备实际运行的内核版本，"
                            + "请在“选择机型”里选择当前内核。");
            return;
        }
        if (Shell.isUsb()) {
            copyUsbCommand(false);
            return;
        }
        if (!Shell.ready()) {
            setStatus(Shell.isAdb()
                    ? "状态：无线调试未连接，请先配对并连接"
                    : "状态：Shizuku 未就绪，请先完成第 1、2 步", "#D88F8F");
            return;
        }
        if (!supportsKernel(selectedChain, targetKernelRelease)) {
            selectedChain = preferred;
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putString("chain", selectedChain).apply();
            refreshChainRows();
            append("[*] " + tr("已按所选内核切换漏洞链", "Switched chain for selected kernel")
                    + ": " + preferred + "\n");
        }
        if (!supportsKernel(selectedChain, targetKernelRelease)) {
            String supported = CHAIN_98260.equals(selectedChain)
                    ? String.join("\n", KERNELS_98260)
                    : (REL + "\n" + REL_125 + "\n" + REL_125_MLM
                            + "\nHOneClick 125 家族 " + Assets.EMBEDDED_125.length + " 个内核"
                            + "\n或外置适配包: files/kernels/<uname-r>/");
            setStatus("状态：当前内核未匹配内置载荷", "#D88F8F");
            showDialog("当前内核未适配",
                    "当前漏洞链只支持以下内核：\n\n" + supported
                    + "\n\n所选内核：\n" + targetKernelRelease);
            return;
        }
        if (!CHAIN_99491.equals(selectedChain) && !isKernelSuReady()) {
            String chainName = CHAIN_98260.equals(selectedChain)
                    ? "CVE-2026-98260" : "CVE-2026-53361";
            setStatus("状态：" + chainName + " 备用链需要 KernelSU 官方管理器", "#D88F8F");
            showDialog("备用链需要 KernelSU",
                    chainName + " 当前只支持 KernelSU 官方管理器。\n\n"
                    + "请先在「临时 root 管理工具」里选择 KernelSU；"
                    + "KernelSU Next 暂不支持此备用链。");
            return;
        }
        doRun();
    }

    private boolean isKernelSuReady() {
        return selectedManager >= 0
                && selectedManager < managers.size()
                && managers.get(selectedManager).installed
                && KERNELSU_PKG.equals(managers.get(selectedManager).pkg);
    }

    private boolean waitForUptime(final long uptimeSec, final long remainingSec)
            throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] proceed = {false};
        ui.post(new Runnable() {
            public void run() {
                try {
                    final boolean[] done = {false};
                    final long end = SystemClock.elapsedRealtime()
                            + remainingSec * 1000L;
                    final AlertDialog dialog = new AlertDialog.Builder(MainActivity.this)
                            .setTitle("等待漏洞稳定窗口")
                            .setMessage(countdownMessage(uptimeSec, remainingSec))
                            .setNegativeButton("取消", null)
                            .setOnCancelListener(new DialogInterface.OnCancelListener() {
                                public void onCancel(DialogInterface d) {
                                    proceed[0] = false;
                                    latch.countDown();
                                }
                            })
                            .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                public void onDismiss(DialogInterface d) {
                                    done[0] = true;
                                    latch.countDown();
                                }
                            })
                            .show();
                    final Runnable tick = new Runnable() {
                        public void run() {
                            if (done[0]) return;
                            long msLeft = end - SystemClock.elapsedRealtime();
                            if (msLeft <= 0) {
                                proceed[0] = true;
                                dialog.dismiss();
                                return;
                            }
                            long leftSec = (msLeft + 999) / 1000;
                            long elapsed = remainingSec - leftSec;
                            if (elapsed < 0) elapsed = 0;
                            dialog.setMessage(countdownMessage(uptimeSec + elapsed, leftSec));
                            ui.postDelayed(this, 500);
                        }
                    };
                    ui.post(tick);
                } catch (Throwable t) {
                    proceed[0] = false;
                    latch.countDown();
                }
            }
        });
        latch.await();
        return proceed[0];
    }

    private static String countdownMessage(long uptimeSec, long remainingSec) {
        return "已开机 " + formatDuration(uptimeSec) + "。\n\n"
                + "这 5 分钟是上游漏洞链的内存状态 / 喷溅稳定窗口，不是 Root 服务需要 5 分钟启动，"
                + "也不代表等待后必然成功。\n\n还需等待 " + formatDuration(remainingSec)
                + "，结束后才会继续；可以点「取消」，稍后再手动开始。";
    }

    private static String formatDuration(long sec) {
        if (sec < 0) sec = 0;
        long m = sec / 60;
        long s = sec % 60;
        if (m >= 60) {
            return (m / 60) + " 小时 " + (m % 60) + " 分";
        }
        if (m > 0) return m + " 分 " + s + " 秒";
        return s + " 秒";
    }

    private void doRun() {
        if (managers.isEmpty() || selectedManager < 0 || selectedManager >= managers.size()
                || !managers.get(selectedManager).installed) {
            setStatus("状态：未检测到已安装的 root 管理器", "#D88F8F");
            showDialog("未检测到管理器",
                    "需要先安装原版 KernelSU（或 KernelSU Next），然后重新打开本 APP。");
            return;
        }
        final ManagerInfo chosen = managers.get(selectedManager);
        runBtn.setEnabled(false);
        setStatus("状态：正在提权，请勿退出…", "#D8B36C");
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                boolean already = false;
                boolean handled = false;
                try {
                    append("\n=== 开始 ===\n");
                    if (!Shell.ready()) {
                        setStatus(Shell.isAdb()
                                ? "状态：无线调试未连接，请先配对并连接"
                                : "状态：Shizuku 未授权，请先完成第 1、2 步", "#D88F8F");
                        return;
                    }
                    if (!supportsKernel(selectedChain, targetKernelRelease)) {
                        append("[-] 当前内核未匹配内置载荷\n");
                        setStatus("状态：当前内核未匹配内置载荷", "#D88F8F");
                        return;
                    }

                    // 1) Already rooted in this boot?
                    String mod = Shell.exec("grep '^kernelsu ' /proc/modules 2>/dev/null");
                    if (mod.contains("kernelsu")) {
                        append("[*] 检测到 KernelSU 内核模块已加载\n");
                        String su0 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su0) + "\n");
                        if (su0.contains("uid=0")) {
                            ok = true;
                            already = true;
                            return;
                        }
                        append("[-] KernelSU 已加载但 su 不可用，请重启后再试\n");
                        return;
                    }

                    // 2) Same-boot failure / already-fired guards.
                    String boot = firstLine(Shell.exec("cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                    String parked = firstLine(Shell.exec("cat " + WORK + "/PARKED 2>/dev/null"));
                    if (!boot.isEmpty() && boot.equals(parked)) {
                        append("[-] 当前开机周期存在 PARKED 标记\n");
                        setStatus("状态：上次失败，需要重启后再试", "#D88F8F");
                        ui.post(new Runnable() {
                            public void run() {
                                showDialog("需要重启",
                                        "当前开机周期内上一次提权失败并留下了 PARKED 标记，必须完整重启手机后再试。\n\n"
                                        + "重启后请等待至少 5 分钟并重新启动 Shizuku。");
                            }
                        });
                        handled = true;
                        return;
                    }
                    String ran = firstLine(Shell.exec("cat " + WORK + "/exp.bootid 2>/dev/null"));
                    if (!boot.isEmpty() && boot.equals(ran)) {
                        append("[-] 本次开机已经运行过一次临时 root 尝试\n");
                        setStatus("状态：本次开机已尝试过，需要重启", "#D88F8F");
                        ui.post(new Runnable() {
                            public void run() {
                                showDialog("需要重启",
                                        "当前开机周期已运行过一次提权（无论成功与否都会留下标记）。\n\n"
                                        + "请重启手机后等待至少 5 分钟再试。");
                            }
                        });
                        handled = true;
                        return;
                    }

                    // 3) Check boot uptime. If below 5 minutes, show a live
                    //    countdown and continue automatically once it elapses.
                    String upStr = firstLine(Shell.exec("cut -d. -f1 /proc/uptime 2>/dev/null"));
                    long up = -1;
                    try { up = Long.parseLong(upStr); } catch (Throwable ignored) {}
                    if (up >= 0) {
                        append("[*] 已开机 " + formatDuration(up) + "（" + up + " 秒）\n");
                    } else {
                        append("[*] 未读取到开机时间，直接继续\n");
                    }
                    if (up >= 0 && up < MIN_UPTIME_SEC) {
                        long remain = MIN_UPTIME_SEC - up;
                        append("[*] 开机时间不足 5 分钟，倒计时 "
                                + formatDuration(remain) + " 后自动开始…\n");
                        setStatus("状态：开机时间不足 5 分钟，等待倒计时", "#D8B36C");
                        boolean cont = waitForUptime(up, remain);
                        if (!cont) {
                            append("[*] 已取消等待\n");
                            setStatus("状态：已取消提权", "#D8B36C");
                            handled = true;
                            return;
                        }
                        append("[*] 开机时间已满 5 分钟，继续提权\n");
                    } else if (up >= MIN_UPTIME_SEC) {
                        setStatus("状态：已开机 " + formatDuration(up) + "，立即开始提权…",
                                "#D8B36C");
                    }

                    // Experimental fallback: CVE-2026-98260 (g142/g3a7ac/gfde + KernelSU).
                    if (CHAIN_98260.equals(selectedChain)) {
                        if (!KERNELSU_PKG.equals(chosen.pkg)) {
                            append("[-] CVE-2026-98260 备用链仅支持 KernelSU 官方管理器\n");
                            setStatus("状态：备用链需要 KernelSU 官方管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 CVE-2026-98260 实验备用链\n");
                        setStatus("状态：正在运行 CVE-2026-98260 备用链…", "#D8B36C");
                        String src98260 = Assets.extract98260(MainActivity.this);
                        append("[*] 98260 资源已解出\n");
                        String prep = "rm -rf /data/local/tmp/cve98260"
                                + " && mkdir -p /data/local/tmp/cve98260"
                                + " && cp " + src98260 + "/* /data/local/tmp/cve98260/"
                                + " && chmod 755 /data/local/tmp/cve98260/magicroot"
                                + " /data/local/tmp/cve98260/libmagicroot.so"
                                + " /data/local/tmp/cve98260/run.sh"
                                + " /data/local/tmp/cve98260/root_stage.sh 2>&1";
                        String prepOut = Shell.exec(prep);
                        if (prepOut.contains("Permission denied") || prepOut.contains("__ERR__")) {
                            append(prepOut);
                            setStatus("状态：98260 资源部署失败", "#D88F8F");
                            handled = true;
                            return;
                        }
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        append("[*] 执行 CVE-2026-98260…\n");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        String out98260 = Shell.exec("sh /data/local/tmp/cve98260/run.sh 2>&1");
                        append(out98260);
                        String su98260 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su98260) + "\n");
                        ok = su98260.contains("uid=0");
                        return;
                    }

                    // Experimental fallback: CVE-2026-53361 (g142 + KernelSU only).
                    if (CHAIN_53361.equals(selectedChain)) {
                        if (!KERNELSU_PKG.equals(chosen.pkg)) {
                            append("[-] CVE-2026-53361 备用链仅支持 KernelSU 官方管理器\n");
                            setStatus("状态：备用链需要 KernelSU 官方管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 CVE-2026-53361 实验备用链\n");
                        setStatus("状态：正在运行 CVE-2026-53361 备用链…", "#D8B36C");
                        String src53361 = Assets.extract53361(MainActivity.this);
                        append("[*] 53361 资源已解出\n");
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        String cmd53361 = "CVE53361_SRC=" + src53361
                                + " CVE53361_MANAGER_PKG=me.weishu.kernelsu"
                                + " sh " + src53361 + "/run_53361.sh 2>&1";
                        append("[*] 执行 CVE-2026-53361…\n");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        String out53361 = Shell.exec(cmd53361);
                        append(out53361);
                        String su53361 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su53361) + "\n");
                        ok = su53361.contains("uid=0");
                        return;
                    }

                    // 3b) 99491 125-family (any of the 16 embedded HOneClick
                    //     adapters or an external future-kernel pack) uses dedicated
                    //     99491 binaries and fixed /data/local/tmp names.
                    if (is125Kernel(targetKernelRelease)) {
                        if (!KERNELSU_PKG.equals(chosen.pkg)) {
                            append("[-] " + kernelAdapterLabel(targetKernelRelease)
                                    + " 适配目前仅支持 KernelSU 官方管理器\n");
                            setStatus("状态：" + kernelShortOf(targetKernelRelease)
                                    + " 需要 KernelSU 官方管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 " + kernelAdapterLabel(targetKernelRelease)
                                + " 适配载荷（Magic9）\n");
                        String src125 = Assets.extract125(MainActivity.this, targetKernelRelease);
                        append("[*] 125 资源已解出\n");
                        String mv125 = "mkdir -p " + WORK
                                + " && rm -rf " + WORK + "/cache"
                                + " && rm -f " + WORK + "/exp125 " + WORK + "/ko_patch "
                                + WORK + "/ko_syms-125.txt " + WORK + "/ksu-template-125.ko "
                                + WORK + "/ksud " + WORK + "/root_stage.sh "
                                + WORK + "/ksu_grant " + WORK + "/ksu_grant.sh "
                                + WORK + "/root_id " + WORK + "/ksu-patched-125.ko 2>/dev/null;"
                                + " rm -f /data/local/tmp/exp125 /data/local/tmp/ko_patch "
                                + "/data/local/tmp/ko_syms-125.txt /data/local/tmp/ksu-template-125.ko "
                                + "/data/local/tmp/ksud /data/local/tmp/root_stage.sh "
                                + "/data/local/tmp/ksu-patched-125.ko /data/local/tmp/root_id 2>/dev/null;"
                                + " cp " + src125 + "/* " + WORK + "/"
                                + " && cp " + WORK + "/ko_patch " + WORK + "/ko_syms-125.txt "
                                + WORK + "/ksu-template-125.ko " + WORK + "/ksud "
                                + WORK + "/root_stage.sh /data/local/tmp/"
                                + " && chmod 755 " + WORK + "/exp125 " + WORK + "/ko_patch "
                                + WORK + "/ksu_grant " + WORK + "/ksu_grant.sh "
                                + WORK + "/ksud " + WORK + "/root_stage.sh "
                                + "/data/local/tmp/ko_patch /data/local/tmp/ksud "
                                + "/data/local/tmp/root_stage.sh"
                                + " && chmod 644 " + WORK + "/ko_syms-125.txt "
                                + WORK + "/ksu-template-125.ko "
                                + "/data/local/tmp/ko_syms-125.txt "
                                + "/data/local/tmp/ksu-template-125.ko";
                        append("[*] 部署 125 工作目录\n");
                        String mv125Out = Shell.exec(mv125);
                        if (mv125Out.contains("__ERR__") || mv125Out.contains("Permission denied")) {
                            append(mv125Out);
                            setStatus("状态：125 资源部署失败，请重试", "#D88F8F");
                            return;
                        }
                        String boot125 = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!boot125.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + boot125 + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        append("[*] 执行 CVE-2026-99491（" + kernelAdapterLabel(targetKernelRelease)
                                + " / Magic9）…\n");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        String out125 = Shell.exec("cd " + WORK + " && HONOR_WORK=" + WORK
                                + " ./exp125 --stage pwn --no-avc --spray 512 2>&1");
                        append(out125);
                        if (out125.contains("LOADKSU DONE module_live=1")) {
                            String grant = Shell.exec("cd " + WORK + " && HONOR_WORK=" + WORK
                                    + " ./ksu_grant 2>&1");
                            append(grant);
                            String rootId = Shell.exec("cat " + WORK + "/root_id 2>&1");
                            append("[*] root_id: " + firstLine(rootId) + "\n");
                        } else {
                            append("[-] 125 提权未检测到 LOADKSU DONE\n");
                        }
                        String su = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su) + "\n");
                        ok = su.contains("uid=0");
                        return;
                    }

                    // 4) Deploy the embedded exploit assets and run.
                    String src = Assets.extractAll(MainActivity.this);
                    append("[*] 资源已解出\n");

                    // A previous run may have left root-owned ksud/patched LKM files in
                    // WORK. The ADB shell (uid 2000) cannot overwrite them via cp, so
                    // unlink the deploy targets first. The directory stays shell-owned,
                    // allowing unlink even when the files themselves are root-owned.
                    String mv = "mkdir -p " + WORK
                            + " && rm -rf " + WORK + "/cache"
                            + " && rm -f " + WORK + "/exp " + WORK + "/kernelsu.ko "
                            + WORK + "/ksud " + WORK + "/profile.json "
                            + WORK + "/extract_manager.sh "
                            + WORK + "/ko-syms-" + REL + ".txt "
                            + WORK + "/ksu-patched.ko " + WORK + "/ksu-patched2.ko"
                            + " && cp " + src + "/* " + WORK + "/ && chmod 755 "
                            + WORK + "/exp " + WORK + "/ksud";
                    append("[*] 部署工作目录\n");
                    String mvOut = Shell.exec(mv);
                    if (mvOut.contains("__ERR__") || mvOut.contains("Permission denied")) {
                        append(mvOut);
                        setStatus("状态：部署失败，请重试", "#D88F8F");
                        return;
                    }

                    // 5) Resolve the selected root manager's ksud/LKM.
                    String managerKsud, managerKo;
                    if (KERNELSU_PKG.equals(chosen.pkg)) {
                        managerKsud = WORK + "/ksud";
                        managerKo = WORK + "/kernelsu.ko";
                        append("[*] 管理器: " + chosen.name + " " + chosen.version
                                + "（内置官方载荷）\n");
                    } else {
                        append("[*] 管理器: " + chosen.name + " " + chosen.version
                                + "，从安装包提取载荷…\n");
                        String ex = Shell.exec("sh " + WORK + "/extract_manager.sh "
                                + chosen.pkg + " " + WORK + " 2>&1");
                        append(ex);
                        if (!ex.contains("MGR_OK")) {
                            setStatus("状态：管理器载荷提取失败", "#D88F8F");
                            ui.post(new Runnable() {
                                public void run() {
                                    showDialog("管理器载荷提取失败",
                                            "无法从 " + chosen.name + " 的安装包提取匹配的 ksud/LKM。\n\n"
                                            + "请确认该管理器仍然安装，且版本未变更；也可以改用 KernelSU。");
                                    }
                                });
                            handled = true;
                            return;
                        }
                        managerKsud = WORK + "/cache/ksud";
                        managerKo = WORK + "/cache/kernelsu.ko";
                    }

                    String cmd = "cd " + WORK + " && CVE99491_KSUD=" + managerKsud
                            + " CVE99491_KO=" + managerKo
                            + " CVE99491_KSU_MANAGER=" + chosen.pkg
                            + " CVE99491_FLAVOR=" + chosen.flavor
                            + " ./exp --mode=real_cred --ksu --profile ./profile.json"
                            + " --workdir " + WORK + " --pm-backend=pm --syms ./ko-syms-"
                            + REL + ".txt 2>&1";
                    append("[*] 执行提权…（可能需要 1–3 分钟）\n");
                    ui.post(new Runnable() {
                        public void run() { showExecDialog(); }
                    });
                    String out = Shell.exec(cmd);
                    append(out);

                    String su = Shell.exec("su -c id 2>&1");
                    append("[*] su 检测: " + firstLine(su) + "\n");
                    ok = su.contains("uid=0");
                } catch (Throwable t) {
                    append("[-] " + t + "\n");
                } finally {
                    final boolean success = ok;
                    final boolean wasAlready = already;
                    final boolean wasHandled = handled;
                    ui.post(new Runnable() {
                        public void run() {
                            runBtn.setEnabled(true);
                            if (success) {
                                addRootRecord("越狱成功（" + chosen.name + "）"
                                        + (wasAlready ? " · 检测到已处于 Root" : ""));
                                applyPostRootMaintenance();
                                if (execDialog != null) {
                                    setStatus("状态：ROOT 成功，本次开机有效", "#A8D5BA");
                                    append("[+] ROOT 成功\n");
                                    finishExecSuccess();
                                } else {
                                    setStatus("状态：ROOT 成功，正在打开管理器…", "#A8D5BA");
                                    showRootSuccessHero();
                                    openManager(chosen.pkg);
                                    if (wasAlready) {
                                        showDialog("已处于 root 状态",
                                                "KernelSU 内核模块已经加载，su 可用，无需再次提权。\n\n"
                                                + "注意：本次 root 仅对当前开机有效，重启后会失效。");
                                    } else {
                                        showDialog("提权成功",
                                                "KernelSU 已加载，root 权限已获得。\n\n"
                                                + "请在 KernelSU 管理器中确认状态显示「工作中」，"
                                                + "并在「超级用户」里给需要的应用授权。\n\n"
                                                + "注意：本次 root 仅对当前开机有效，重启后需要重新执行本流程。");
                                    }
                                }
                            } else if (!wasHandled) {
                                addRootRecord("越狱失败（" + chosen.name + "）");
                                setStatus("状态：提权失败", "#D88F8F");
                                if (execDialog != null) {
                                    append("[-] 提权失败\n");
                                    finishExecFailure();
                                } else {
                                    showFailureDialog();
                                }
                            } else if (execDialog != null) {
                                fadeExecDialogOut(false);
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void confirmCleanup() {
        if (Shell.isUsb()) {
            setStatus("状态：USB 调试由电脑端执行，本 APP 不直接清理临时文件", "#D8B36C");
            showDialog("USB 调试", "当前是 USB 调试（电脑命令）模式。\n\n"
                    + "请在电脑端运行复制的命令完成提权和清理；"
                    + "需要在本 APP 内清理时，请切换到 Shizuku 通道。");
            return;
        }
        if (!Shell.ready()) {
            setStatus(Shell.isAdb()
                    ? "状态：无线调试未连接，请先配对并连接"
                    : "状态：Shizuku 未就绪，请先完成第 1、2 步", "#D88F8F");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("清理临时文件")
                .setMessage("将清理 /data/local/tmp 中由临时 root 产生的文件：\n\n"
                        + "• 99491 / 53361 工作目录、脚本、载荷缓存\n"
                        + "• MagicRoot / 旧版 Root 工具等残留目录\n"
                        + "• 启动镜像转储文件（需要当前仍有 root 才能删除）\n\n"
                        + "不会删除 /data/adb、KernelSU 管理器数据和你的个人文件。\n"
                        + "当前开机的安全标记会保留，避免同一开机内重复触发漏洞。\n\n"
                        + "是否清理？")
                .setPositiveButton("清理", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        doCleanup();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void doCleanup() {
        setStatus("状态：正在清理临时文件…", "#D8B36C");
        new Thread(new Runnable() {
            public void run() {
                try {
                    String script = Assets.extractCleanScript(MainActivity.this);
                    String out = Shell.exec("sh '" + script.replace("'", "'\\''") + "' 2>&1");
                    append("\n--- 清理临时文件 ---\n" + out);
                    String su = Shell.exec("su -c id 2>&1");
                    append("[*] 清理后 root 检测: " + firstLine(su) + "\n");
                    boolean ok = out.contains("CLEAN_DONE");
                    setStatus(ok ? "状态：临时文件清理完成" : "状态：清理未完成，请查看日志",
                            ok ? "#A8D5BA" : "#D88F8F");
                } catch (Throwable t) {
                    append("[-] 清理异常: " + t + "\n");
                    setStatus("状态：清理失败", "#D88F8F");
                }
            }
        }).start();
    }

    private void openManager(final String pkg) {
        new Thread(new Runnable() {
            public void run() {
                String cmd;
                if (KERNELSU_PKG.equals(pkg)) {
                    cmd = "am force-stop me.weishu.kernelsu; "
                            + "am start -n me.weishu.kernelsu/.ui.MainActivity 2>&1";
                } else {
                    cmd = "am force-stop " + pkg
                            + "; monkey -p " + pkg + " -c android.intent.category.LAUNCHER 1 2>&1";
                }
                String out = Shell.exec(cmd);
                append("[*] 管理器: " + firstLine(out) + "\n");
            }
        }).start();
    }

    private void showDownloadDialog(final ManagerInfo m) {
        String extra = "";
        new AlertDialog.Builder(this)
                .setTitle("未安装 " + m.name)
                .setMessage("检测到 " + m.name + " 尚未安装。\n\n"
                        + "点击「下载」会打开官方发布页，请下载并安装对应管理器 APK。"
                        + "安装完成后重新打开本 APP 即可选择。\n\n"
                        + "包名：" + m.pkg + "\n下载页：" + m.url + extra)
                .setPositiveButton("下载", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        openManagerDownload(m);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void openManagerDownload(ManagerInfo m) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(m.url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            append("[*] 已打开 " + m.name + " 下载页\n");
        } catch (Throwable t) {
            showDialog("无法打开下载页", "请手动在浏览器打开：\n" + m.url);
        }
    }

    private void showDialog(String title, String msg) {
        try {
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage(msg)
                    .setPositiveButton("知道了", null)
                    .show();
        } catch (Throwable ignored) {}
    }
}
