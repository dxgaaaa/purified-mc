package mc.purified;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import org.joml.Vector3f;

/** Screen-space player boxes: world geometry does not occlude the overlay. */
public final class PlayerOverlay {
    private PlayerOverlay() {}
    public static void draw(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.options.hudHidden
                || (!Native.enabled(9) && !Native.enabled(22))) return;
        var camera = mc.gameRenderer.getCamera();
        var origin = camera.getPos();
        var inverse = new org.joml.Quaternionf(camera.getRotation()).conjugate();
        int width = mc.getWindow().getScaledWidth(), height = mc.getWindow().getScaledHeight();
        double focal = height / (2.0 * Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0));
        for (var player : mc.world.getPlayers()) {
            if (player == mc.player || player.squaredDistanceTo(mc.player) > 4096) continue;
            var b = player.getBoundingBox();
            double left = Double.POSITIVE_INFINITY, top = left;
            double right = Double.NEGATIVE_INFINITY, bottom = right;
            for (int i = 0; i < 8; i++) {
                var v = new Vector3f((float)(((i & 1) == 0 ? b.minX : b.maxX) - origin.x),
                    (float)(((i & 2) == 0 ? b.minY : b.maxY) - origin.y),
                    (float)(((i & 4) == 0 ? b.minZ : b.maxZ) - origin.z));
                v.rotate(inverse);
                if (v.z >= -0.05f) continue;
                double x = width * 0.5 + v.x * focal / -v.z;
                double y = height * 0.5 - v.y * focal / -v.z;
                left = Math.min(left, x); right = Math.max(right, x);
                top = Math.min(top, y); bottom = Math.max(bottom, y);
            }
            if (!Double.isFinite(left) || right < 0 || bottom < 0 || left >= width || top >= height) continue;
            int x1 = Math.max(0, (int)Math.floor(left)), x2 = Math.min(width - 1, (int)Math.ceil(right));
            int y1 = Math.max(0, (int)Math.floor(top)), y2 = Math.min(height - 1, (int)Math.ceil(bottom));
            if (x2 <= x1 || y2 <= y1) continue;
            int color = player.isSpectator() ? 0xFFFFB45C : 0xFF55DDEE;
            ctx.fill(x1, y1, x2 + 1, y1 + 1, color);
            ctx.fill(x1, y2, x2 + 1, y2 + 1, color);
            ctx.fill(x1, y1, x1 + 1, y2, color);
            ctx.fill(x2, y1, x2 + 1, y2, color);
            if (Native.enabled(13)) {
                String name = player.getName().getString();
                ctx.drawTextWithShadow(mc.textRenderer, name,
                    Math.max(0, (x1 + x2 - mc.textRenderer.getWidth(name)) / 2),
                    Math.max(0, y1 - 10), color);
            }
        }
    }
}
