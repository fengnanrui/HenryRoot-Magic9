#!/system/bin/sh
# Clean known temporary-root leftovers from /data/local/tmp.
# Never touches /data/adb, KernelSU manager data or personal files.
# Keeps the current boot's safety markers so cleanup cannot enable a second
# exploit attempt in the same boot.
TMP=/data/local/tmp
BOOT=$(cat /proc/sys/kernel/random/boot_id 2>/dev/null)
KEEP="$TMP/.rootclean_keep_$$"
mkdir -p "$KEEP" 2>/dev/null

keep_current() {
    [ -f "$1" ] || return 0
    v=$(cat "$1" 2>/dev/null)
    [ -n "$BOOT" ] && [ "$v" = "$BOOT" ] || return 0
    cp "$1" "$KEEP/$2" 2>/dev/null
}
keep_current "$TMP/cve99491/PARKED" PARKED
keep_current "$TMP/cve99491/exp.bootid" exp.bootid
keep_current "$TMP/.magicroot-98260-parked" magic-parked

for p in \
    "$TMP/cve99491" \
    "$TMP/cve53361" \
    "$TMP/cve53361-post.sh" \
    "$TMP/cve53361-test" \
    "$TMP/cve53361_engine" \
    "$TMP/cve53361_options" \
    "$TMP/cve53361segK" \
    "$TMP/ksu_chain.sh" \
    "$TMP/hb-manager.ko" \
    "$TMP/ko_patch" \
    "$TMP/exp125" \
    "$TMP/exp117" \
    "$TMP/ko_syms-125.txt" \
    "$TMP/ksu-template-125.ko" \
    "$TMP/ksu-patched-125.ko" \
    "$TMP/ksu_grant" \
    "$TMP/ksu_grant.sh" \
    "$TMP/root_stage.sh" \
    "$TMP/root_id" \
    "$TMP/ksu-32767.ko" \
    "$TMP/ksud-cleanroom" \
    "$TMP/syms_kernel.txt" \
    "$TMP/uaf_progress" \
    "$TMP/mt_h.txt" \
    "$TMP/ui.xml" \
    "$TMP/credinfo" \
    "$TMP/cve53361.done" \
    "$TMP/magic" \
    "$TMP/magic61" \
    "$TMP/timeroot" \
    "$TMP/.trprofile" \
    "$TMP/.magicroot-98260-parked" \
    "$TMP/ksu-a13.ko" \
    "$TMP/ksu-patched.ko" \
    "$TMP/maplog.txt" ; do
    rm -rf "$p" 2>/dev/null
done
rm -f "$TMP"/credchild_* "$TMP"/execprobe_* 2>/dev/null

# Root-owned boot image dumps can only be removed while temporary root is active.
if command -v su >/dev/null 2>&1; then
    su -c 'rm -f /data/local/tmp/boot_b.img /data/local/tmp/init_boot_b.img /data/local/tmp/vendor_boot_b.img /data/local/tmp/kernel_b.bin /data/local/tmp/ramdisk_b.trim.lz4' >/dev/null 2>&1
fi
rm -f "$TMP/boot_b.img" "$TMP/init_boot_b.img" "$TMP/vendor_boot_b.img" \
      "$TMP/kernel_b.bin" "$TMP/ramdisk_b.trim.lz4" 2>/dev/null

mkdir -p "$TMP/cve99491" 2>/dev/null
[ -f "$KEEP/PARKED" ] && cp "$KEEP/PARKED" "$TMP/cve99491/PARKED" 2>/dev/null
[ -f "$KEEP/exp.bootid" ] && cp "$KEEP/exp.bootid" "$TMP/cve99491/exp.bootid" 2>/dev/null
[ -f "$KEEP/magic-parked" ] && cp "$KEEP/magic-parked" "$TMP/.magicroot-98260-parked" 2>/dev/null
rm -rf "$KEEP" 2>/dev/null

echo "CLEAN_DONE"
for f in /data/local/tmp/boot_b.img /data/local/tmp/init_boot_b.img \
         /data/local/tmp/vendor_boot_b.img /data/local/tmp/kernel_b.bin \
         /data/local/tmp/ramdisk_b.trim.lz4; do
    [ -e "$f" ] && echo "ROOT_ONLY_LEFT:$f"
done
exit 0
