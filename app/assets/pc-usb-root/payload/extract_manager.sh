#!/system/bin/sh
# Extract the selected manager's ksud and matching KMI LKM from its installed
# APK. Handles renamed/obfuscated ksud libraries in third-party manager builds.
# usage: extract_manager.sh <manager_package> <workdir>
MGR=${1:?usage: extract_manager.sh <package> <workdir>}
D=${2:-/data/local/tmp/cve99491}
KMI=android16-6.12

APK=$(pm path "$MGR" 2>/dev/null | sed -n 's/^package://p' | head -1)
[ -n "$APK" ] && [ -f "$APK" ] || { echo "ERR=manager-apk:$MGR"; exit 2; }

LIBV=lib/arm64-v8a
NAME=""
if unzip -l "$APK" 2>/dev/null | grep -q " $LIBV/libksud.so"; then
    NAME=$LIBV/libksud.so
fi

if [ -z "$NAME" ]; then
    for e in $(unzip -l "$APK" 2>/dev/null | grep -oE "$LIBV/[^ ]+\.so"); do
        unzip -p "$APK" "$e" > "$D/.ksud_probe" 2>/dev/null || continue
        [ -s "$D/.ksud_probe" ] || continue
        chmod 755 "$D/.ksud_probe" 2>/dev/null
        V=$("$D/.ksud_probe" --version 2>/dev/null | head -1)
        case "$V" in
            *ksud*) NAME=$e; break ;;
        esac
    done
fi

if [ -z "$NAME" ]; then
    for e in $(unzip -l "$APK" 2>/dev/null | grep -oE "$LIBV/[^ ]+\.so"); do
        unzip -p "$APK" "$e" > "$D/.ksud_probe" 2>/dev/null || continue
        SZ=$(wc -c < "$D/.ksud_probe" 2>/dev/null | tr -d ' ')
        [ "${SZ:-0}" -gt 1000000 ] 2>/dev/null || continue
        if grep -q 'late-load' "$D/.ksud_probe" 2>/dev/null; then
            NAME=$e
            break
        fi
    done
fi
rm -f "$D/.ksud_probe" 2>/dev/null

[ -n "$NAME" ] || { echo "ERR=no-ksud:$MGR"; exit 3; }

mkdir -p "$D/cache" || { echo "ERR=mkdir-cache"; exit 4; }
unzip -p "$APK" "$NAME" > "$D/cache/ksud" 2>/dev/null
[ -s "$D/cache/ksud" ] || { echo "ERR=ksud-extract:$NAME"; exit 5; }
chmod 755 "$D/cache/ksud" 2>/dev/null

rm -f "$D/cache/kernelsu.ko" 2>/dev/null
"$D/cache/ksud" debug extract-binary "${KMI}_kernelsu.ko" "$D/cache/kernelsu.ko" >/dev/null 2>&1
if [ ! -s "$D/cache/kernelsu.ko" ]; then
    "$D/cache/ksud" debug extract-binary "aarch64_${KMI}_kernelsu.ko" "$D/cache/kernelsu.ko" >/dev/null 2>&1
fi

MAGIC=$(od -An -tx1 -N4 "$D/cache/kernelsu.ko" 2>/dev/null | tr -d ' \n')
if [ "$MAGIC" != "7f454c46" ]; then
    rm -f "$D/cache/kernelsu.ko" 2>/dev/null
    echo "ERR=lkm-extract:$MGR"
    exit 6
fi

echo "MGR_OK manager=$MGR lib=$NAME"
exit 0
