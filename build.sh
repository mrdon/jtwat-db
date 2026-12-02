#!/usr/bin/env bash
# Build J-TWAT into a single runnable jar: dist/jtwat.jar
#
# Requires a JDK 17+ (javac + jar) on PATH or JAVA_HOME.
set -euo pipefail

cd "$(dirname "$0")"

# Git Bash on Windows: turn C:\... into /c/...
if [[ -n "${JAVA_HOME:-}" ]] && command -v cygpath >/dev/null; then
  JAVA_HOME=$(cygpath -u "$JAVA_HOME")
fi
if [[ -n "${JAVA_HOME:-}" ]]; then
  JAVAC="$JAVA_HOME/bin/javac"
  JAR="$JAVA_HOME/bin/jar"
else
  JAVAC=javac
  JAR=jar
fi

BUILD=build
DIST=dist
LIBS=(jta20.jar JSX.jar bsf.jar)

rm -rf "$BUILD" "$DIST"
mkdir -p "$BUILD/classes" "$DIST"

# 1. Unpack third-party libs first, so the project's own (patched) copies of
#    de.mud.jta.* classes overwrite the stock JTA ones below.
for lib in "${LIBS[@]}"; do
  (cd "$BUILD/classes" && "$JAR" xf "../../$lib")
done
rm -rf "$BUILD/classes/META-INF"

# 2. Compile project sources. The native BSF4Rexx bits under bin/ are not Java.
find . -name '*.java' -not -path "./$BUILD/*" -not -path './bin/*' > "$BUILD/sources.txt"
"$JAVAC" -nowarn -encoding ISO-8859-1 --release 17 \
  -cp "$BUILD/classes" \
  -d "$BUILD/classes" \
  @"$BUILD/sources.txt"

# 3. Resources loaded from the classpath. Files under defaults/ are copied
#    into the user's data directory on first run (see TWHelp/AppPaths.java).
cp jtwat.conf default.conf install/jtwat.jpg install/version "$BUILD/classes/"
mkdir -p "$BUILD/classes/defaults"
cp packaging/defaults/jtwat.conf proxy.properties .jtwataddresses "$BUILD/classes/defaults/"
mkdir -p "$BUILD/classes/com/ibm/bsf"
cp com/ibm/bsf/Languages.properties "$BUILD/classes/com/ibm/bsf/"

# 4. Package.
"$JAR" --create --file "$DIST/jtwat.jar" --main-class TWHelp.TWLaunch -C "$BUILD/classes" .
cp license.txt "$DIST/"

echo "Built $DIST/jtwat.jar — run with: java -jar $DIST/jtwat.jar"
