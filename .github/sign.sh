#!/usr/bin/env bash
set -euo pipefail
umask 077
tools=$(dirname "$(find "$ANDROID_HOME/build-tools" -name apksigner | sort -V | tail -1)")
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
printf '%s' "$KEYSTORE_BASE64" | base64 --decode > "$work/upload.jks"
printf '%s' "$APK_KEYSTORE_BASE64" | base64 --decode > "$work/apk.jks"
unset KEYSTORE_BASE64 APK_KEYSTORE_BASE64

# Keep bundle-level metadata. Only remove the file that would ship in the APK.
bundle=app/build/outputs/bundle/release/app-release.aab
cp "$bundle" "$work/small.aab"
if zip -d "$work/small.aab" base/root/META-INF/com/android/build/gradle/app-metadata.properties &&
   java -jar "$RUNNER_TEMP/bundletool.jar" validate --bundle="$work/small.aab"; then
    cp "$work/small.aab" "$bundle"
fi
jarsigner -keystore "$work/upload.jks" -storepass:env KEYSTORE_PASSWORD -keypass:env KEY_PASSWORD "$bundle" "$KEY_ALIAS"
jarsigner -verify "$bundle" | tee "$work/bundle.txt"
grep -q 'jar verified' "$work/bundle.txt"
java -jar "$RUNNER_TEMP/bundletool.jar" validate --bundle="$bundle"
keytool -printcert -jarfile "$bundle" | tee "$work/cert.txt"
grep -q '4096-bit RSA key' "$work/cert.txt"
fingerprint=$(keytool -list -v -keystore "$work/upload.jks" -storepass:env KEYSTORE_PASSWORD -alias "$KEY_ALIAS" | awk '/SHA256:/{print $2}')
test -n "$fingerprint"
grep -F "$fingerprint" "$work/cert.txt"
echo "Verified AAB with RSA upload certificate SHA-256 $fingerprint" >> "$GITHUB_STEP_SUMMARY"

for ref in b08f741 1562443 db07a5f; do
    python .github/repack.py "$RUNNER_TEMP/$ref/app/build/outputs/apk/release/app-release-unsigned.apk" "$work/$ref.zip"
    "$tools/zipalign" -f 4 "$work/$ref.zip" "$work/$ref-aligned.zip"
    java -cp "$tools/lib/apksigner.jar" .github/Sign.java "$work/apk.jks" "$work/$ref-aligned.zip" "$work/$ref.apk"
    python .github/compact.py "$work/$ref.apk"
    "$tools/apksigner" verify "$work/$ref.apk"
    stat --format="$ref %s bytes" "$work/$ref.apk" | tee -a "$GITHUB_STEP_SUMMARY"
done

dir=app/build/outputs/apk/release
mv "$dir/app-release-unsigned.apk" "$work/base.apk"
python .github/repack.py "$work/base.apk" "$work/repacked.apk"
# Only retain shorter resources when Android can still inflate both XML files.
"$tools/aapt2" optimize --collapse-resource-names --shorten-resource-paths -o "$work/optimized.apk" "$work/base.apk"
python .github/repack.py "$work/optimized.apk" "$work/candidate.apk"
stat --format='%n %s bytes' "$work/repacked.apk" "$work/candidate.apk"
if [[ $(stat -c%s "$work/candidate.apk") -lt $(stat -c%s "$work/repacked.apk") &&
      $(unzip -Z1 "$work/candidate.apk" | grep -c '^res/.*[.]xml$') == 2 ]] &&
   cmp <(unzip -p "$work/base.apk" classes.dex) <(unzip -p "$work/candidate.apk" classes.dex); then
    mv "$work/candidate.apk" "$work/repacked.apk"
fi
"$tools/zipalign" -f 4 "$work/repacked.apk" "$work/aligned.apk"
out="$dir/app-release.apk"
java -cp "$tools/lib/apksigner.jar" .github/Sign.java "$work/apk.jks" "$work/aligned.apk" "$out"
python .github/compact.py "$out"
"$tools/zipalign" -c 4 "$out"
"$tools/apksigner" verify --print-certs --verbose "$out" | tee "$work/verify.txt"
grep -q 'Verified using v2 scheme .*: true' "$work/verify.txt"
grep -q 'key algorithm: EC' "$work/verify.txt"
grep -q 'key size (bits): 256' "$work/verify.txt"
cat "$work/verify.txt" >> "$GITHUB_STEP_SUMMARY"
echo "signed=true" >> "$GITHUB_OUTPUT"
