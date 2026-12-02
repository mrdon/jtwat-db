#!/usr/bin/env bash
# Build native, self-contained J-TWAT packages for the current OS with jpackage.
# Each package bundles a trimmed Java runtime, so users don't need Java.
#
#   Linux:   jtwat-db-<ver>-linux-<arch>.tar.gz  (+ .deb / .rpm if the tools exist)
#   macOS:   jtwat-db-<ver>-macos-<arch>.dmg
#   Windows: jtwat-db-<ver>-windows-<arch>.zip   (+ .msi if WiX 3 is installed)
#
# PKG_VERSION sets the version used in file names (e.g. 1.5-db.0.1.0);
# it defaults to the app version in install/version.
#
# Requires a JDK 21+ (jpackage), on PATH or via JAVA_HOME. jpackage cannot
# cross-build, so run this on each target OS (see .github/workflows/release.yml).
set -euo pipefail

cd "$(dirname "$0")"

# Git Bash on Windows: turn C:\... into /c/...
if [[ -n "${JAVA_HOME:-}" ]] && command -v cygpath >/dev/null; then
  JAVA_HOME=$(cygpath -u "$JAVA_HOME")
fi
tool() {
  if [[ -n "${JAVA_HOME:-}" ]]; then echo "$JAVA_HOME/bin/$1"; else echo "$1"; fi
}
JPACKAGE=$(tool jpackage)

ORIG_VERSION=$(tr -d ' \r\n' < install/version)
PKG_VERSION=${PKG_VERSION:-$ORIG_VERSION}

# jpackage needs a numeric version, and installers compare it to decide on
# upgrades. Map <orig>-db.X.Y.Z to <orig>.N with N = X*10000 + Y*100 + Z,
# which keeps the MSI limit (3 fields, last <= 65535) and sorts correctly
# while Y and Z stay below 100.
if [[ "$PKG_VERSION" =~ ^([0-9]+\.[0-9]+)-db\.([0-9]+)\.([0-9]+)\.([0-9]+)$ ]]; then
  N=$(( BASH_REMATCH[2] * 10000 + BASH_REMATCH[3] * 100 + BASH_REMATCH[4] ))
  if (( BASH_REMATCH[3] > 99 || BASH_REMATCH[4] > 99 || N > 65535 )); then
    echo "Version $PKG_VERSION is out of range for the package version scheme" >&2
    exit 1
  fi
  VERSION="${BASH_REMATCH[1]}.$N"
elif [[ "$PKG_VERSION" == "$ORIG_VERSION" ]]; then
  VERSION=$ORIG_VERSION
else
  echo "PKG_VERSION must look like $ORIG_VERSION-db.X.Y.Z (got $PKG_VERSION)" >&2
  exit 1
fi
echo "Package version $PKG_VERSION (installer version $VERSION)"

case "$(uname -s)" in
  Linux*)               OS=linux ;;
  Darwin*)              OS=macos ;;
  MINGW*|MSYS*|CYGWIN*) OS=windows ;;
  *) echo "Unsupported OS: $(uname -s)" >&2; exit 1 ;;
esac
case "$(uname -m)" in
  x86_64|amd64)  ARCH=x64 ;;
  arm64|aarch64) ARCH=arm64 ;;
  *)             ARCH=$(uname -m) ;;
esac

./build.sh

WORK=build/jpackage
OUT=packages
rm -rf "$WORK" "$OUT"
mkdir -p "$WORK/input" "$WORK/out" "$OUT"
cp dist/jtwat.jar packaging/license.txt "$WORK/input/"

NAME=jtwat-db
BASENAME="$NAME-$PKG_VERSION-$OS-$ARCH"

