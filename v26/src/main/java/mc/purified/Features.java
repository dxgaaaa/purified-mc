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
    private static final int ENTITY_ESP = 22;
    private static final int ORE_ESP = 23;
    private static final int AUTO_FISH = 24;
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
    private static final List<BlockPos> visibleBlocks = new ArrayList<>();
    private static int blockScanCounter;
    private static int tickCounter;
    private static int recastDelay;
    private static boolean autoFishWasEnabled;
    private static boolean hadBobber;
    private static boolean reelSent;

    private Features() {}

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            visibleOres.clear();
            visibleBlocks.clear();
            resetFishing();
            return;
        }

        tickPlayerFeatures(mc);

        if (Native.enabled(ORE_ESP)) {
            if (++tickCounter >= 10) {
                tickCounter = 0;
                scanOres(mc);
            }
        } else {
            tickCounter = 0;
            visibleOres.clear();
        }

        if (hasBlockEsp()) {
            if (++blockScanCounter >= 20) { blockScanCounter = 0; scanMarkedBlocks(mc); }
        } else { visibleBlocks.clear(); blockScanCounter = 0; }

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
        if (hasEntityEsp()) drawEntities(graphics, mc);
        if (Native.enabled(ORE_ESP)) drawOres(graphics, mc);
        if (hasBlockEsp()) drawMarkedBlocks(graphics, mc);
    }

    private static void drawEntities(GuiGraphicsExtractor graphics, Minecraft mc) {
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player || (!entity.isAlive() && !(entity instanceof Player))
                    || entity.distanceTo(mc.player) > ESP_RANGE || !entityMatches(entity)) continue;
            AABB box = entity.getBoundingBox();
            int color = entity instanceof Player ? 0xFF55DDEE
                : entity instanceof LivingEntity ? 0xFFFFB45C : 0xFFB8F5D1;
            String label = entity.getName().getString();
            if (Native.enabled(14) && entity instanceof LivingEntity living)
                label += " " + String.format(java.util.Locale.ROOT, "%.1f hp", living.getHealth());
            if (Native.enabled(15))
                label += " " + String.format(java.util.Locale.ROOT, "%.1fm", entity.distanceTo(mc.player));
            if (!Native.enabled(13) && !Native.enabled(14) && !Native.enabled(15)) label = "";
            drawBox(graphics, mc, box, color, label);
            if (Native.enabled(12)) drawMarker(graphics, mc, box, color);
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
            drawBox(graphics, mc, box, oreColor(block), name);
        }
    }

    private static int oreColor(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return 0xFF55DDFF;
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return 0xFF35E879;
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) return 0xFFFF4545;
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) return 0xFF426BFF;
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) return 0xFFFFD34E;
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return 0xFFD9B49C;
        if (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE) return 0xFFED8954;
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) return 0xFF777777;
        if (block == Blocks.NETHER_QUARTZ_ORE) return 0xFFF4E8DD;
        if (block == Blocks.ANCIENT_DEBRIS) return 0xFFAA705A;
        return 0xFFFFFFFF;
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

    private static boolean autoWalkApplied;
    private static double oldGamma = Double.NaN;

    private static int weaponRank(net.minecraft.world.item.ItemStack stack) {
        if (stack.is(Items.NETHERITE_SWORD)) return 6;
        if (stack.is(Items.DIAMOND_SWORD)) return 5;
        if (stack.is(Items.IRON_SWORD)) return 4;
        if (stack.is(Items.GOLDEN_SWORD)) return 3;
        if (stack.is(Items.STONE_SWORD)) return 2;
        if (stack.is(Items.WOODEN_SWORD)) return 1;
        return 0;
    }

    private static boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return stack.is(Items.BREAD) || stack.is(Items.COOKED_BEEF) || stack.is(Items.COOKED_PORKCHOP)
            || stack.is(Items.COOKED_CHICKEN) || stack.is(Items.COOKED_MUTTON)
            || stack.is(Items.COOKED_COD) || stack.is(Items.COOKED_SALMON)
            || stack.is(Items.BAKED_POTATO) || stack.is(Items.GOLDEN_CARROT)
            || stack.is(Items.APPLE) || stack.is(Items.GOLDEN_APPLE);
    }

    private static void tickPlayerFeatures(Minecraft mc) {
        var p = mc.player;
        if (Native.enabled(0)) p.setSprinting(p.zza > 0.0F && !p.isShiftKeyDown());
        if (Native.enabled(1) && p.onGround() && p.zza > 0.0F) p.jumpFromGround();
        if (Native.enabled(2)) p.fallDistance = 0.0F;
        if (Native.enabled(3)) { if (Double.isNaN(oldGamma)) oldGamma=mc.options.gamma().get(); mc.options.gamma().set(16.0); }
        else if (!Double.isNaN(oldGamma)) { mc.options.gamma().set(oldGamma); oldGamma=Double.NaN; }
        if (Native.enabled(4) && mc.gameMode != null && mc.gui.screen() == null
                && p.getFoodData().needsFood() && p.tickCount % 30 == 0) {
            InteractionHand hand = isFood(p.getMainHandItem()) ? InteractionHand.MAIN_HAND
                : isFood(p.getOffhandItem()) ? InteractionHand.OFF_HAND : null;
            if (hand != null) mc.gameMode.useItem(p, hand);
        }
        if (Native.enabled(5) && mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) {
            BlockState state = mc.level.getBlockState(hit.getBlockPos());
            int best = p.getInventory().getSelectedSlot();
            float bestSpeed = 1.0F;
            for (int slot = 0; slot < 9; slot++) {
                float speed = p.getInventory().getItem(slot).getDestroySpeed(state);
                if (speed > bestSpeed) { bestSpeed = speed; best = slot; }
            }
            p.getInventory().setSelectedSlot(best);
        }
        if (Native.enabled(6) && mc.gameMode != null
                && mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
                && p.getAttackStrengthScale(0.5F) >= 1.0F) {
            mc.gameMode.attack(p, hit.getEntity());
            p.resetAttackStrengthTicker();
        }
        if (Native.enabled(7) && p.getHealth() <= 8.0F && p.getOffhandItem().is(Items.SHIELD)
                && !p.isUsingItem()) p.startUsingItem(InteractionHand.OFF_HAND);
        if (Native.enabled(8) && p.isOnFire()) p.clearFire();
        if (Native.enabled(25) && p.isDeadOrDying() && mc.getConnection() != null) p.respawn();
        if (Native.enabled(26) && p.isInWater()) p.setSprinting(true);
        if (Native.enabled(27) && mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity && mc.gameMode != null
                && p.getAttackStrengthScale(0.5F) >= 1.0F) {
            int best = p.getInventory().getSelectedSlot();
            int rank = weaponRank(p.getInventory().getItem(best));
            for (int slot = 0; slot < 9; slot++) {
                int next = weaponRank(p.getInventory().getItem(slot));
                if (next > rank) { rank = next; best = slot; }
            }
            p.getInventory().setSelectedSlot(best);
        }
        if (Native.enabled(28)) { mc.options.keyUp.setDown(true); autoWalkApplied = true; }
        else if (autoWalkApplied) { mc.options.keyUp.setDown(false); autoWalkApplied = false; }
    }

    private static boolean hasEntityEsp() {
        for (int i = 9; i <= 15; i++) if (Native.enabled(i)) return true;
        return Native.enabled(ENTITY_ESP);
    }

    private static boolean entityMatches(Entity entity) {
        if (Native.enabled(ENTITY_ESP)) return true;
        if (entity instanceof Player && Native.enabled(9)) return true;
        if (entity instanceof LivingEntity && !(entity instanceof Player) && Native.enabled(10)) return true;
        if (entity instanceof net.minecraft.world.entity.item.ItemEntity && Native.enabled(11)) return true;
        return Native.enabled(12) || Native.enabled(13) || Native.enabled(14) || Native.enabled(15);
    }

    private static void drawMarker(GuiGraphicsExtractor g, Minecraft mc, AABB box, int color) {
        Vec3 point = mc.gameRenderer.projectPointToScreen(box.getCenter());
        if (point.z < -1.0 || point.z > 1.0) return;
        int x = (int)((point.x + 1.0) * 0.5 * g.guiWidth());
        int y = (int)((1.0 - point.y) * 0.5 * g.guiHeight());
        g.fill(x - 1, y - 1, x + 2, y + 2, color);
    }

    private static boolean hasBlockEsp() {
        for (int i = 16; i <= 21; i++) if (Native.enabled(i)) return true;
        for (int i = 53; i < 64; i++) if (Native.enabled(i)) return true;
        return false;
    }

    private static void scanMarkedBlocks(Minecraft mc) {
        visibleBlocks.clear();
        int px = mc.player.getBlockX(), py = mc.player.getBlockY(), pz = mc.player.getBlockZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = px - 12; x <= px + 12; x++)
            for (int y = py - 8; y <= py + 8; y++)
                for (int z = pz - 12; z <= pz + 12; z++) {
                    cursor.set(x, y, z);
                    if (isMarkedBlock(mc.level.getBlockState(cursor))) visibleBlocks.add(cursor.immutable());
                }
    }

    private static boolean isMarkedBlock(BlockState state) {
        String name = state.getBlock().getName().getString().toLowerCase(java.util.Locale.ROOT);
        if (Native.enabled(53) && state.is(Blocks.OBSIDIAN)) return true;
        if (Native.enabled(54) && state.is(Blocks.BEDROCK)) return true;
        if (Native.enabled(55) && state.is(Blocks.CLAY)) return true;
        if (Native.enabled(56) && (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND))) return true;
        if (Native.enabled(57) && state.is(Blocks.GRAVEL)) return true;
        if (Native.enabled(58) && (state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE))) return true;
        if (Native.enabled(59) && state.is(Blocks.SLIME_BLOCK)) return true;
        if (Native.enabled(60) && state.is(Blocks.HONEY_BLOCK)) return true;
        if (Native.enabled(61) && state.is(Blocks.BEACON)) return true;
        if (Native.enabled(62) && (state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER))) return true;
        if (Native.enabled(63) && state.is(Blocks.HOPPER)) return true;
        return (Native.enabled(16) && (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)))
            || (Native.enabled(17) && state.is(Blocks.SPAWNER))
            || (Native.enabled(18) && state.is(Blocks.ENDER_CHEST))
            || (Native.enabled(19) && name.contains("bed"))
            || (Native.enabled(20) && (state.is(Blocks.NETHER_PORTAL) || state.is(Blocks.END_PORTAL)))
            || (Native.enabled(21) && name.contains("shulker_box"));
    }

    private static void drawMarkedBlocks(GuiGraphicsExtractor g, Minecraft mc) {
        for (BlockPos pos : visibleBlocks) {
            AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
            drawBox(g, mc, box, 0xFFB58CFF, mc.level.getBlockState(pos).getBlock().getName().getString());
        }
    }

}
