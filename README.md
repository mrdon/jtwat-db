# J-TWAT (modernized build)

J-TWAT ("Java Trade Wars Assistance Tool") is a Trade Wars 2002 helper built on
the Java Telnet Application (JTA 2.0). Original source: CVS HEAD from
https://sourceforge.net/projects/j-twat/ (circa 2001–2002, Java 1.3).

## Build & run (Java 17+)

    ./build.sh                 # needs a JDK (javac/jar), or set JAVA_HOME
    cd dist && java -jar jtwat.jar

`dist/` contains the self-contained `jtwat.jar` plus the files the app reads
from its working directory (`jtwat.conf`, `proxy.properties`, `version`, ...).
Output is logged to `jtwat.log`; run with `-DnoRedirect=true` to log to the console.

To auto-connect on start, set `Socket.host` / `Socket.port` in `dist/jtwat.conf`.

## Changes from the original

- Renamed identifiers named `enum` (a keyword since Java 5).
- Removed the unused `java.io.SplitOutputStream` (packages under `java.*`
  are illegal since Java 9 modules).
- Replaced the Windows `.bat`/ant+jikes build with `build.sh` producing a
  single runnable jar.
- The startup auto-updater (unauthenticated HTTP download from the defunct
  j-twat.sourceforge.net) only runs with `-update`; `proxy.properties` is optional.
- Dropped two script classes referenced in `TW.java` but never committed
  (`TestScript2`, `KillPorts`).
- Fixed the terminal treating the logical `Monospaced` font as missing.

The REXX scripting bridge (`bin/*.dll`) is Windows-only native code and is not
built.
