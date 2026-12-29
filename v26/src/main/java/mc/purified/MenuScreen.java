package mc.purified;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MenuScreen extends Screen {
    private int selected;
    private boolean up, down, left, right, enter, tabDown;
    private boolean qolCategory;
    private static final int BG = 0xF014171D, PANEL = 0xFF202630;
    private static final int ACCENT = 0xFF8EF0B6, TEXT = 0xFFE2E8EF, MUTED = 0xFF9BA9B5;

    public MenuScreen() { super(Component.literal("purified-mc")); }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void tick() {
        if (minecraft == null) return;
        boolean u = Client.key(82), d = Client.key(81), l = Client.key(80), r = Client.key(79);
        boolean e = Client.key(40), t = Client.key(43);
        int count = qolCategory ? 33 : 40;
        if (u && !up) selected = Math.floorMod(selected - 2, count);
        if (d && !down) selected = Math.floorMod(selected + 2, count);
        if (l && !left) selected = Math.max(0, selected - 1);
        if (r && !right) selected = Math.min(count - 1, selected + 1);
        if (t && !tabDown) { qolCategory = !qolCategory; selected = 0; }
        if (e && !enter) Native.toggle(moduleIndex(selected));
        up = u; down = d; left = l; right = r; enter = e; tabDown = t;
    }

    private int moduleIndex(int selectedIndex) { return qolCategory ? (selectedIndex < 24 ? 29 + selectedIndex : 64 + selectedIndex - 24) : (selectedIndex < 29 ? selectedIndex : 53 + selectedIndex - 29); }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft == null) return;
        int w = Math.min(500, width - 16), h = Math.min(350, height - 12);
        int x = (width - w) / 2, y = (height - h) / 2;
        g.fill(0, 0, width, height, 0x99000000);
        g.fill(x, y, x + w, y + h, BG);
        g.outline(x, y, w, h, 0xFF56736A);
        g.fill(x + 1, y + 1, x + w - 1, y + 25, PANEL);
        g.text(minecraft.font, "purified-mc // rust JNI", x + 9, y + 8, ACCENT);
        g.text(minecraft.font, qolCategory ? "QOL 33" : "CHEATS 40", x + w - 80, y + 8, MUTED);
        g.text(minecraft.font, "tab: category", x + 9, y + 31, MUTED);
        int count = qolCategory ? 33 : 40;
        int page = selected / 20, rows = 10;
        g.text(minecraft.font, "page " + (page + 1) + "/" + ((count + 19) / 20), x + w - 75, y + 31, MUTED);
        for (int j = page * 20; j < Math.min(count, (page + 1) * 20); j++) {
            int col = (j % 20) / rows, row = j % rows;
            int xx = x + 10 + col * ((w - 20) / 2), yy = y + 51 + row * 17;
            int index = moduleIndex(j);
            if (selected == j) g.fill(xx - 3, yy - 2, xx + (w - 20) / 2 - 8, yy + 14, 0xFF345644);
            boolean on = Native.enabled(index);
            String label = (on ? "[on] " : "[off] ") + Modules.ALL[index].name();
            g.text(minecraft.font, label, xx, yy, on ? ACCENT : TEXT);
        }
        g.text(minecraft.font, "arrows: select   enter: toggle   esc: close", x + 9, y + h - 16, MUTED);
    }
}