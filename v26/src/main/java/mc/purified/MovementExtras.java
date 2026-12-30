package mc.purified;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;

/** Movement and mining helpers; flight respects the server's granted abilities. */
public final class MovementExtras {
    private static boolean wasJump, jumped, flightOwned, previousFlying;
    private static float previousSpeed;
    private MovementExtras() {}
    public static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null || mc.level == null) { wasJump=false; jumped=false; flightOwned=false; return; }
        var a = p.getAbilities();
        if (Native.enabled(73) && a.mayfly) {
            if (!flightOwned) {
                previousFlying = a.flying;
                previousSpeed = a.getFlyingSpeed();
                flightOwned = true;
            }
            a.flying = true;
            a.setFlyingSpeed(Math.min(previousSpeed * 2.0f, 1.0f));
        } else if (flightOwned) {
            a.flying = previousFlying && a.mayfly;
            a.setFlyingSpeed(previousSpeed);
            flightOwned = false;
        }
        boolean jump = mc.options.keyJump.isDown();
        if (p.onGround()) jumped=false;
        if (Native.enabled(74) && !p.onGround() && !a.flying && jump && !wasJump && !jumped
                && mc.gui.screen()==null) {
            var vel=p.getDeltaMovement();
            p.setDeltaMovement(vel.x, 0.42, vel.z);
            jumped=true;
        }
        wasJump=jump;
        if (Native.enabled(75) && mc.gui.screen()==null && mc.gameMode!=null
                && mc.hitResult instanceof BlockHitResult hit
                && !mc.level.getBlockState(hit.getBlockPos()).isAir()) {
            mc.gameMode.continueDestroyBlock(hit.getBlockPos(), hit.getDirection());
        }
    }
}
