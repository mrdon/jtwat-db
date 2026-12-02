# J-TWAT DB

**J-TWAT DB** is a fork of [J-TWAT](https://sourceforge.net/projects/j-twat/), the Java TradeWars 2002 helper from 2001–2002. It is a telnet client that reads the game as you play: it records sectors, warps and ports in a database, draws a map, and runs trading and exploring scripts for you.

This fork only makes it run on modern Linux, macOS and Windows, with no Java install needed. It adds no game features.

![J-TWAT connected to a game: sector display, quick stats and the status bar](docs/images/main.png)

## Download and run

Get a package from the [releases page](https://github.com/mrdon/jtwat-db/releases). Each one includes its own Java runtime.

| OS | Download | Notes |
|---|---|---|
| Windows | `.msi` installer, or `.zip` (run `jtwat-db\jtwat-db.exe`) | Unsigned: on "Windows protected your PC", click **More info → Run anyway**. |
| macOS | `.dmg`: `arm64` for Apple Silicon, `x64` for Intel | Unsigned: the first launch is blocked. Click **Open Anyway** in **System Settings → Privacy & Security**. |
| Linux | `.deb`, `.rpm`, or `.tar.gz` (run `jtwat-db/bin/jtwat-db`) | The `.deb` and `.rpm` add a Games menu entry. |

Then use **File → Connect...** and add your game server. The bundled address book is from 2002, so most of its entries are long gone.

## What it does

- **Terminal with a game parser.** Every sector display, port report and quick-stats screen updates the game database and the status bar.
- **Sector map.** **Show Map** draws the warps you know around your sector. Your sector is magenta, explored sectors are green and unexplored ones red, with port types next to each sector.
- **Scripts.** Pick one from the list and press **RUN**: movement, port-pair and SST/SSM trading, colonizing, e-probe and ship exploring, photon and planet tools, and more.
- **Analyses.** Port pairs, evil pairs, bust, SSS, dead-end, bubble and nearest-fighter searches, plus a custom sector filter.
- **Also:** macros, a chat window, session logging, saving and opening game databases, and a proxy for sharing the session with another telnet client.

| Sector map | Built-in scripts |
|---|---|
| ![Sector map with explored, unexplored and current sectors](docs/images/map.png) | ![The script list](docs/images/scripts.png) |

## Your data

Settings, the address book, macros and `jtwat.log` are kept per user:

- **Windows:** `%APPDATA%\J-TWAT`
- **macOS:** `~/Library/Application Support/J-TWAT`
- **Linux:** `~/.local/share/j-twat` (or `$XDG_DATA_HOME/j-twat`)

`jtwat.conf` there holds your overrides. For example, set `Socket.host` and `Socket.port` to connect on start-up. Save game databases with **File → Save Game**.

## Try it without a game server

`tools/demo-server.py` is a fake server that replays a short flight through a dozen sectors, enough to fill in the map and status bar. It isn't a game: it answers only a few keys. The screenshots above were taken with it.

    python3 tools/demo-server.py        # listens on localhost:2002

Then connect to `localhost` port `2002`.

## Build from source

Needs a JDK 21+ (`javac`, `jar`, `jpackage`).

    ./build.sh                  # dist/jtwat.jar; run with java -jar dist/jtwat.jar
    ./package.sh                # native packages for this OS, in packages/

Run from the jar, it keeps its files next to `jtwat.jar` instead of the per-user
folder. `-Djtwat.home=<dir>` overrides the data folder, and `-DnoRedirect=true`
logs to the console instead of `jtwat.log`.

Pushing a tag like `v1.5-db.0.1.0` makes CI build every platform and publish a release. The version is the original's (1.5), followed by this fork's own number.

## Changes from the original

- Builds and runs on Java 21: renamed `enum` identifiers, removed a class placed in `java.io`, and replaced the ant/jikes/`.bat` build with `build.sh`.
- Native packages with a bundled runtime, and data kept in a per-user folder.
- The old auto-updater downloaded code over plain HTTP from a site that is gone. It now runs only with `-update`.

**Known issues:** **Debug → Submit a Bug / Feature Request** and the updater point at dead SourceForge pages. The REXX scripting bridge needs Windows-only DLLs and isn't built.

## License

GPL, as the original (the JTA terminal parts are GPL v2 or later). See `license.txt`.
