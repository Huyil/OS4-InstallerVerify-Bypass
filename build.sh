#!/usr/bin/env bash
# LSPosed 模块构建：javac -> d8 -> aapt -> apksigner
set -euo pipefail
cd "$(dirname "$0")"

SDK=/root/workspace/tools/android-15.jar
XP=/root/workspace/tools/xposed-api.jar
R8=/root/workspace/tools/r8.jar

mkdir -p res/drawable
[ -f res/drawable/ic_launcher.png ] || cp ../adblock/res/drawable/ic_launcher.png res/drawable/

rm -rf build && mkdir -p build/classes build/dex

echo "[1/4] javac"
javac -encoding UTF-8 -source 8 -target 8 -nowarn \
      -classpath "$SDK:$XP" -d build/classes $(find src -name '*.java')

echo "[2/4] d8"
java -cp "$R8" com.android.tools.r8.D8 --release --min-api 21 --lib "$SDK" \
     --output build/dex $(find build/classes -name '*.class')

echo "[3/4] aapt"
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$SDK" -F build/app-unsigned.apk
(cd build/dex && aapt add ../app-unsigned.apk classes.dex)

echo "[4/4] 签名"
if [ ! -f debug.keystore ]; then
  cp ../adblock/debug.keystore debug.keystore
fi
apksigner sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
          --out OS4-InstallerVerify-Bypass.apk build/app-unsigned.apk

apksigner verify OS4-InstallerVerify-Bypass.apk \
  && echo "OK OS4-InstallerVerify-Bypass.apk $(du -h OS4-InstallerVerify-Bypass.apk | cut -f1)"
aapt dump badging OS4-InstallerVerify-Bypass.apk | grep -E 'package:|application-label'