COMMON=(
  --name "$NAME"
  --app-version "$VERSION"
  --vendor "J-TWAT project"
  --description "Java Trade Wars Assistance Tool"
  --copyright "GPL-2.0"
  --input "$WORK/input"
  --main-jar jtwat.jar
  --main-class TWHelp.TWLaunch
  --java-options "-Djtwat.userdata=true"
  --add-modules java.base,java.desktop
  --jlink-options "--strip-debug --no-man-pages --no-header-files --strip-native-commands"
  --dest "$WORK/out"
)

case "$OS" in
  linux)
    ICON=packaging/icons/jtwat.png
    "$JPACKAGE" --type app-image --icon "$ICON" "${COMMON[@]}"
    tar -C "$WORK/out" -czf "$OUT/$BASENAME.tar.gz" "$NAME"

    LINUX_OPTS=(--icon "$ICON" --linux-package-name "$NAME" --linux-shortcut
                --linux-menu-group Game --linux-app-category games
                --license-file packaging/license.txt)
    if command -v dpkg-deb >/dev/null && command -v fakeroot >/dev/null; then
      "$JPACKAGE" --type deb "${LINUX_OPTS[@]}" "${COMMON[@]}"
      # jpackage copies dependency names from the build host. Ubuntu 24.04+
      # names some libs "*t64" (e.g. libasound2t64), which don't exist on
      # older Debian/Ubuntu, so accept either name. Also give the menu entry
      # a readable name.
      DEB_TREE="$WORK/deb-tree"
      fakeroot sh -c "
        dpkg-deb -R '$(ls "$WORK"/out/*.deb)' '$DEB_TREE' &&
        sed -i -E '/^Depends:/ s/([a-z0-9.+-]+)t64/\1t64 | \1/g' '$DEB_TREE/DEBIAN/control' &&
        sed -i 's/^Name=.*/Name=J-TWAT DB/' '$DEB_TREE'/opt/$NAME/lib/*.desktop &&
        dpkg-deb -b '$DEB_TREE' '$OUT/$BASENAME.deb' >/dev/null"
      rm -f "$WORK"/out/*.deb
    else
      echo "Skipping .deb (needs dpkg-deb and fakeroot)"
    fi
    if command -v rpmbuild >/dev/null; then
      "$JPACKAGE" --type rpm "${LINUX_OPTS[@]}" "${COMMON[@]}"
      mv "$WORK"/out/*.rpm "$OUT/$BASENAME.rpm"
    else
      echo "Skipping .rpm (needs rpmbuild)"
    fi
    ;;

  macos)
    "$JPACKAGE" --type dmg --icon packaging/icons/jtwat.icns \
      --mac-package-identifier io.github.mrdon.jtwat-db \
      --license-file packaging/license.txt \
      "${COMMON[@]}"
    mv "$WORK"/out/*.dmg "$OUT/$BASENAME.dmg"
    ;;

  windows)
    ICON=packaging/icons/jtwat.ico
    "$JPACKAGE" --type app-image --icon "$ICON" "${COMMON[@]}"
    # jar writes a standard zip (Compress-Archive in Windows PowerShell 5.1
    # stores backslash paths)
    "$(tool jar)" --create --no-manifest --file "$OUT/$BASENAME.zip" -C "$WORK/out" "$NAME"

    # jpackage in JDK 21 needs WiX 3 (candle.exe/light.exe) for .msi
    if command -v candle.exe >/dev/null || command -v candle >/dev/null; then
      "$JPACKAGE" --type msi --icon "$ICON" \
        --win-per-user-install --win-menu --win-menu-group "J-TWAT DB" \
        --win-shortcut --win-dir-chooser \
        --win-upgrade-uuid 3f6c1d2e-8a4b-4c7e-9d1f-6b2a5e8c0f47 \
        --license-file packaging/license.txt \
        "${COMMON[@]}"
      mv "$WORK"/out/*.msi "$OUT/$BASENAME.msi"
    else
      echo "Skipping .msi (needs WiX 3 on PATH)"
    fi
    ;;
esac

echo
echo "Packages:"
ls -l "$OUT"
