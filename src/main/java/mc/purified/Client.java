package mc.purified;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class Client implements ClientModInitializer {
    public static boolean enabled(int i) { return Native.enabled(i); }
    public static void toggle(int i) { Native.toggle(i); }

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Features.tick(client);
            MovementExtras.tick(client);
            Bridge.tick();
            long window=client.getWindow().getHandle();
            boolean pressed=Native.key(key(window,GLFW.GLFW_KEY_RIGHT_SHIFT),key(window,GLFW.GLFW_KEY_R),key(window,GLFW.GLFW_KEY_S));
            if(pressed&&client.world!=null){
                if(client.currentScreen instanceof MenuScreen)client.setScreen(null);
                else if(client.currentScreen==null)client.setScreen(new MenuScreen());
            }
        });
        HudRenderCallback.EVENT.register((ctx,tick)->drawHud(ctx,MinecraftClient.getInstance()));
        WorldRenderEvents.AFTER_ENTITIES.register(Features::renderWorld);
    }
    private static boolean key(long window,int code){return GLFW.glfwGetKey(window,code)==GLFW.GLFW_PRESS;}
    private static void drawHud(DrawContext ctx,MinecraftClient c){
        if(c.player==null||c.world==null||c.options.hudHidden)return;
        int y=5;
        for(int i=29;i<Modules.ALL.length;i++){
            if(!Native.enabled(i)||!Modules.ALL[i].category().equals("qol"))continue;
            String value=Modules.value(i,c); if(value==null)continue;
            String line=Modules.ALL[i].name()+": "+value;
            ctx.fill(3,y-1,c.textRenderer.getWidth(line)+9,y+10,0xB0181B22);
            ctx.drawTextWithShadow(c.textRenderer,line,6,y,0xFFB8F5D1); y+=13;
        }
        Features.draw(ctx,c);
        PlayerOverlay.draw(ctx,c);
    }
}