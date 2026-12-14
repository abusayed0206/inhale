#!/usr/bin/env bash
# Strip DEX debug data before loading secrets and check that instructions survive the round trip.
set -euo pipefail
dir="$RUNNER_TEMP/smali"
mkdir -p "$dir/lib"
while read -r hash path; do
    jar="$dir/lib/${path##*/}"
    curl -fsSL --retry 3 "https://repo.maven.apache.org/maven2/$path" -o "$jar"
    echo "$hash  $jar" | sha256sum -c -
done < tools/smali.sha256

unzip -p app/build/outputs/apk/release/app-release-unsigned.apk classes.dex > "$dir/original.dex"
disassemble() {
    java -cp "$dir/lib/*" org.jf.baksmali.Main disassemble --api 24 --debug-info false "$1" -o "$2"
}
disassemble "$dir/original.dex" "$dir/before"
java -cp "$dir/lib/*" org.jf.smali.Main assemble --api 24 "$dir/before" -o "$dir/classes.dex"
disassemble "$dir/classes.dex" "$dir/after"
diff -ru "$dir/before" "$dir/after"
