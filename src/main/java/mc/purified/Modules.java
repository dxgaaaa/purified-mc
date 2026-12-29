package mc.purified;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class Modules {
    public record Entry(String name, String category, String description) {}
    public static final Entry[] ALL = {
        new Entry("Entity radar", "cheat", "Nearby living entity count"),
        new Entry("Player radar", "cheat", "Nearby player count"),
        new Entry("Nearest player", "cheat", "Distance to closest player"),
        new Entry("Nearest mob", "cheat", "Distance to closest non-player"),
        new Entry("Entity list", "cheat", "Nearby entity types"),
        new Entry("Player list", "cheat", "Nearby player names"),
        new Entry("Ore height", "cheat", "Current Y level"),
        new Entry("Direction", "cheat", "Cardinal facing"),
        new Entry("Biome info", "cheat", "Current biome registry key"),
        new Entry("Light level", "cheat", "Local light level"),
        new Entry("FPS", "qol", "Frames per second"),
        new Entry("Clock", "qol", "Local time"),
        new Entry("Coordinates", "qol", "Player position"),
        new Entry("Health", "qol", "Current health"),
        new Entry("Hunger", "qol", "Food level"),
        new Entry("Speed", "qol", "Horizontal movement per tick"),
        new Entry("Day", "qol", "World day"),
        new Entry("Dimension", "qol", "Current dimension"),
        new Entry("Held item", "qol", "Main hand item"),
        new Entry("Armor", "qol", "Armor points")
    };
    private Modules() {}
    public static String value(int i, MinecraftClient c) {
        var p = c.player;
        if (p == null || c.world == null) return null;
        if (i < 6) return radar(i, c);
        return switch (i) {
            case 6 -> Integer.toString(p.getBlockY());
            case 7 -> p.getHorizontalFacing().asString();
            case 8 -> c.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().toString()).orElse("unknown");
            case 9 -> Integer.toString(c.world.getLightLevel(p.getBlockPos()));
            case 10 -> Integer.toString(c.getCurrentFps());
            case 11 -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            case 12 -> String.format(Locale.ROOT, "%.1f %.1f %.1f", p.getX(), p.getY(), p.getZ());
            case 13 -> String.format(Locale.ROOT, "%.1f", p.getHealth());
            case 14 -> Integer.toString(p.getHungerManager().getFoodLevel());
            case 15 -> String.format(Locale.ROOT, "%.2f", Math.hypot(p.getVelocity().x, p.getVelocity().z));
            case 16 -> Long.toString(c.world.getTimeOfDay() / 24000L);
            case 17 -> c.world.getRegistryKey().getValue().toString();
            case 18 -> p.getMainHandStack().getName().getString();
            case 19 -> Integer.toString(p.getArmor());
            default -> null;
        };
    }
    private static String radar(int i, MinecraftClient c) {
        var p = c.player;
        if (p == null || c.world == null) return null;
        int entities = 0, players = 0;
        double nearestPlayer = Double.POSITIVE_INFINITY, nearestMob = Double.POSITIVE_INFINITY;
        StringBuilder names = new StringBuilder();
        for (Entity e : c.world.getEntities()) {
            if (e == p || !e.isAlive() || e.squaredDistanceTo(p) > 64 * 64) continue;
            double distance = e.distanceTo(p);
            if (e instanceof PlayerEntity) {
                players++;
                nearestPlayer = Math.min(nearestPlayer, distance);
                if (i == 5 && names.length() < 100) {
                    if (names.length() > 0) names.append(", ");
                    names.append(e.getName().getString());
                }
            } else if (e instanceof net.minecraft.entity.LivingEntity) {
                entities++;
                nearestMob = Math.min(nearestMob, distance);
                if (i == 4 && names.length() < 100) {
                    if (names.length() > 0) names.append(", ");
                    names.append(e.getType().getName().getString());
                }
            }
        }
        return switch (i) {
            case 0 -> Integer.toString(entities + players);
            case 1 -> Integer.toString(players);
            case 2 -> Double.isFinite(nearestPlayer) ? String.format(Locale.ROOT, "%.1f", nearestPlayer) : "none";
            case 3 -> Double.isFinite(nearestMob) ? String.format(Locale.ROOT, "%.1f", nearestMob) : "none";
            default -> names.length() == 0 ? "none" : names.toString();
        };
    }
}
