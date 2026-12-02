#!/usr/bin/env bash
# Build J-TWAT into a single runnable jar: dist/jtwat.jar
#
# Requires a JDK 17+ (javac + jar) on PATH or JAVA_HOME.
set -euo pipefail

cd "$(dirname "$0")"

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

# 3. Resources loaded from the classpath.
cp jtwat.conf default.conf install/jtwat.jpg "$BUILD/classes/"
mkdir -p "$BUILD/classes/com/ibm/bsf"
cp com/ibm/bsf/Languages.properties "$BUILD/classes/com/ibm/bsf/"

# 4. Package.
"$JAR" --create --file "$DIST/jtwat.jar" --main-class TWHelp.TWLaunch -C "$BUILD/classes" .

# 5. Runtime files that are read from the working directory.
cp jtwat.conf proxy.properties license.txt .jtwataddresses "$DIST/"
cp install/version install/jtwat.jpg install/changes "$DIST/"

echo "Built $DIST/jtwat.jar — run with: cd $DIST && java -jar jtwat.jar"
