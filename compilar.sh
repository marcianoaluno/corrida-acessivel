#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME="$HOME/workspace/massa-host-apk/tools/jdk-17.0.21.1+2"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/workspace/massa-host-apk/tools/android-sdk"
BT="$SDK/build-tools/34.0.0"
AJAR="$SDK/platforms/android-34/android.jar"
rm -rf build/gen build/classes build/dex build/res.zip build/unsigned.apk build/aligned.apk
mkdir -p build/gen build/classes build/dex
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$AJAR" --manifest AndroidManifest.xml --java build/gen build/res.zip
find src build/gen -name '*.java' > build/fontes.txt
javac -encoding UTF-8 -source 17 -target 17 -cp "$AJAR" -d build/classes @build/fontes.txt
"$BT/d8" --lib "$AJAR" --output build/dex $(find build/classes -name '*.class')
cd build/dex && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f build/debug.keystore ]; then
  keytool -genkeypair -keystore build/debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi
"$BT/apksigner" sign --ks build/debug.keystore --ks-pass pass:android --key-pass pass:android --out corrida-acessivel.apk build/aligned.apk
"$BT/apksigner" verify corrida-acessivel.apk
unzip -l corrida-acessivel.apk
ls -lh corrida-acessivel.apk
