package mc.purified;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

/** Local file bridge. Called on the client tick thread only. */
public final class TuiBridge {
    
    private static int ticks;
    private static void write(Path target, String value) throws IOException {
        Path tmp = Files.createTempFile(target.getParent(), "snapshot-", ".tmp");
        Files.writeString(tmp, value, StandardCharsets.UTF_8);
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
    public static void tick(String version) {
        if (!version.equals("1.21.4") && !version.equals("26.3")) return;
        Path DIR = Path.of(System.getProperty("user.home"), ".purified-mc", version);
        try {
            Files.createDirectories(DIR);
            Path command = DIR.resolve("command");
            if (Files.exists(command)) {
                String[] parts = Files.readString(command).trim().split(" ");
                Files.deleteIfExists(command);
                if (parts.length == 2 && parts[0].equals("esp") &&
                    (parts[1].equals("on") || parts[1].equals("off"))) {
                    boolean desired = parts[1].equals("on");
                    for (int i = 9; i < 24; i++)
                        if (Native.enabled(i) != desired) Native.toggle(i);
                } else if (parts.length == 2) {
                    try {
                        int index = Integer.parseInt(parts[0]);
                        if (index >= 0 && index < Modules.ALL.length &&
                            (parts[1].equals("on") || parts[1].equals("off"))) {
                            boolean desired = parts[1].equals("on");
                            if (Native.enabled(index) != desired) Native.toggle(index);
                        }
                    } catch (NumberFormatException ignored) {}
                }
                ticks = 0;
            }
            if (ticks++ % 10 == 0) {
                StringBuilder out = new StringBuilder();
                for (int i = 0; i < Modules.ALL.length; i++) {
                    var m = Modules.ALL[i];
                    out.append(i).append('\t').append(Native.enabled(i) ? "on" : "off")
                       .append('\t').append(m.category()).append('\t').append(m.name())
                       .append('\t').append(m.description()).append('\n');
                }
                write(DIR.resolve("modules.tsv"), out.toString());
            }
        } catch (IOException ignored) {
            // A missing or unwritable bridge directory must not stop the game.
        }
    }
    private TuiBridge() {}
}
