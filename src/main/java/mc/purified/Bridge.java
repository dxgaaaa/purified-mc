package mc.purified;

/** Version adapter for the shared local TUI bridge. */
public final class Bridge {
    private Bridge() {}
    public static void tick() { TuiBridge.tick("1.21.4"); }
}
