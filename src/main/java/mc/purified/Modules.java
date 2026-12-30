package mc.purified;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public final class Modules {
    public record Entry(String name, String category, String description) {}
    public static final Entry[] ALL = {
        new Entry("Auto Sprint","cheat","sprint while moving forward"),
        new Entry("Auto Jump","cheat","jump while moving and grounded"),
        new Entry("No Fall","cheat","clear fall distance"),
        new Entry("Fullbright","cheat","raise client gamma"),
        new Entry("Auto Eat","cheat","eat when hunger is low"),
        new Entry("Auto Tool","cheat","select the best mining tool"),
        new Entry("Auto Attack","cheat","attack the entity under crosshair"),
        new Entry("Auto Shield","cheat","raise an offhand shield"),
        new Entry("Anti Fire","cheat","extinguish the player"),
        new Entry("Player ESP","cheat","show nearby players"),
        new Entry("Mob ESP","cheat","show nearby mobs"),
        new Entry("Item ESP","cheat","show dropped items"),
        new Entry("Tracers","cheat","show entity direction markers"),
        new Entry("Name Tags","cheat","show entity names"),
        new Entry("Health Tags","cheat","show living entity health"),
        new Entry("Distance Tags","cheat","show entity distance"),
        new Entry("Chest ESP","cheat","locate nearby chests"),
        new Entry("Spawner ESP","cheat","locate mob spawners"),
        new Entry("Ender Chest ESP","cheat","locate ender chests"),
        new Entry("Bed ESP","cheat","locate beds"),
        new Entry("Portal ESP","cheat","locate portal blocks"),
        new Entry("Shulker ESP","cheat","locate shulker boxes"),
        new Entry("Entity ESP","cheat","show all nearby entities"),
        new Entry("Ore ESP","cheat","locate nearby ores"),
        new Entry("Auto Fish","cheat","reel and recast fishing rod"),
        new Entry("Auto Respawn","cheat","respawn after death"),
        new Entry("Auto Swim","cheat","sprint while swimming"),
        new Entry("Auto Weapon","cheat","select a strong hotbar weapon"),
        new Entry("Auto Walk","cheat","hold forward while enabled"),
        new Entry("FPS","qol","frames per second"),
        new Entry("Clock","qol","local time"),
        new Entry("Coordinates","qol","player position"),
        new Entry("Health","qol","current health"),
        new Entry("Hunger","qol","food level"),
        new Entry("Speed","qol","horizontal movement speed"),
        new Entry("Day","qol","world day"),
        new Entry("Dimension","qol","current dimension"),
        new Entry("Held Item","qol","main hand item"),
        new Entry("Offhand Item","qol","offhand item"),
        new Entry("Armor","qol","armor points"),
        new Entry("Saturation","qol","food saturation"),
        new Entry("Absorption","qol","absorption health"),
        new Entry("Air","qol","remaining air"),
        new Entry("Fall Distance","qol","fall distance"),
        new Entry("Sprint","qol","sprint state"),
        new Entry("Ground","qol","ground state"),
        new Entry("Water","qol","water state"),
        new Entry("Fire","qol","burning state"),
        new Entry("Yaw","qol","horizontal rotation"),
        new Entry("Pitch","qol","vertical rotation"),
        new Entry("World Time","qol","time of day"),
        new Entry("Weather","qol","current weather"),
        new Entry("XP Level","qol","experience level"),
        new Entry("Obsidian ESP","cheat","highlight nearby obsidian blocks"),
        new Entry("Bedrock ESP","cheat","highlight nearby bedrock blocks"),
        new Entry("Clay ESP","cheat","highlight nearby clay blocks"),
        new Entry("Sand ESP","cheat","highlight nearby sand blocks"),
        new Entry("Gravel ESP","cheat","highlight nearby gravel blocks"),
        new Entry("Ice ESP","cheat","highlight nearby ice blocks"),
        new Entry("Slime ESP","cheat","highlight nearby slime blocks"),
        new Entry("Honey ESP","cheat","highlight nearby honey blocks"),
        new Entry("Beacon ESP","cheat","highlight nearby beacon blocks"),
        new Entry("Furnace ESP","cheat","highlight nearby furnace blocks"),
        new Entry("Hopper ESP","cheat","highlight nearby hopper blocks"),
        new Entry("Biome","qol","show biome information"),
        new Entry("Selected Slot","qol","show selected slot information"),
        new Entry("Hotbar Count","qol","show hotbar count information"),
        new Entry("Item Durability","qol","show item durability information"),
        new Entry("Max Health","qol","show max health information"),
        new Entry("Max Food","qol","show max food information"),
        new Entry("Vertical Speed","qol","show vertical speed information"),
        new Entry("Eye Height","qol","show eye height information"),
        new Entry("Block Light","qol","show block light information"),
        new Entry("Fly", "movement", "toggle flight when the server permits it"),
        new Entry("Double Jump", "movement", "jump once more in midair"),
        new Entry("Auto Break", "player", "hold mining on the targeted block"),
        new Entry("Compass", "qol", "show cardinal direction"),
        new Entry("Nether Coords", "qol", "convert overworld and nether coordinates"),
        new Entry("Chunk", "qol", "show chunk and local coordinates"),
        new Entry("Total Speed", "qol", "show movement speed in blocks per second"),
    };
    private Modules() {}

    public static String value(int i, MinecraftClient c) {
        var p=c.player;
        if (p==null || c.world==null) return null;
        return switch(i) {
            case 29 -> Integer.toString(c.getCurrentFps());
            case 30 -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            case 31 -> p.getBlockX()+" "+p.getBlockY()+" "+p.getBlockZ();
            case 32 -> String.format(Locale.ROOT,"%.1f / %.1f",p.getHealth(),p.getMaxHealth());
            case 33 -> Integer.toString(p.getHungerManager().getFoodLevel());
            case 34 -> String.format(Locale.ROOT,"%.3f",Math.hypot(p.getVelocity().x,p.getVelocity().z));
            case 35 -> Long.toString(c.world.getTimeOfDay()/24000L);
            case 36 -> c.world.getRegistryKey().getValue().toString();
            case 37 -> p.getMainHandStack().getName().getString();
            case 38 -> p.getOffHandStack().getName().getString();
            case 39 -> Integer.toString(p.getArmor());
            case 40 -> String.format(Locale.ROOT,"%.1f",p.getHungerManager().getSaturationLevel());
            case 41 -> String.format(Locale.ROOT,"%.1f",p.getAbsorptionAmount());
            case 42 -> p.getAir()+" / "+p.getMaxAir();
            case 43 -> String.format(Locale.ROOT,"%.1f",p.fallDistance);
            case 44 -> p.isSprinting()?"enabled":"disabled";
            case 45 -> p.isOnGround()?"yes":"no";
            case 46 -> p.isTouchingWater()?"yes":"no";
            case 47 -> p.isOnFire()?"yes":"no";
            case 48 -> String.format(Locale.ROOT,"%.1f",p.getYaw());
            case 49 -> String.format(Locale.ROOT,"%.1f",p.getPitch());
            case 50 -> Long.toString(Math.floorMod(c.world.getTimeOfDay(),24000L));
            case 51 -> c.world.isThundering()?"thunder":c.world.isRaining()?"rain":"clear";
            case 52 -> Integer.toString(p.experienceLevel);
            case 64 -> c.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().toString()).orElse("unknown");
            case 65 -> Integer.toString(p.getInventory().selectedSlot + 1);
            case 66 -> Integer.toString(p.getMainHandStack().getCount());
            case 67 -> Integer.toString(p.getMainHandStack().getMaxDamage() - p.getMainHandStack().getDamage());
            case 68 -> Float.toString(p.getMaxHealth());
            case 69 -> "20";
            case 70 -> String.format(Locale.ROOT, "%.3f", p.getVelocity().y);
            case 71 -> String.format(Locale.ROOT, "%.2f", p.getEyeY() - p.getY());
            case 72 -> Integer.toString(c.world.getLightLevel(net.minecraft.world.LightType.BLOCK, p.getBlockPos()));
            case 76 -> new String[]{"south","west","north","east"}[Math.floorMod((int)Math.floor(p.getYaw() / 90.0 + 0.5), 4)];
            case 77 -> {
                String dimension = c.world.getRegistryKey().getValue().getPath();
                double factor = dimension.equals("the_nether") ? 8.0 : dimension.equals("overworld") ? 0.125 : 1.0;
                yield String.format(Locale.ROOT, "%.1f %.1f", p.getX()*factor, p.getZ()*factor);
            }
            case 78 -> Math.floorDiv(p.getBlockX(),16)+" "+Math.floorDiv(p.getBlockZ(),16)+" ("+Math.floorMod(p.getBlockX(),16)+", "+Math.floorMod(p.getBlockZ(),16)+")";
            case 79 -> String.format(Locale.ROOT, "%.2f b/s", p.getVelocity().length()*20.0);
            default -> null;
        };
    }
}