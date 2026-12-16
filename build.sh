set -e
J=${ANDROID34:-/tmp/a34.jar}; RES=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf obj dex gen *.apk; mkdir -p obj dex gen
aapt package -f -m -J gen -M AndroidManifest.xml -S res -I $RES --min-sdk-version 28 --target-sdk-version 34
javac -nowarn --release 8 -cp $J -d obj gen/app/tkb/R.java src/app/tkb/*.java
dalvik-exchange --dex --min-sdk-version=26 --output=dex/classes.dex obj
aapt package -f -M AndroidManifest.xml -S res -A assets -I $RES --min-sdk-version 28 --target-sdk-version 34 -F u.apk
(cd dex && aapt add ../u.apk classes.dex >/dev/null)
zipalign -f -p 4 u.apk a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass tkb123456 -keypass tkb123456 -alias tkb -keyalg RSA -validity 10000 -dname CN=tkb
apksigner sign --ks key.jks --ks-pass pass:tkb123456 --out ThoiGianBieu.apk a.apk
apksigner verify ThoiGianBieu.apk && echo OK
