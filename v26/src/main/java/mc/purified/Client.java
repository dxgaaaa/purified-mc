package mc.purified;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLKeyboard;
import java.nio.ByteBuffer;

public final class Client implements ClientModInitializer {
    static boolean key(int scancode) {
        ByteBuffer keys = SDLKeyboard.SDL_GetKeyboardState();
        return keys != null && scancode >= 0 && scancode < keys.limit()
            && keys.get(scancode) != 0;
    }

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Features.tick(mc);
            boolean pressed = Native.key(key(229), key(21), key(22));
            if (pressed && mc.level != null) {
                if (mc.gui.screen() instanceof MenuScreen) mc.setScreenAndShow(null);
                else if (mc.gui.screen() == null) mc.setScreenAndShow(new MenuScreen());
            }
        });
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("purified_mc", "module_hud"),
            (graphics, delta) -> drawHud(graphics)
        );
    }

    private static void drawHud(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        for (int i = 0; i < Modules.ALL.length; i++) {
            if (!Native.enabled(i)) continue;
            String value = Modules.value(i, mc);
            if (value == null) continue;
            String line = Modules.ALL[i].name() + ": " + value;
            if (line.length() > 36) line = line.substring(0, 33) + "...";
            int col = i < 26 ? 0 : 1;
            int row = i < 26 ? i : i - 26;
            int x = 5 + col * 255;
            int y = 6 + row * 12;
            int width = mc.font.width(line);
            graphics.fill(x - 2, y - 2, x + width + 3, y + 10, 0xB0181B22);
            graphics.text(mc.font, line, x, y, 0xFFB8F5D1);
        }
        Features.draw(graphics, mc);
    }
}
