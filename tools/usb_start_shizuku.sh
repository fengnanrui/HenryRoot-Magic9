#!/usr/bin/env bash
# Start Shizuku over a USB ADB connection.
# Usage: bash usb_start_shizuku.sh [device-serial]
set -u

ADB="${ADB:-adb}"
SERIAL="${1:-}"

if ! command -v "$ADB" >/dev/null 2>&1; then
  echo "找不到 adb。请先安装 Android platform-tools，并把 adb 加入 PATH。"
  exit 1
fi

if [ -z "$SERIAL" ]; then
  devices=()
  while IFS=$'\t' read -r serial state rest; do
    if [ "$state" = "device" ]; then
      devices+=("$serial")
    fi
  done < <("$ADB" devices)
  if [ "${#devices[@]}" -eq 0 ]; then
    echo "没有检测到已授权的 USB 调试设备。请确认 USB 调试已开启并在手机上允许调试。"
    "$ADB" devices
    exit 1
  fi
  if [ "${#devices[@]}" -gt 1 ]; then
    echo "检测到多台设备，请指定序列号："
    echo "  bash $0 <serial>"
    printf '  %s\n' "${devices[@]}"
    exit 1
  fi
  SERIAL="${devices[0]}"
fi

echo "USB 设备: $SERIAL"
APK=$("$ADB" -s "$SERIAL" shell pm path moe.shizuku.privileged.api 2>/dev/null \
  | tr -d '\r' | sed -n 's/^package://p' | head -n 1)
if [ -z "$APK" ]; then
  echo "手机未安装 Shizuku/Shizuku-Next (moe.shizuku.privileged.api)。"
  exit 1
fi

DIR="${APK%/base.apk}"
LIB="$DIR/lib/arm64/libshizuku.so"

if "$ADB" -s "$SERIAL" shell "test -x '$LIB'" >/dev/null 2>&1; then
  echo "执行 Shizuku USB 启动 (libshizuku.so)…"
  "$ADB" -s "$SERIAL" shell "$LIB"
elif "$ADB" -s "$SERIAL" shell "test -f /sdcard/Android/data/moe.shizuku.privileged.api/start.sh" >/dev/null 2>&1; then
  echo "执行 Shizuku USB 启动 (旧版 start.sh)…"
  "$ADB" -s "$SERIAL" shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
else
  echo "未找到可用的 Shizuku 启动文件。"
  echo "请在手机打开 Shizuku 的 USB 调试页面，查看并复制该版本显示的启动指令。"
  exit 1
fi

echo "启动命令已执行。请确认手机上的 Shizuku 显示正在运行。"
echo "然后打开【荣耀临时 root 工具】→ USB 调试 → 2. 检查/授权 Shizuku → 3. 开始提权。"
