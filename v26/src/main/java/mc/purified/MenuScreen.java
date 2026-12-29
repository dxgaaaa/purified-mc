package mc.purified;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MenuScreen extends Screen {
    private int selected;
    private boolean up, down, left, right, enter, tabDown;
    private boolean qolCategory;
    private static final int BG = 0xF014171D;
    private static final int PANEL = 0xFF202630;
    private static final int ACCENT = 0xFF8EF0B6;
    private static final int TEXT = 0xFFE2E8EF;
    private static final int MUTED = 0xFF9BA9B5;

    public MenuScreen() { super(Component.literal("purified-mc")); }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void tick() {
        if (minecraft == null) return;
        boolean u = Client.key(82), d = Client.key(81);
        boolean l = Client.key(80), r = Client.key(79);
        boolean e = Client.key(40), t = Client.key(43);
        int count = qolCategory ? 24 : 29;
        if (u && !up) selected = Math.floorMod(selected - 2, count);
        if (d && !down) selected = Math.floorMod(selected + 2, count);
        if (l && !left) selected = Math.max(0, selected - 1);
        if (r && !right) selected = Math.min(count - 1, selected + 1);
        if (t && !tabDown) { qolCategory = !qolCategory; selected = 0; }
        if (e && !enter) Native.toggle(moduleIndex(selected));
        up = u; down = d; left = l; right = r; enter = e; tabDown = t;
    }

    private int moduleIndex(int selectedIndex) {
        if (qolCategory) return 26 + selectedIndex;
        return selectedIndex < 26 ? selectedIndex : 50 + selectedIndex - 26;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft == null) return;
        int w = Math.min(470, width - 16), h = Math.min(310, height - 12);
        int x = (width - w) / 2, y = (height - h) / 2;
        g.fill(0, 0, width, height, 0x99000000);
        g.fill(x, y, x + w, y + h, BG);
        g.outline(x, y, w, h, 0xFF56736A);
        g.fill(x + 1, y + 1, x + w - 1, y + 25, PANEL);
        g.text(minecraft.font, "purified-mc // rust JNI", x + 9, y + 8, ACCENT);
        g.text(minecraft.font, qolCategory ? "QOL 24" : "CHEATS 29", x + w - 80, y + 8, MUTED);
        g.text(minecraft.font, "tab: category", x + 9, y + 31, MUTED);
        int count = qolCategory ? 24 : 29;
        int rows = (count + 1) / 2;
        for (int j = 0; j < count; j++) {
            int col = j / rows, row = j % rows;
            int xx = x + 10 + col * ((w - 20) / 2);
            int yy = y + 51 + row * 15;
            int index = moduleIndex(j);
            if (selected == j) g.fill(xx - 3, yy - 2, xx + (w - 20) / 2 - 8, yy + 13, 0xFF345644);
            boolean on = Native.enabled(index);
            String label = (on ? "[on] " : "[off] ") + Modules.ALL[index].name();
            g.text(minecraft.font, label, xx, yy, on ? ACCENT : TEXT);
        }
        g.text(minecraft.font, "up/down/left/right: select   enter: toggle   esc: close",
            x + 9, y + h - 16, MUTED);
    }
}
