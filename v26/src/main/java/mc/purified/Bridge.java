package mc.purified;

/** Client-side entry point for the local TUI bridge. */
public final class Bridge {
    private Bridge() {}
    public static void tick() { TuiBridge.tick(); }
}
