package mc.purified;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;

/** Movement and mining helpers; flight respects the server's granted abilities. */
public final class MovementExtras {
    private static boolean wasJump, jumped, flightOwned, previousFlying;
    private static float previousSpeed;
    private MovementExtras() {}
    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null || mc.world == null) { wasJump=false; jumped=false; flightOwned=false; return; }
        var a = p.getAbilities();
        if (Native.enabled(73) && a.allowFlying) {
            if (!flightOwned) {
                previousFlying = a.flying;
                previousSpeed = a.getFlySpeed();
                flightOwned = true;
            }
            a.flying = true;
            a.setFlySpeed(Math.min(previousSpeed * 2.0f, 1.0f));
        } else if (flightOwned) {
            a.flying = previousFlying && a.allowFlying;
            a.setFlySpeed(previousSpeed);
            flightOwned = false;
        }
        boolean jump = mc.options.jumpKey.isPressed();
        if (p.isOnGround()) jumped=false;
        if (Native.enabled(74) && !p.isOnGround() && !a.flying && jump && !wasJump && !jumped
                && mc.currentScreen==null) {
            var vel=p.getVelocity();
            p.setVelocity(vel.x, 0.42, vel.z);
            jumped=true;
        }
        wasJump=jump;
        if (Native.enabled(75) && mc.currentScreen==null && mc.interactionManager!=null
                && mc.crosshairTarget instanceof BlockHitResult hit
                && !mc.world.getBlockState(hit.getBlockPos()).isAir()) {
            mc.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
        }
    }
}
