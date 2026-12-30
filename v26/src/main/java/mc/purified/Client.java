package mc.purified;

import java.nio.ByteBuffer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLKeyboard;

public final class Client implements ClientModInitializer {
    static boolean key(int scancode) {
        ByteBuffer keys = SDLKeyboard.SDL_GetKeyboardState();
        return keys != null && scancode >= 0 && scancode < keys.limit() && keys.get(scancode) != 0;
    }

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Features.tick(mc);
            MovementExtras.tick(mc);
            TuiBridge.tick();
            boolean pressed = Native.key(key(229), key(21), key(22));
            if (pressed && mc.level != null) {
                if (mc.gui.screen() instanceof MenuScreen) mc.setScreenAndShow(null);
                else if (mc.gui.screen() == null) mc.setScreenAndShow(new MenuScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("purified_mc", "module_hud"),
            (graphics, delta) -> drawHud(graphics));
    }

    private static void drawHud(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        int leftY = 6, rightY = 6;
        for (int i = 0; i < Modules.ALL.length; i++) {
            if (!Native.enabled(i) || !Modules.ALL[i].category().equals("qol")) continue;
            String value = Modules.value(i, mc);
            if (value == null) continue;
            String line = Modules.ALL[i].name() + ": " + value;
            if (line.length() > 38) line = line.substring(0, 35) + "...";
            int x = i < 41 ? 5 : 260;
            int y;
            if (x == 5) { y = leftY; leftY += 12; } else { y = rightY; rightY += 12; }
            int width = mc.font.width(line);
            graphics.fill(x - 2, y - 2, x + width + 3, y + 10, 0xB0181B22);
            graphics.text(mc.font, line, x, y, 0xFFB8F5D1);
        }
        Features.draw(graphics, mc);
    }
}