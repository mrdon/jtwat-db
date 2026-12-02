package TWHelp;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Resolves where J-TWAT keeps its config, logs and saved data.
 *
 * <ul>
 *   <li>{@code -Djtwat.home=<dir>}: use that directory.</li>
 *   <li>{@code -Djtwat.userdata=true} (set by the native launchers): use the
 *       platform's per-user application data directory.</li>
 *   <li>Otherwise: the folder containing jtwat.jar (like the original install
 *       folder), or the current directory when run from loose classes.</li>
 * </ul>
 *
 * Default config files bundled in the jar under {@code /defaults/} are copied
 * into the data directory the first time they are needed.
 */
public final class AppPaths
{
    private static final String[] SEEDED_FILES = {
        "jtwat.conf", "proxy.properties", ".jtwataddresses"
    };

    private static File dataDir;

    private AppPaths() {}

    public static synchronized File dataDir()
    {
        if (dataDir == null)
        {
            dataDir = resolveDataDir();
            dataDir.mkdirs();
            for (String name : SEEDED_FILES)
                seed(name);
        }
        return dataDir;
    }

    /** A file inside the data directory. */
    public static File file(String name)
    {
        return new File(dataDir(), name);
    }

    /** Path of a file inside the data directory, as a String. */
    public static String path(String name)
    {
        return file(name).getPath();
    }

    private static File resolveDataDir()
    {
        String home = System.getProperty("jtwat.home");
        if (home != null && !home.isEmpty())
            return new File(home);

        if (!Boolean.getBoolean("jtwat.userdata"))
            return jarDir();

        String os = System.getProperty("os.name", "").toLowerCase();
        String userHome = System.getProperty("user.home");
        if (os.startsWith("windows"))
        {
            String appData = System.getenv("APPDATA");
            return new File(appData != null ? appData : userHome, "J-TWAT");
        }
        if (os.startsWith("mac"))
            return new File(userHome, "Library/Application Support/J-TWAT");

        String xdg = System.getenv("XDG_DATA_HOME");
        if (xdg != null && !xdg.isEmpty())
            return new File(xdg, "j-twat");
        return new File(userHome, ".local/share/j-twat");
    }

    private static File jarDir()
    {
        try
        {
            File code = new File(AppPaths.class.getProtectionDomain()
                                 .getCodeSource().getLocation().toURI());
            if (code.isFile())
                return code.getAbsoluteFile().getParentFile();
        }
        catch (Exception e)
        {
            // fall through
        }
        return new File(System.getProperty("user.dir"));
    }

    private static void seed(String name)
    {
        File target = new File(dataDir, name);
        if (target.exists())
            return;
        try (InputStream in = AppPaths.class.getResourceAsStream("/defaults/" + name))
        {
            if (in == null)
                return;
            try (OutputStream out = new FileOutputStream(target))
            {
                in.transferTo(out);
            }
        }
        catch (IOException e)
        {
            System.err.println("Could not create default " + target + ": " + e);
        }
    }
}
