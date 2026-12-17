#!/usr/bin/env bash
# Build an external 99491 125-family kernel pack for HenryRoot-Magic9 v1.41-magic9.13+.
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
# v1.41-magic9.13: the 16 embedded tags use official KernelSU v3.3.2 LMKs
# (UAPI 7) and full 242/243/246-symbol ko_syms tables. This script reuses the
# updated embedded assets for those tags so the external pack will not trigger
# KernelSU manager's "kernel update required" prompt.
# For an unknown future tag, pass KSU332_LKM and KSU332_SYMS (full symbol table)
# in addition to the HOneClick exp/patch/grant files; otherwise the old
# HOneClick v3.3.1 LKM + 225-symbol table will be used (manager will prompt).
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
REPO="$(cd "$(dirname "$0")/.." && pwd)"

case "$TAG" in
  AAP-125)  ASSET_DIR="cve125" ;;
  MLM-125)  ASSET_DIR="cve125-mlm" ;;
  AAK-125)  ASSET_DIR="cve125-aak" ;;
  BRM-125)  ASSET_DIR="cve125-brm" ;;
  BRS-125)  ASSET_DIR="cve125-brs" ;;
  BVL-125)  ASSET_DIR="cve125-bvl" ;;
  CGA-125)  ASSET_DIR="cve125-cga" ;;
  CGL-125)  ASSET_DIR="cve125-cgl" ;;
  DNP-125)  ASSET_DIR="cve125-dnp" ;;
  ELI-125)  ASSET_DIR="cve125-eli" ;;
  FCP-125)  ASSET_DIR="cve125-fcp" ;;
  PGS-125)  ASSET_DIR="cve125-pgs" ;;
  ROD2-125) ASSET_DIR="cve125-rod2" ;;
  ROL-125)  ASSET_DIR="cve125-rol" ;;
  VKJ-125)  ASSET_DIR="cve125-vkj" ;;
  WKL-125|WKL-117) ASSET_DIR="cve117-wkl" ;;
  *) ASSET_DIR="" ;;
esac

if [ -n "$ASSET_DIR" ] && [ -d "$REPO/app/assets/$ASSET_DIR" ]; then
  A="$REPO/app/assets/$ASSET_DIR"
  EXP="$A/exp125"
  KO_PATCH="$A/ko_patch"
  SYMS="$A/ko_syms-125.txt"
  LKM="$A/ksu-template-125.ko"
  GRANT="$A/ksu_grant"
  GRANT_SH="$A/ksu_grant.sh"
  ROOT_STAGE="$A/root_stage.sh"
  SOURCE="app/assets/${ASSET_DIR}（v3.3.2 LKM + 完整 ko_syms）"
else
  EXP="$H1/assets/exp/$TAG"
  KO_PATCH="$H1/assets/ko_patch"
  SYMS="${KSU332_SYMS:-$H1/src/kernelsu/assets/syms/$TAG.txt}"
  LKM="${KSU332_LKM:-$H1/src/kernelsu/assets/lkm/$TAG.ko}"
  GRANT="$H1/assets/ksu_grant"
  GRANT_SH="$H1/assets/ksu_grant.sh"
  ROOT_STAGE="$H1/assets/root_stage.sh"
  SOURCE="HOneClick $TAG"
  if [ -z "${KSU332_LKM:-}" ] || [ -z "${KSU332_SYMS:-}" ]; then
    echo "[!] 未提供 KSU332_LKM/KSU332_SYMS；将使用 HOneClick v3.3.1 LKM（UAPI 5）。" >&2
    echo "    KernelSU v3.3.2 管理器可能提示“需要更新内核”；请提供 v3.3.2 LKM 与完整符号表，或使用内置 tag。" >&2
  fi
fi

for f in "$EXP" "$KO_PATCH" "$SYMS" "$LKM" "$GRANT" "$GRANT_SH" "$ROOT_STAGE"; do
  if [ ! -s "$f" ]; then
    echo "缺少或为空: $f" >&2
    if [ -z "$ASSET_DIR" ]; then
      echo "该内核可能尚无 HOneClick 公开适配（没有对应 exp/syms/lkm）。" >&2
    fi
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

# Patch vermagic if the selected LKM does not already carry this release.
if ! strings "$DEST/ksu-template-125.ko" | grep -q "^vermagic=$RELEASE "; then
  python3 - "$DEST/ksu-template-125.ko" "$RELEASE" <<'PY'
import struct, sys
from pathlib import Path
path, release = Path(sys.argv[1]), sys.argv[2]
data = bytearray(path.read_bytes())
shoff = struct.unpack_from('<Q', data, 0x28)[0]
shentsize = struct.unpack_from('<H', data, 0x3a)[0]
shnum = struct.unpack_from('<H', data, 0x3c)[0]
shstrndx = struct.unpack_from('<H', data, 0x3e)[0]
secs = []
for i in range(shnum):
    off = shoff + i * shentsize
    name_off, typ = struct.unpack_from('<II', data, off)
    offset, size = struct.unpack_from('<QQ', data, off + 0x18)
    secs.append((name_off, offset, size, off))
shstr = secs[shstrndx]
def name_at(no):
    st = shstr[1] + no
    return bytes(data[st:data.index(0, st)]).decode()
mod = next(s for s in secs if name_at(s[0]) == '.modinfo')
old = bytes(data[mod[1]:mod[1] + mod[2]]).replace(b'vermagic=', b'zermagic=')
vermagic = ('vermagic=' + release + ' SMP preempt mod_unload modversions aarch64\0').encode()
new_off = len(data)
data.extend(old)
data.extend(vermagic)
struct.pack_into('<QQ', data, mod[3] + 0x18, new_off, len(old) + len(vermagic))
path.write_bytes(data)
PY
  echo "LKM vermagic: 已改写为 $RELEASE"
else
  echo "LKM vermagic: 已匹配目标 release"
fi

if [ -f "$H1/LICENSE" ]; then cp "$H1/LICENSE" "$DEST/LICENSE"; fi
if [ -f "$H1/THIRD_PARTY_NOTICES.md" ]; then
  cp "$H1/THIRD_PARTY_NOTICES.md" "$DEST/THIRD-PARTY-NOTICES.md"
fi

echo "已生成外置 125 适配包: $DEST"
echo "资产来源: $SOURCE"
echo "HOneClick tag: $TAG"
echo "目标内核 release: $RELEASE"
echo "LKM 版本校验字符串:"
strings "$DEST/ksu-template-125.ko" | grep -E '^(vermagic=|zermagic=)' | tail -3 || true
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
