package mc.purified;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.LightLayer;

public final class Modules {
    public record Entry(String name, String category, String description) {}
    public static final Entry[] ALL = {
        new Entry("Player Radar", "cheat", "Nearby player count"),
        new Entry("Mob Radar", "cheat", "Nearby living mob count"),
        new Entry("Entity Radar", "cheat", "Nearby entity count"),
        new Entry("Nearest Player", "cheat", "Closest player distance"),
        new Entry("Nearest Mob", "cheat", "Closest mob distance"),
        new Entry("Player List", "cheat", "Nearby player names"),
        new Entry("Mob List", "cheat", "Nearby mob names"),
        new Entry("Entity List", "cheat", "Nearby entity names"),
        new Entry("Player Distance", "cheat", "Closest player distance"),
        new Entry("Mob Distance", "cheat", "Closest mob distance"),
        new Entry("Entity Distance", "cheat", "Closest entity distance"),
        new Entry("Entity Health", "cheat", "Nearest living entity health"),
        new Entry("Direction", "cheat", "Cardinal direction"),
        new Entry("Y Level", "cheat", "Current vertical coordinate"),
        new Entry("Chunk Coordinates", "cheat", "Current chunk X/Z"),
        new Entry("Block Coordinates", "cheat", "Current block X/Y/Z"),
        new Entry("Biome", "cheat", "Current biome holder"),
        new Entry("Block Light", "cheat", "Local block light"),
        new Entry("Sky Light", "cheat", "Local sky light"),
        new Entry("Living Entity Count", "cheat", "Nearby living entities"),
        new Entry("Dropped Items", "cheat", "Nearby dropped item count"),
        new Entry("Projectiles", "cheat", "Nearby projectile count"),
        new Entry("Armor Points", "cheat", "Current armor points"),
        new Entry("Potion Effects", "cheat", "Active effect count"),
        new Entry("Player Position", "cheat", "Precise XYZ position"),
        new Entry("Movement Vector", "cheat", "Current velocity vector"),
        new Entry("FPS", "qol", "Frames per second"),
        new Entry("Clock", "qol", "Local system time"),
        new Entry("Coordinates", "qol", "Player XYZ"),
        new Entry("Health", "qol", "Current / maximum health"),
        new Entry("Hunger", "qol", "Food level"),
        new Entry("Speed", "qol", "Horizontal movement speed"),
        new Entry("World Day", "qol", "In-game day number"),
        new Entry("Dimension", "qol", "Current dimension"),
        new Entry("Held Item", "qol", "Main hand item"),
        new Entry("Offhand Item", "qol", "Offhand item"),
        new Entry("Armor", "qol", "Armor points"),
        new Entry("Saturation", "qol", "Food saturation"),
        new Entry("Absorption", "qol", "Absorption hearts"),
        new Entry("Air", "qol", "Remaining air"),
        new Entry("Fall Distance", "qol", "Current fall distance"),
        new Entry("Sprint", "qol", "Sprint state"),
        new Entry("Ground", "qol", "On-ground state"),
        new Entry("Water", "qol", "In-water state"),
        new Entry("Fire", "qol", "Burning state"),
        new Entry("Yaw", "qol", "Horizontal rotation"),
        new Entry("Pitch", "qol", "Vertical rotation"),
        new Entry("World Time", "qol", "In-game time"),
        new Entry("Weather", "qol", "Current weather"),
        new Entry("XP Level", "qol", "Experience level"),
        new Entry("Entity ESP", "cheat", "Screen-space boxes around nearby entities"),
        new Entry("Ore ESP", "cheat", "Highlight nearby ore blocks"),
        new Entry("Auto Fish", "cheat", "Automatically reel in and recast a fishing rod")
    };

    private Modules() {}

