package mc.purified;

import java.io.*;
import java.nio.file.*;

public final class Native {
    static {
        String os = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT);
        String arch = System.getProperty("os.arch").toLowerCase(java.util.Locale.ROOT);
        String platform = os.contains("win") ? "windows" : os.contains("mac") ? "macos" : "linux";
        String cpu = arch.equals("amd64") || arch.equals("x86_64") ? "x86_64"
            : arch.equals("aarch64") || arch.equals("arm64") ? "aarch64" : arch;
        String filename = System.mapLibraryName("purified_native");
        String resource = "/native/" + platform + "-" + cpu + "/" + filename;
        try (InputStream in = Native.class.getResourceAsStream(resource)) {
            if (in == null) throw new IOException("missing native library: " + resource);
            Path dir = Files.createTempDirectory("purified-mc-");
            Path lib = dir.resolve(filename);
            Files.copy(in, lib, StandardCopyOption.REPLACE_EXISTING);
            lib.toFile().deleteOnExit();
            dir.toFile().deleteOnExit();
            System.load(lib.toAbsolutePath().toString());
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private Native() {}
    public static native boolean key(boolean shift, boolean r, boolean s);
    public static native boolean toggle(int index);
    public static native boolean enabled(int index);
    public static native int count();
}
