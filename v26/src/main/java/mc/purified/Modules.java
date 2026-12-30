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
        new Entry("Auto Sprint", "cheat", "sprint while moving forward"),
        new Entry("Auto Jump", "cheat", "jump whenever grounded and moving"),
        new Entry("No Fall", "cheat", "clear local fall distance"),
        new Entry("Fullbright", "cheat", "raise client gamma"),
        new Entry("Auto Eat", "cheat", "eat food when hunger is low"),
        new Entry("Auto Tool", "cheat", "select the best hotbar mining tool"),
        new Entry("Auto Attack", "cheat", "attack the entity under the crosshair"),
        new Entry("Auto Shield", "cheat", "raise an available shield while threatened"),
        new Entry("Anti Fire", "cheat", "extinguish the local player"),
        new Entry("Player ESP", "cheat", "highlight nearby players"),
        new Entry("Mob ESP", "cheat", "highlight nearby living mobs"),
        new Entry("Item ESP", "cheat", "highlight dropped items"),
        new Entry("Tracers", "cheat", "draw screen-space direction markers"),
        new Entry("Name Tags", "cheat", "show entity names through the HUD"),
        new Entry("Health Tags", "cheat", "show living entity health"),
        new Entry("Distance Tags", "cheat", "show entity distance"),
        new Entry("Chest ESP", "cheat", "highlight nearby chests"),
        new Entry("Spawner ESP", "cheat", "highlight nearby mob spawners"),
        new Entry("Ender Chest ESP", "cheat", "highlight ender chests"),
        new Entry("Bed ESP", "cheat", "highlight beds"),
        new Entry("Portal ESP", "cheat", "highlight portal blocks"),
        new Entry("Shulker ESP", "cheat", "highlight shulker boxes"),
        new Entry("Entity ESP", "cheat", "highlight all nearby entities"),
        new Entry("Ore ESP", "cheat", "highlight nearby ore blocks"),
        new Entry("Auto Fish", "cheat", "reel in and recast a fishing rod"),
        new Entry("Auto Respawn", "cheat", "respawn after death"),
        new Entry("Auto Swim", "cheat", "keep sprinting while swimming"),
        new Entry("Auto Weapon", "cheat", "select the strongest hotbar weapon"),
        new Entry("Auto Walk", "cheat", "hold forward while enabled"),
        new Entry("FPS", "qol", "frames per second"),
        new Entry("Clock", "qol", "local system time"),
        new Entry("Coordinates", "qol", "player XYZ"),
        new Entry("Health", "qol", "current and maximum health"),
        new Entry("Hunger", "qol", "food level"),
        new Entry("Speed", "qol", "horizontal movement speed"),
        new Entry("World Day", "qol", "in-game day number"),
        new Entry("Dimension", "qol", "current dimension"),
        new Entry("Held Item", "qol", "main hand item"),
        new Entry("Offhand Item", "qol", "offhand item"),
        new Entry("Armor", "qol", "armor points"),
        new Entry("Saturation", "qol", "food saturation"),
        new Entry("Absorption", "qol", "absorption hearts"),
        new Entry("Air", "qol", "remaining air"),
        new Entry("Fall Distance", "qol", "current fall distance"),
        new Entry("Sprint", "qol", "sprint state"),
        new Entry("Ground", "qol", "on-ground state"),
        new Entry("Water", "qol", "in-water state"),
        new Entry("Fire", "qol", "burning state"),
        new Entry("Yaw", "qol", "horizontal rotation"),
        new Entry("Pitch", "qol", "vertical rotation"),
        new Entry("World Time", "qol", "in-game time"),
        new Entry("Weather", "qol", "current weather"),
        new Entry("XP Level", "qol", "experience level"),
        new Entry("Obsidian ESP", "cheat", "highlight nearby obsidian blocks"),
        new Entry("Bedrock ESP", "cheat", "highlight nearby bedrock blocks"),
        new Entry("Clay ESP", "cheat", "highlight nearby clay blocks"),
        new Entry("Sand ESP", "cheat", "highlight nearby sand blocks"),
        new Entry("Gravel ESP", "cheat", "highlight nearby gravel blocks"),
        new Entry("Ice ESP", "cheat", "highlight nearby ice blocks"),
        new Entry("Slime ESP", "cheat", "highlight nearby slime blocks"),
        new Entry("Honey ESP", "cheat", "highlight nearby honey blocks"),
        new Entry("Beacon ESP", "cheat", "highlight nearby beacon blocks"),
        new Entry("Furnace ESP", "cheat", "highlight nearby furnace blocks"),
        new Entry("Hopper ESP", "cheat", "highlight nearby hopper blocks"),
        new Entry("Biome", "qol", "show biome information"),
        new Entry("Selected Slot", "qol", "show selected slot information"),
        new Entry("Hotbar Count", "qol", "show hotbar count information"),
        new Entry("Item Durability", "qol", "show item durability information"),
        new Entry("Max Health", "qol", "show max health information"),
        new Entry("Food Max", "qol", "show food max information"),
        new Entry("Vertical Speed", "qol", "show vertical speed information"),
        new Entry("Eye Height", "qol", "show eye height information"),
        new Entry("Block Light", "qol", "show block light information"),
        new Entry("Fly", "movement", "toggle flight when the server permits it"),
        new Entry("Double Jump", "movement", "jump once more in midair"),
        new Entry("Auto Break", "player", "hold mining on the targeted block"),
        new Entry("Compass", "qol", "show cardinal direction"),
        new Entry("Nether Coords", "qol", "convert overworld and nether coordinates"),
        new Entry("Chunk", "qol", "show chunk and local coordinates"),
        new Entry("Total Speed", "qol", "show movement speed in blocks per second"),
    };

    private Modules() {}

    public static String value(int i, Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return null;
        var level = mc.level;
        BlockPos pos = p.blockPosition();
        return switch (i) {
            case 29 -> Integer.toString(mc.getFps());
            case 30 -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            case 31 -> p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            case 32 -> String.format(Locale.ROOT, "%.1f / %.1f", p.getHealth(), p.getMaxHealth());
            case 33 -> Integer.toString(p.getFoodData().getFoodLevel());
            case 34 -> String.format(Locale.ROOT, "%.3f", p.getDeltaMovement().horizontalDistance());
            case 35 -> Long.toString(level.getGameTime() / 24000L);
            case 36 -> level.dimension().identifier().toString();
            case 37 -> p.getMainHandItem().getHoverName().getString();
            case 38 -> p.getOffhandItem().getHoverName().getString();
            case 39 -> Integer.toString(p.getArmorValue());
            case 40 -> String.format(Locale.ROOT, "%.1f", p.getFoodData().getSaturationLevel());
            case 41 -> String.format(Locale.ROOT, "%.1f", p.getAbsorptionAmount());
            case 42 -> p.getAirSupply() + " / " + p.getMaxAirSupply();
            case 43 -> String.format(Locale.ROOT, "%.1f", p.fallDistance);
            case 44 -> p.isSprinting() ? "enabled" : "disabled";
            case 45 -> p.onGround() ? "yes" : "no";
            case 46 -> p.isInWater() ? "yes" : "no";
            case 47 -> p.isOnFire() ? "yes" : "no";
            case 48 -> String.format(Locale.ROOT, "%.1f", p.getYRot());
            case 49 -> String.format(Locale.ROOT, "%.1f", p.getXRot());
            case 50 -> Long.toString(Math.floorMod(level.getGameTime(), 24000L));
            case 51 -> level.isThundering() ? "thunder" : level.isRaining() ? "rain" : "clear";
            case 52 -> Integer.toString(p.experienceLevel);
            case 64 -> level.getBiome(pos).unwrapKey().map(k -> k.identifier().toString()).orElse("unknown");
            case 65 -> Integer.toString(p.getInventory().getSelectedSlot() + 1);
            case 66 -> Integer.toString(p.getMainHandItem().getCount());
            case 67 -> Integer.toString(p.getMainHandItem().getMaxDamage() - p.getMainHandItem().getDamageValue());
            case 68 -> Float.toString(p.getMaxHealth());
            case 69 -> "20";
            case 70 -> String.format(Locale.ROOT, "%.3f", p.getDeltaMovement().y);
            case 71 -> String.format(Locale.ROOT, "%.2f", p.getEyeHeight());
            case 72 -> Integer.toString(level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos));
            case 76 -> new String[]{"south","west","north","east"}[Math.floorMod((int)Math.floor(p.getYRot() / 90.0 + 0.5), 4)];
            case 77 -> {
                String dimension = level.dimension().identifier().getPath();
                double factor = dimension.equals("the_nether") ? 8.0 : dimension.equals("overworld") ? 0.125 : 1.0;
                yield String.format(Locale.ROOT, "%.1f %.1f", p.getX()*factor, p.getZ()*factor);
            }
            case 78 -> Math.floorDiv(p.getBlockX(),16)+" "+Math.floorDiv(p.getBlockZ(),16)+" ("+Math.floorMod(p.getBlockX(),16)+", "+Math.floorMod(p.getBlockZ(),16)+")";
            case 79 -> String.format(Locale.ROOT, "%.2f b/s", p.getDeltaMovement().length()*20.0);
            default -> null;
        };
    }
}