#!/usr/bin/env bash
# Optimized direct USB-ADB temporary root for HONOR Magic9 (MLY-AN00), kernel g142.
# Uses pre-extracted, verified official KernelSU v3.3.2 ksud + android16-6.12 LKM.
# No Shizuku, no on-device manager extraction, and no partition flashing.
set -u

HERE="$(cd "$(dirname "$0")" && pwd)"
PAYLOAD="$HERE/payload"
ADB="${ADB:-adb}"
WORK="/data/local/tmp/cve99491"
REL="6.12.58-android16-6-g142ddad31e60-abogki576095858-4k"
SYMS="ko-syms-$REL.txt"
SERIAL=""
MANAGER="kernelsu"

usage() {
  cat <<'EOF'
用法:
  ./usb_root.sh [--serial 设备序列号] [--manager kernelsu|ksunext]

默认管理器: kernelsu（原版 KernelSU 官方版，本恢复包已预置匹配官方载荷）
其他管理器需要手机上已安装对应 APK，脚本会从其安装包提取 ksud/LKM。
  - kernelsu : me.weishu.kernelsu
  - ksunext  : com.rifsxd.ksunext

要求:
  - 电脑已安装 adb 并在 PATH 中
  - 手机已开启 USB 调试并授权电脑
  - 手机内核必须是下列 g142 版本
  - 手机已安装对应管理器
EOF
}

die() {
  echo "错误: $*" >&2
  exit 1
}

while [ $# -gt 0 ]; do
  case "$1" in
    --serial|-s)
      [ $# -ge 2 ] || die "--serial 需要设备序列号"
      SERIAL="$2"
      shift 2
      ;;
    --manager|-m)
      [ $# -ge 2 ] || die "--manager 需要管理器名称"
      MANAGER="$2"
      shift 2
      ;;
    --help|-h)
      usage
      exit 0
      ;;
    *)
      die "未知参数: $1（使用 --help 查看用法）"
      ;;
  esac
done

case "$MANAGER" in
  kernelsu) PKG="me.weishu.kernelsu"; FLAVOR="kernelsu"; LABEL="KernelSU" ;;
  ksunext)  PKG="com.rifsxd.ksunext"; FLAVOR="next"; LABEL="KernelSU Next" ;;
  *) die "不支持的管理器: $MANAGER（可用: kernelsu, ksunext）" ;;
esac

command -v "$ADB" >/dev/null 2>&1 || die "找不到 adb。请安装 Android platform-tools，并把 adb 加入 PATH。"

for f in exp ksud kernelsu.ko profile.json extract_manager.sh "$SYMS"; do
  [ -f "$PAYLOAD/$f" ] || die "payload 缺少 $f。请完整解压本文件夹。"
done

if [ -z "$SERIAL" ]; then
  all_devices=()
  usb_devices=()
  while IFS=$'\t' read -r serial state rest; do
    state="${state%$'\r'}"
    if [ "$state" = "device" ]; then
      all_devices+=("$serial")
      case "$serial" in
        *:*|*_adb-tls-connect*) ;;
        *) usb_devices+=("$serial") ;;
      esac
    fi
  done < <("$ADB" devices 2>/dev/null)

  if [ "${#usb_devices[@]}" -eq 1 ]; then
    SERIAL="${usb_devices[0]}"
  elif [ "${#all_devices[@]}" -eq 1 ]; then
    SERIAL="${all_devices[0]}"
  else
    echo "未检测到唯一的 USB 调试设备。当前设备列表:" >&2
    "$ADB" devices >&2
    echo "请连接并授权 USB 调试，或用 --serial 指定设备。" >&2
    exit 1
  fi
fi

STATE=$("$ADB" -s "$SERIAL" get-state 2>&1 | tr -d '\r' | head -n 1)
[ "$STATE" = "device" ] || die "ADB 设备 $SERIAL 当前状态为 '$STATE'。请确认 USB 调试已开启并允许调试。"

run_shell() {
  "$ADB" -s "$SERIAL" shell "$1" 2>&1 | tr -d '\r'
}
run_shell_line() {
  run_shell "$1" | head -n 1 | tr -d ' \t'
}

MODEL=$(run_shell_line "getprop ro.product.model")
KERNEL=$(run_shell_line "uname -r")
echo "ADB 设备: $SERIAL"
echo "设备型号: $MODEL"
echo "内核版本: $KERNEL"
[ "$MODEL" = "MLY-AN00" ] || die "当前设备不是已验证的荣耀 Magic9 (MLY-AN00)，停止以避免误用载荷。"
[ "$KERNEL" = "$REL" ] || die "当前内核不是本脚本支持的 g142 版本: $REL"

MODS=$(run_shell "grep '^kernelsu ' /proc/modules 2>/dev/null")
if [ -n "$MODS" ]; then
  echo "检测到 KernelSU 内核模块已加载。"
  echo "如果手机弹出 KernelSU 授权，请允许。"
  SU=$(run_shell "su -c id 2>&1")
  echo "$SU"
  case "$SU" in
    *"uid=0"*)
      echo "当前已经是临时 root（本次开机有效），不需要重复执行。"
      exit 0
      ;;
  esac
  die "KernelSU 模块已加载但 su 不可用，请重启手机后再试。"
fi

BOOT_ID=$(run_shell_line "cat /proc/sys/kernel/random/boot_id 2>/dev/null")
PARKED=$(run_shell_line "cat $WORK/PARKED 2>/dev/null")
if [ -n "$BOOT_ID" ] && [ "$BOOT_ID" = "$PARKED" ]; then
  die "当前开机周期存在 PARKED 标记。必须完整重启手机并等待至少 5 分钟后再试。"
