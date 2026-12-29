package mc.purified;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Features {
    private static final int ENTITY_ESP = 50;
    private static final int ORE_ESP = 51;
    private static final int AUTO_FISH = 52;
    private static final int ESP_RANGE = 64;
    private static final int ORE_RANGE = 12;
    private static final int ORE_HEIGHT = 8;
    private static final List<Block> ORES = List.of(
        Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
        Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
        Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
        Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
        Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
        Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
        Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
        Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
        Blocks.NETHER_QUARTZ_ORE, Blocks.NETHER_GOLD_ORE,
        Blocks.ANCIENT_DEBRIS
    );

    private static final List<BlockPos> visibleOres = new ArrayList<>();
    private static int tickCounter;
    private static int recastDelay;
    private static boolean autoFishWasEnabled;
    private static boolean hadBobber;
    private static boolean reelSent;

    private Features() {}

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            visibleOres.clear();
            resetFishing();
            return;
        }

        if (Native.enabled(ORE_ESP)) {
            if (++tickCounter >= 10) {
                tickCounter = 0;
                scanOres(mc);
            }
        } else {
            tickCounter = 0;
            visibleOres.clear();
        }

        if (Native.enabled(AUTO_FISH)) tickAutoFish(mc);
        else resetFishing();
    }

    private static void scanOres(Minecraft mc) {
        visibleOres.clear();
        int px = mc.player.getBlockX();
        int py = mc.player.getBlockY();
        int pz = mc.player.getBlockZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = px - ORE_RANGE; x <= px + ORE_RANGE; x++) {
            for (int y = py - ORE_HEIGHT; y <= py + ORE_HEIGHT; y++) {
                for (int z = pz - ORE_RANGE; z <= pz + ORE_RANGE; z++) {
                    cursor.set(x, y, z);
                    BlockState state = mc.level.getBlockState(cursor);
                    if (isOre(state)) visibleOres.add(cursor.immutable());
                }
            }
        }
    }

    private static boolean isOre(BlockState state) {
        for (Block ore : ORES) if (state.is(ore)) return true;
        return false;
    }

    private static void tickAutoFish(Minecraft mc) {
        Player player = mc.player;
        InteractionHand rodHand = player.getMainHandItem().is(Items.FISHING_ROD)
            ? InteractionHand.MAIN_HAND
            : player.getOffhandItem().is(Items.FISHING_ROD) ? InteractionHand.OFF_HAND : null;

        if (rodHand == null || mc.gameMode == null || mc.gui.screen() != null) {
            resetFishing();
            return;
        }

        FishingHook bobber = null;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof FishingHook hook && hook.getPlayerOwner() == player) {
                bobber = hook;
                break;
            }
        }

        if (!autoFishWasEnabled) {
            autoFishWasEnabled = true;
            if (bobber == null) mc.gameMode.useItem(player, rodHand);
            else hadBobber = true;
            return;
        }

        if (bobber != null) {
            hadBobber = true;
            recastDelay = 0;
            if (!reelSent && (bobber.getHookedIn() != null
                    || bobber.getDeltaMovement().y < -0.18)) {
                mc.gameMode.useItem(player, rodHand);
                reelSent = true;
            }
            return;
        }

        if (hadBobber) {
            hadBobber = false;
            reelSent = false;
            recastDelay = 8;
        }
        if (recastDelay > 0 && --recastDelay == 0) {
            mc.gameMode.useItem(player, rodHand);
        }
    }

    private static void resetFishing() {
        recastDelay = 0;
        autoFishWasEnabled = false;
        hadBobber = false;
        reelSent = false;
    }

    public static void draw(GuiGraphicsExtractor graphics, Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        if (Native.enabled(ENTITY_ESP)) drawEntities(graphics, mc);
        if (Native.enabled(ORE_ESP)) drawOres(graphics, mc);
    }

    private static void drawEntities(GuiGraphicsExtractor graphics, Minecraft mc) {
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player || !entity.isAlive()
                    || entity.distanceTo(mc.player) > ESP_RANGE) continue;
            AABB box = entity.getBoundingBox();
            int color = entity instanceof Player ? 0xFF55DDEE
                : entity instanceof LivingEntity ? 0xFFFFB45C : 0xFFB8F5D1;
            drawBox(graphics, mc, box, color, entity.getName().getString());
        }
    }

    private static void drawOres(GuiGraphicsExtractor graphics, Minecraft mc) {
        for (BlockPos pos : visibleOres) {
            double distance = mc.player.distanceToSqr(
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (distance > ORE_RANGE * ORE_RANGE * 3.0) continue;
            Block block = mc.level.getBlockState(pos).getBlock();
            String name = block.getName().getString();
            AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0);
            drawBox(graphics, mc, box, 0xFFFFD34E, name);
        }
    }

    private static void drawBox(GuiGraphicsExtractor graphics, Minecraft mc,
                                AABB box, int color, String label) {
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        boolean projected = false;
        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? box.minX : box.maxX;
            double y = (corner & 2) == 0 ? box.minY : box.maxY;
            double z = (corner & 4) == 0 ? box.minZ : box.maxZ;
            Vec3 point = mc.gameRenderer.projectPointToScreen(new Vec3(x, y, z));
            if (point.z < -1.0 || point.z > 1.0) continue;
            double sx = (point.x + 1.0) * 0.5 * graphics.guiWidth();
            double sy = (1.0 - point.y) * 0.5 * graphics.guiHeight();
            minX = Math.min(minX, sx);
            minY = Math.min(minY, sy);
            maxX = Math.max(maxX, sx);
            maxY = Math.max(maxY, sy);
            projected = true;
        }
        if (!projected || maxX < 0 || maxY < 0
                || minX > graphics.guiWidth() || minY > graphics.guiHeight()) return;
        int left = (int)Math.max(0, Math.floor(minX));
        int top = (int)Math.max(0, Math.floor(minY));
        int right = (int)Math.min(graphics.guiWidth(), Math.ceil(maxX));
        int bottom = (int)Math.min(graphics.guiHeight(), Math.ceil(maxY));
        if (right <= left || bottom <= top) return;
        graphics.outline(left, top, right - left, bottom - top, color);
        graphics.text(mc.font, label, left, Math.max(1, top - 10), color);
    }
}
