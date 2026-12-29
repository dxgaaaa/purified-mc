package mc.purified;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MenuScreen extends Screen {
    private static final int BG = 0xF014171D, PANEL = 0xFF202630, LINE = 0xFF52616B;
    private static final int ACCENT = 0xFF8EF0B6, TEXT = 0xFFE2E8EF, MUTED = 0xFF9BA9B5;
    private int left, top, panelWidth, rowHeight, page;
    private String category = "cheat";
    private static final int PER_PAGE = 10;

    public MenuScreen() { super(Text.literal("purified-mc")); }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000);
        panelWidth = Math.min(520, width - 16);
        int panelHeight = Math.min(340, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        rowHeight = Math.max(10, (panelHeight - 75) / PER_PAGE);
        ctx.fill(left, top, left + panelWidth, top + panelHeight, BG);
        ctx.drawBorder(left, top, panelWidth, panelHeight, LINE);
        ctx.fill(left + 1, top + 1, left + panelWidth - 1, top + 25, PANEL);
        ctx.drawTextWithShadow(textRenderer, "purified-mc // client", left + 9, top + 8, ACCENT);
        ctx.drawTextWithShadow(textRenderer, "v0.2", left + panelWidth - 34, top + 8, MUTED);
        tab(ctx, "cheat", 8, mouseX, mouseY);
        tab(ctx, "qol", 92, mouseX, mouseY);
        int start = category.equals("cheat") ? 0 : 10;
        for (int j = 0; j < PER_PAGE; j++) {
            int i = start + j;
            int y = top + 52 + j * rowHeight;
            boolean hover = mouseX >= left + 5 && mouseX < left + panelWidth - 5 && mouseY >= y && mouseY < y + rowHeight;
            if (hover) ctx.fill(left + 5, y, left + panelWidth - 5, y + rowHeight, PANEL);
            String state = Client.enabled(i) ? "[on] " : "[off]";
            ctx.drawTextWithShadow(textRenderer, state + " " + Modules.ALL[i].name(), left + 10, y + 1, Client.enabled(i) ? ACCENT : TEXT);
            if (panelWidth > 330) {
                String desc = Modules.ALL[i].description();
                ctx.drawTextWithShadow(textRenderer, desc, left + panelWidth / 2, y + 1, MUTED);
            }
        }
        ctx.drawTextWithShadow(textRenderer, "click to toggle | right shift / r+s | esc", left + 9, top + panelHeight - 15, MUTED);
    }
    private void tab(DrawContext ctx, String name, int offset, int mx, int my) {
        int x = left + offset, y = top + 29;
        ctx.fill(x, y, x + 78, y + 17, category.equals(name) ? 0xFF345644 : PANEL);
        ctx.drawTextWithShadow(textRenderer, name, x + 6, y + 4, category.equals(name) ? ACCENT : TEXT);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return super.mouseClicked(x, y, button);
        if (x >= left + 8 && x < left + 86 && y >= top + 29 && y < top + 46) { category = "cheat"; return true; }
        if (x >= left + 92 && x < left + 170 && y >= top + 29 && y < top + 46) { category = "qol"; return true; }
        if (x >= left + 5 && x < left + panelWidth - 5 && y >= top + 52 && y < top + 52 + PER_PAGE * rowHeight) {
            int i = (category.equals("cheat") ? 0 : 10) + (int)((y - top - 52) / rowHeight);
            Client.toggle(i);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
