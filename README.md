# J-TWAT DB

**J-TWAT DB** is a fork of [J-TWAT](https://sourceforge.net/projects/j-twat/)
("Java Trade Wars Assistance Tool"), a TradeWars 2002 helper built on the Java
Telnet Application (JTA 2.0). Its purpose is narrow: make J-TWAT run on modern
systems (Linux, macOS and current Windows) while changing as little as
possible. The code comes from the original CVS HEAD (circa 2001–2002, Java 1.3).

## Download and run

Packages are on the [releases page](https://github.com/mrdon/jtwat-db/releases).
Each one includes its own Java runtime, so you don't need Java installed.

- **Windows:** unzip `jtwat-db-…-windows-x64.zip` and run `jtwat-db\jtwat-db.exe`,
  or install the `.msi`. The builds are unsigned, so SmartScreen may say
  "Windows protected your PC": click **More info → Run anyway**.
- **macOS:** open the `.dmg` (`arm64` for Apple Silicon, `x64` for Intel) and
  drag `jtwat-db` to Applications. The app is unsigned: the first time, macOS
  will refuse to open it. Go to **System Settings → Privacy & Security** and
  click **Open Anyway**, or run `xattr -dr com.apple.quarantine /Applications/jtwat-db.app`.
- **Linux:** install the `.deb` (`sudo apt install ./jtwat-db-…-linux-x64.deb`)
  or the `.rpm` and run "J-TWAT DB" from the Games menu, or unpack the
  `.tar.gz` and run `jtwat-db/bin/jtwat-db`.

Settings, the address book, macros and `jtwat.log` are kept per user:

| OS | Data folder |
|---|---|
| Windows | `%APPDATA%\J-TWAT` |
| macOS | `~/Library/Application Support/J-TWAT` |
| Linux | `~/.local/share/j-twat` (or `$XDG_DATA_HOME/j-twat`) |

To auto-connect on start, set `Socket.host` / `Socket.port` in `jtwat.conf`
in that folder.

## Build from source

Needs a JDK 21+ (`javac`, `jar`, `jpackage`), on `PATH` or via `JAVA_HOME`.

    ./build.sh                   # dist/jtwat.jar (needs Java to run)
    java -jar dist/jtwat.jar     # keeps its files in the current directory

    ./package.sh                 # native packages for this OS, in packages/

`jpackage` can't cross-build, so `package.sh` only builds for the OS it runs on.
The `packages` GitHub Actions workflow runs it on Linux (x64, arm64), Windows
and macOS (arm64, x64). Pushing a tag such as `v1.5-db.0.1.0` publishes the
results as a GitHub Release. The version is the original's (1.5), followed by
this fork's own number.

Options: `-Djtwat.home=<dir>` overrides the data folder, and
`-DnoRedirect=true` logs to the console instead of `jtwat.log`.

## Changes from the original

- Renamed identifiers named `enum` (a keyword since Java 5).
- Removed the unused `java.io.SplitOutputStream` (packages under `java.*`
  are illegal since Java 9 modules).
- Replaced the Windows `.bat`/ant+jikes build with `build.sh` (one runnable
  jar) and `package.sh` (native packages with a bundled runtime).
- Config, logs and saved data go to a per-user folder in the packaged app
  (`TWHelp/AppPaths.java`); default config files are created there on first run.
- The startup auto-updater (unauthenticated HTTP download from the defunct
  j-twat.sourceforge.net) only runs with `-update`; `proxy.properties` is optional.
- Dropped two script classes referenced in `TW.java` but never committed
  (`TestScript2`, `KillPorts`).
- Fixed the terminal treating the logical `Monospaced` font as missing.

The REXX scripting bridge (`bin/*.dll`) is Windows-only native code and is not
built.

## License

GPL, as the original (the JTA parts are GPL v2 or later). See `license.txt`.