fi
RAN=$(run_shell_line "cat $WORK/exp.bootid 2>/dev/null")
if [ -n "$BOOT_ID" ] && [ "$BOOT_ID" = "$RAN" ]; then
  die "本次开机已经运行过一次 99491。请重启手机并等待至少 5 分钟后再试。"
fi

PKG_PATH=$(run_shell "pm path $PKG 2>/dev/null" | sed -n 's/^package://p' | head -n 1)
[ -n "$PKG_PATH" ] || die "手机上未安装所选管理器 $LABEL ($PKG)。请先安装，或换用 --manager kernelsu。"
echo "管理器: $LABEL ($PKG)"

UP=$(run_shell_line "cut -d. -f1 /proc/uptime 2>/dev/null")
if [[ "$UP" =~ ^[0-9]+$ ]]; then
  echo "已开机: $UP 秒"
  if [ "$UP" -lt 300 ]; then
    REMAIN=$((300 - UP))
    echo "开机不足 5 分钟，等待 $REMAIN 秒后自动继续（Ctrl+C 可取消）..."
    while [ "$REMAIN" -gt 0 ]; do
      printf '\r等待中... %s 秒' "$REMAIN"
      sleep 1
      REMAIN=$((REMAIN - 1))
    done
    printf '\n'
  fi
else
  echo "[!] 未读取到开机时间，继续执行。"
fi

echo "部署 payload 到 $WORK ..."
run_shell "mkdir -p $WORK; rm -rf $WORK/cache; rm -f $WORK/exp $WORK/kernelsu.ko $WORK/ksud $WORK/profile.json $WORK/extract_manager.sh $WORK/$SYMS $WORK/ksu-patched.ko $WORK/ksu-patched2.ko" >/dev/null

for f in exp kernelsu.ko ksud profile.json extract_manager.sh "$SYMS"; do
  echo "  push $f"
  "$ADB" -s "$SERIAL" push "$PAYLOAD/$f" "$WORK/$f" >/dev/null || die "adb push 失败: $f"
done
run_shell "chmod 755 $WORK/exp $WORK/ksud" >/dev/null

if [ "$MANAGER" = "kernelsu" ]; then
  KSUD="$WORK/ksud"
  KO="$WORK/kernelsu.ko"
  echo "使用预置并校验的原版 KernelSU 官方 ksud/LKM。"
else
  echo "从管理器安装包中提取 ksud/LKM..."
  EX=$(run_shell "sh $WORK/extract_manager.sh $PKG $WORK 2>&1")
  echo "$EX"
  case "$EX" in
    *MGR_OK*) ;;
    *) die "管理器载荷提取失败。请确认管理器已安装，或改用 --manager kernelsu。" ;;
  esac
  KSUD="$WORK/cache/ksud"
  KO="$WORK/cache/kernelsu.ko"
fi

echo "开始执行 99491 提权，通常需要 1-3 分钟。"
echo "请保持手机亮屏，不要触摸屏幕、不要切换应用。"
CMD="cd $WORK && CVE99491_KSUD=$KSUD CVE99491_KO=$KO CVE99491_KSU_MANAGER=$PKG CVE99491_FLAVOR=$FLAVOR ./exp --mode=real_cred --ksu --profile ./profile.json --workdir $WORK --pm-backend=pm --syms ./$SYMS 2>&1"
"$ADB" -s "$SERIAL" shell "$CMD" 2>&1

echo
echo "检查 root 是否生效..."
echo "如果手机弹出 KernelSU 授权，请允许。"
SU=$(run_shell "su -c id 2>&1")
echo "$SU"
case "$SU" in
  *"uid=0"*)
    echo "临时 ROOT 成功（仅本次开机有效，重启后失效）。"
    echo "补齐相机 HAL SELinux socket 权限并重启相机服务（不关闭全局 SELinux）..."
    run_shell "su -c '/data/adb/ksud sepolicy patch \"allow hal_camera_default hal_camera_default socket { create getattr read write ioctl bind connect }\"' 2>&1" | tail -n 5
    run_shell "su -c '/data/adb/ksud sepolicy patch \"allow hal_camera_default hal_camera_default unix_stream_socket create\"' 2>&1" | tail -n 5
    run_shell "am force-stop com.hihonor.camera 2>/dev/null" >/dev/null
    run_shell "su -c \"kill -9 \$(pidof vendor.qti.camera.provider-service_64) \$(pidof cameraserver) 2>/dev/null\"" >/dev/null
    echo "等待相机 provider 就绪..."
    CAM_DEV=""
    for _i in $(seq 1 40); do
      sleep 1.5
      CAM_DEV=$(run_shell_line "dumpsys media.camera | sed -n 's/^Number of camera devices: //p' | head -1")
      if [ -n "$CAM_DEV" ] && [ "$CAM_DEV" -gt 0 ] 2>/dev/null; then break; fi
    done
    if [ -n "$CAM_DEV" ] && [ "$CAM_DEV" -gt 0 ] 2>/dev/null; then
      echo "相机保护完成：camera devices=$CAM_DEV，SELinux=$(run_shell_line 'getenforce')。"
    else
      echo "警告：相机 provider 尚未就绪；可在 App 的“越狱后处理 → 修复相机 / 相册”重试。"
    fi
    echo "请打开 KernelSU 管理器，确认状态显示“工作中”。"
    exit 0
    ;;
  *)
    echo "临时 ROOT 失败。请重启手机并等待至少 5 分钟后再试；不要在同一开机周期重复运行。" >&2
    exit 1
    ;;
esac
