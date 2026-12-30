#!/bin/bash
# Quiz CQC Merci TV v0.1: package separato, stessa chiave release del pubblico.
set -e
export JAVA_HOME=~/workspace/tools/jdk;export PATH=$JAVA_HOME/bin:$PATH
BT=~/workspace/tools/android/build-tools/34.0.0
AJ=~/workspace/tools/android/platforms/android-34/android.jar
APP=~/workspace/your_files/app-simulazione-cqc-merci/apk-project-tv
PUB=~/workspace/your_files/app-simulazione-cqc-merci/apk-project-public
OUT=~/workspace/your_files/app-simulazione-cqc-merci/Quiz-CQC-Merci-TV-v0.1.apk
rm -rf $APP/build;mkdir -p $APP/build/classes
$JAVA_HOME/bin/javac -encoding UTF-8 -source 8 -target 8 -cp $AJ -d $APP/build/classes $APP/src/it/leonardagoro/quizcqcmerci/tv/MainActivity.java
$BT/d8 --lib $AJ --output $APP/build $(find $APP/build/classes -name '*.class')
$BT/aapt2 compile --dir $APP/res -o $APP/build/res.zip
$BT/aapt2 link -o $APP/build/unsigned.apk -I $AJ --manifest $APP/AndroidManifest.xml -A $APP/assets $APP/build/res.zip --min-sdk-version 24 --target-sdk-version 34 --version-code 1 --version-name 0.1
cd $APP/build && zip -q unsigned.apk classes.dex
$BT/zipalign -f 4 $APP/build/unsigned.apk $APP/build/aligned.apk
if [ -n "$RELEASE_KS_PASS" ]; then
  $BT/apksigner sign --ks $PUB/release.keystore --ks-pass env:RELEASE_KS_PASS --key-pass env:RELEASE_KS_PASS --out $OUT $APP/build/aligned.apk
  echo "FIRMATO RELEASE (stessa chiave pubblico)"
else echo "RELEASE_KS_PASS mancante" >&2; exit 1; fi
$BT/apksigner verify $OUT && echo APK_OK
ls -lh $OUT
