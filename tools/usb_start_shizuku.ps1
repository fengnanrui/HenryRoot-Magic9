param([string]$Serial = "")
$ErrorActionPreference = "Stop"

$adb = "adb"
try {
    Get-Command $adb -ErrorAction Stop | Out-Null
} catch {
    Write-Host "找不到 adb。请先安装 Android platform-tools，并把 adb 加入 PATH。"
    exit 1
}

if (-not $Serial) {
    $devices = @()
    (& $adb devices) | ForEach-Object {
        if ($_ -match "^\s*(\S+)\s+device\s*$") { $devices += $Matches[1] }
    }
    if ($devices.Count -eq 0) {
        Write-Host "没有检测到已授权的 USB 调试设备。请确认 USB 调试已开启并在手机上允许调试。"
        & $adb devices
        exit 1
    }
    if ($devices.Count -gt 1) {
        Write-Host "检测到多台设备，请指定序列号："
        Write-Host "  powershell -File usb_start_shizuku.ps1 <serial>"
        $devices | ForEach-Object { Write-Host "  $_" }
        exit 1
    }
    $Serial = $devices[0]
}

Write-Host "USB 设备: $Serial"
$output = (& $adb -s $Serial shell pm path moe.shizuku.privileged.api 2>$null) -join "`n"
$apkLine = ($output -split "`n" | Where-Object { $_ -match "^package:" } | Select-Object -First 1)
if (-not $apkLine) {
    Write-Host "手机未安装 Shizuku/Shizuku-Next (moe.shizuku.privileged.api)。"
    exit 1
}
$apk = ($apkLine -replace "^package:", "").Trim()
$dir = $apk -replace "/base\.apk$", ""
$lib = "$dir/lib/arm64/libshizuku.so"

$test = (& $adb -s $Serial shell "test -x '$lib' && echo yes") -join ""
if ($test -match "yes") {
    Write-Host "执行 Shizuku USB 启动 (libshizuku.so)…"
    & $adb -s $Serial shell $lib
} else {
    Write-Host "执行 Shizuku USB 启动 (旧版 start.sh)…"
    & $adb -s $Serial shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
}

Write-Host "启动命令已执行。请确认手机上的 Shizuku 显示正在运行。"
Write-Host "然后打开【荣耀临时 root 工具】→ USB 调试 → 2. 检查/授权 Shizuku → 3. 开始提权。"
