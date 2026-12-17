#!/usr/bin/env bash
# Build an external 99491 125-family kernel pack for HenryRoot-Magic9 v1.41-magic9.11+.
#
# Usage:
#   bash tools/make-125-pack.sh <HOneClick-dir> <HOneClick-tag> <uname-r> [output-dir]
#
# Example:
#   bash tools/make-125-pack.sh ../HOneClick AAP-125 \
#       6.12.81-android16-6-g890797cbdad4-abogki586174351-4k
#   adb push out-125-pack/kernels/<uname-r> \
#       /sdcard/Android/data/com.aap.temproot.magic9/files/kernels/
#
# The HOneClick tag must have assets/exp/<TAG>,
# src/kernelsu/assets/syms/<TAG>.txt and src/kernelsu/assets/lkm/<TAG>.ko.
# Do NOT use HOneClick's generic assets/ko_syms-125.txt: use syms/<TAG>.txt.
set -euo pipefail

if [ "$#" -lt 3 ]; then
  echo "用法: bash $0 <HOneClick-dir> <HOneClick-tag> <uname-r> [output-dir]" >&2
  echo "例如: bash $0 ../HOneClick AAP-125 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k" >&2
  exit 1
fi

H1="$1"
TAG="$2"
RELEASE="$3"
OUT="${4:-out-125-pack}"

EXP="$H1/assets/exp/$TAG"
KO_PATCH="$H1/assets/ko_patch"
SYMS="$H1/src/kernelsu/assets/syms/$TAG.txt"
LKM="$H1/src/kernelsu/assets/lkm/$TAG.ko"
GRANT="$H1/assets/ksu_grant"
GRANT_SH="$H1/assets/ksu_grant.sh"
ROOT_STAGE="$H1/assets/root_stage.sh"

for f in "$EXP" "$KO_PATCH" "$SYMS" "$LKM" "$GRANT" "$GRANT_SH" "$ROOT_STAGE"; do
  if [ ! -s "$f" ]; then
    echo "缺少或为空: $f" >&2
    echo "该内核可能尚无 HOneClick 公开适配（没有对应 exp/syms/lkm）。" >&2
    exit 1
  fi
done

DEST="$OUT/kernels/$RELEASE"
mkdir -p "$DEST"
cp "$EXP" "$DEST/exp125"
cp "$KO_PATCH" "$DEST/ko_patch"
cp "$SYMS" "$DEST/ko_syms-125.txt"
cp "$LKM" "$DEST/ksu-template-125.ko"
cp "$GRANT" "$DEST/ksu_grant"
cp "$GRANT_SH" "$DEST/ksu_grant.sh"
cp "$ROOT_STAGE" "$DEST/root_stage.sh"

if [ -f "$H1/LICENSE" ]; then cp "$H1/LICENSE" "$DEST/LICENSE"; fi
if [ -f "$H1/THIRD_PARTY_NOTICES.md" ]; then
  cp "$H1/THIRD_PARTY_NOTICES.md" "$DEST/THIRD-PARTY-NOTICES.md"
fi

echo "已生成外置 125 适配包: $DEST"
echo "HOneClick tag: $TAG"
echo "目标内核 release: $RELEASE"
if command -v strings >/dev/null 2>&1; then
  if strings "$LKM" | grep -q "$RELEASE"; then
    echo "LKM vermagic: 已找到目标 release 字符串"
  else
    echo "[!] 警告：LKM 中未找到目标 release 字符串；请确认内核匹配，失败后必须重启再试。" >&2
  fi
fi
echo "SHA-256:"
if command -v sha256sum >/dev/null 2>&1; then
  ( cd "$DEST" && sha256sum exp125 ko_patch ko_syms-125.txt ksu-template-125.ko ksu_grant ksu_grant.sh root_stage.sh )
else
  ( cd "$DEST" && shasum -a 256 exp125 ko_patch ko_syms-125.txt ksu-template-125.ko ksu_grant ksu_grant.sh root_stage.sh )
fi
echo
echo "推送方法（替换为实际 adb 序列号）："
echo "  adb shell mkdir -p /sdcard/Android/data/com.aap.temproot.magic9/files/kernels/"
echo "  adb push \"$DEST\" /sdcard/Android/data/com.aap.temproot.magic9/files/kernels/"
echo "然后重开 HenryRoot，日志应出现“检测到外置内核适配包”。"
