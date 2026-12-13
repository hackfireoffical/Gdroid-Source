#!/usr/bin/env bash
set -euo pipefail

# Rebuilds the APK from the original APK's decoded resources and recovered smali.
# Usage: tools/rebuild-apk.sh /path/to/GDroid-0.1.31.apk [output.apk]
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APK_INPUT="${1:?Pass the original GDroid APK as argument 1}"
OUTPUT="${2:-$ROOT/GDroid-0.1.31-reconstructed-unsigned.apk}"
APKTOOL_BIN="${APKTOOL:-apktool}"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

"$APKTOOL_BIN" d -f "$APK_INPUT" -o "$WORK/decoded"
"$APKTOOL_BIN" b "$WORK/decoded" -o "$OUTPUT"
echo "Built unsigned APK: $OUTPUT"
echo "Sign it with Android build-tools apksigner before installing."
