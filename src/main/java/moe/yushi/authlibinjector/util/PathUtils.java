package moe.yushi.authlibinjector.util;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Provides utility methods for self path operations.
 */
public final class PathUtils {
    // util class, no instance
    private PathUtils() { }

    private static final String DATA_DIRECTORY = "authlib-injector";

    private static final Path dataPath = Paths.get(DATA_DIRECTORY);

    public static Path getChild(String other) { return dataPath.resolve(other); }
}