    public static String value(int i, Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return null;
        var level = mc.level;
        BlockPos pos = p.blockPosition();
        return switch (i) {
            case 0 -> Integer.toString(level.players().size() - 1);
            case 1 -> Integer.toString(countLivingMobs(mc));
            case 2 -> Integer.toString(countEntities(mc));
            case 3, 8 -> distanceToNearestPlayer(mc);
            case 4, 9 -> distanceToNearestMob(mc);
            case 5 -> listPlayers(mc);
            case 6 -> listMobs(mc);
            case 7 -> listEntities(mc);
            case 10 -> distanceToNearestEntity(mc);
            case 11 -> nearestLivingHealth(mc);
            case 12 -> p.getDirection().getName();
            case 13 -> Integer.toString(p.getBlockY());
            case 14 -> (p.getBlockX() >> 4) + ", " + (p.getBlockZ() >> 4);
            case 15 -> p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            case 16 -> level.getBiome(pos).toString();
            case 17 -> Integer.toString(level.getBrightness(LightLayer.BLOCK, pos));
            case 18 -> Integer.toString(level.getBrightness(LightLayer.SKY, pos));
            case 19 -> Integer.toString(countLiving(mc));
            case 20 -> Integer.toString(countItems(mc));
            case 21 -> Integer.toString(countProjectiles(mc));
            case 22 -> Integer.toString(p.getArmorValue());
            case 23 -> Integer.toString(p.getActiveEffects().size());
            case 24 -> String.format(Locale.ROOT, "%.2f %.2f %.2f", p.getX(), p.getY(), p.getZ());
            case 25 -> {
                var v = p.getDeltaMovement();
                yield String.format(Locale.ROOT, "%.3f %.3f %.3f", v.x, v.y, v.z);
            }
            case 26 -> Integer.toString(mc.getFps());
            case 27 -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            case 28 -> p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            case 29 -> String.format(Locale.ROOT, "%.1f / %.1f", p.getHealth(), p.getMaxHealth());
            case 30 -> Integer.toString(p.getFoodData().getFoodLevel());
            case 31 -> String.format(Locale.ROOT, "%.3f", p.getDeltaMovement().horizontalDistance());
            case 32 -> Long.toString(level.getGameTime() / 24000L);
            case 33 -> level.dimension().identifier().toString();
            case 34 -> p.getMainHandItem().getHoverName().getString();
            case 35 -> p.getOffhandItem().getHoverName().getString();
            case 36 -> Integer.toString(p.getArmorValue());
            case 37 -> String.format(Locale.ROOT, "%.1f", p.getFoodData().getSaturationLevel());
            case 38 -> String.format(Locale.ROOT, "%.1f", p.getAbsorptionAmount());
            case 39 -> p.getAirSupply() + " / " + p.getMaxAirSupply();
            case 40 -> String.format(Locale.ROOT, "%.1f", p.fallDistance);
            case 41 -> p.isSprinting() ? "enabled" : "disabled";
            case 42 -> p.onGround() ? "yes" : "no";
            case 43 -> p.isInWater() ? "yes" : "no";
            case 44 -> p.isOnFire() ? "yes" : "no";
            case 45 -> String.format(Locale.ROOT, "%.1f", p.getYRot());
            case 46 -> String.format(Locale.ROOT, "%.1f", p.getXRot());
            case 47 -> Long.toString(Math.floorMod(level.getGameTime(), 24000L));
            case 48 -> level.isThundering() ? "thunder" : level.isRaining() ? "rain" : "clear";
            case 49 -> Integer.toString(p.experienceLevel);
            default -> null;
        };
    }

    private static int countEntities(Minecraft mc) {
        int n = 0;
        for (Entity e : mc.level.entitiesForRendering()) if (near(e, mc.player)) n++;
        return n;
    }
    private static int countLiving(Minecraft mc) {
        int n = 0;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity && e != mc.player && near(e, mc.player)) n++;
        return n;
    }
    private static int countLivingMobs(Minecraft mc) { return countLiving(mc); }
    private static int countItems(Minecraft mc) {
        int n = 0;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof ItemEntity && near(e, mc.player)) n++;
        return n;
    }
    private static int countProjectiles(Minecraft mc) {
        int n = 0;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof Projectile && near(e, mc.player)) n++;
        return n;
    }
    private static boolean near(Entity e, Entity player) {
        return e != player && e.isAlive() && e.distanceTo(player) <= 64.0F;
    }
    private static String distanceToNearestPlayer(Minecraft mc) {
        double best = Double.POSITIVE_INFINITY;
        for (Player e : mc.level.players())
            if (e != mc.player) best = Math.min(best, e.distanceTo(mc.player));
        return Double.isFinite(best) ? String.format(Locale.ROOT, "%.1f blocks", best) : "none";
    }
    private static String distanceToNearestMob(Minecraft mc) {
        double best = Double.POSITIVE_INFINITY;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity && !(e instanceof Player) && near(e, mc.player))
                best = Math.min(best, e.distanceTo(mc.player));
        return Double.isFinite(best) ? String.format(Locale.ROOT, "%.1f blocks", best) : "none";
    }
    private static String distanceToNearestEntity(Minecraft mc) {
        double best = Double.POSITIVE_INFINITY;
        for (Entity e : mc.level.entitiesForRendering())
            if (near(e, mc.player)) best = Math.min(best, e.distanceTo(mc.player));
        return Double.isFinite(best) ? String.format(Locale.ROOT, "%.1f blocks", best) : "none";
    }
    private static String nearestLivingHealth(Minecraft mc) {
        LivingEntity nearest = null;
        double best = Double.POSITIVE_INFINITY;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof LivingEntity living && near(e, mc.player)) {
                double d = e.distanceTo(mc.player);
                if (d < best) { best = d; nearest = living; }
            }
        }
        return nearest == null ? "none" : String.format(Locale.ROOT, "%.1f / %.1f", nearest.getHealth(), nearest.getMaxHealth());
    }
    private static String listPlayers(Minecraft mc) {
        StringBuilder out = new StringBuilder();
        for (Player e : mc.level.players()) {
            if (e == mc.player || e.distanceTo(mc.player) > 64) continue;
            append(out, e.getName().getString());
        }
        return out.length() == 0 ? "none" : out.toString();
    }
    private static String listMobs(Minecraft mc) {
        StringBuilder out = new StringBuilder();
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity && !(e instanceof Player) && near(e, mc.player))
                append(out, e.getName().getString());
        return out.length() == 0 ? "none" : out.toString();
    }
    private static String listEntities(Minecraft mc) {
        StringBuilder out = new StringBuilder();
        for (Entity e : mc.level.entitiesForRendering())
            if (near(e, mc.player)) append(out, e.getName().getString());
        return out.length() == 0 ? "none" : out.toString();
    }
    private static void append(StringBuilder out, String value) {
        if (out.length() >= 90) return;
        if (out.length() > 0) out.append(", ");
        out.append(value);
    }
}
