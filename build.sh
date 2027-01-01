#!/bin/bash
set -e
cd ~/workspace/maham-youtube
export JAVA_HOME=~/workspace/android-build/jdk; export PATH=$JAVA_HOME/bin:$PATH
BT=~/workspace/android-build/sdk/build-tools/34.0.0
AJAR=~/workspace/android-build/sdk/platforms/android-34/android.jar
rm -rf app/build && mkdir -p app/build/classes app/build/dex app/build/res
$BT/aapt2 compile --dir app/res -o app/build/res/res.zip
$BT/aapt2 link -o app/build/base.apk -I $AJAR --manifest app/AndroidManifest.xml app/build/res/res.zip --min-sdk-version 24 --target-sdk-version 34
$JAVA_HOME/bin/javac -encoding UTF-8 -source 8 -target 8 -cp $AJAR -d app/build/classes $(find app/src -name '*.java')
$BT/d8 --lib $AJAR --min-api 24 --output app/build/dex $(find app/build/classes -name '*.class')
cp app/build/base.apk app/build/unsigned.apk && zip -q app/build/unsigned.apk -j app/build/dex/classes.dex && (cd app && zip -q build/unsigned.apk assets/data.json)
$BT/zipalign -f 4 app/build/unsigned.apk app/build/aligned.apk
mkdir -p ~/workspace/your_files
$BT/apksigner sign --ks ~/workspace/android-build/debug.keystore --ks-pass pass:android --key-pass pass:android --out ~/workspace/your_files/maham-youtube.apk app/build/aligned.apk
$BT/apksigner verify --print-certs ~/workspace/your_files/maham-youtube.apk | head -3
$BT/aapt dump badging ~/workspace/your_files/maham-youtube.apk | head -5
ls -lh ~/workspace/your_files/maham-youtube.apk
