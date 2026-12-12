package dev.travelboy.firmafins;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config ({@code <world>/serverconfig/firmafins-server.toml}), synced to clients. Read live: a changed value
 * takes effect on the next player tick.
 */
public final class FFConfig {
    public static final ModConfigSpec SERVER_SPEC;

    public static final ModConfigSpec.DoubleValue SWIM_SPEED_BONUS;
    public static final ModConfigSpec.DoubleValue WADE_SPEED_BONUS;
    public static final ModConfigSpec.DoubleValue LAND_SPEED_PENALTY;
    public static final ModConfigSpec.IntValue WEAR_INTERVAL;
    public static final ModConfigSpec.IntValue REPAIR_PER_LUMBER;
    public static final ModConfigSpec.BooleanValue IGNORE_RIVER_CURRENT;
    public static final ModConfigSpec.BooleanValue STEP_SOUNDS;
    public static final ModConfigSpec.BooleanValue ALLOW_BOOTS_SLOT;
    public static final ModConfigSpec.BooleanValue ALLOW_CURIOS_SLOT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("Wooden flippers").push("flippers");
        SWIM_SPEED_BONUS = b.comment("Extra speed while really swimming (sprint in water, the swimming pose), as a fraction of normal: 0.75 means 75 percent faster. Works in any water you can swim in, TFC salt and river water included. Default 0.75. Range 0.0 to 4.0.")
            .defineInRange("swimSpeedBonus", 0.75, 0.0, 4.0);
        WADE_SPEED_BONUS = b.comment("Extra speed in water without the swimming pose: walking along the bottom or paddling at the surface. Default 0.2. Range 0.0 to 4.0.")
            .defineInRange("wadeSpeedBonus", 0.2, 0.0, 4.0);
        LAND_SPEED_PENALTY = b.comment("Walking speed lost while flippers are worn out of the water, as a fraction: 0.15 means 15 percent slower. 0 turns it off. Default 0.15. Range 0.0 to 0.9.")
            .defineInRange("landSpeedPenalty", 0.15, 0.0, 0.9);
        WEAR_INTERVAL = b.comment("Ticks of use per point of durability lost (20 ticks is one second). Flippers are in use while you swim or move through water; standing still or walking on land does not wear them. Default 200, so a pair lasts about an hour of swimming. 0 means flippers never wear out. Range 0 to 72000.")
            .defineInRange("wearInterval", 200, 0, 72000);
        REPAIR_PER_LUMBER = b.comment("Durability one lumber restores when flippers are repaired in a crafting grid. Default 90 (a quarter of a new pair). Range 1 to 10000.")
            .defineInRange("repairPerLumber", 90, 1, 10000);
        IGNORE_RIVER_CURRENT = b.comment("TFC river currents do not push a player wearing flippers. Default true.")
            .define("ignoreRiverCurrent", true);
        STEP_SOUNDS = b.comment("Walking in flippers makes a wet slap on hard ground (stone, tiles, wood: pickaxe and axe blocks) and a soft flap on soft ground (dirt, grass, sand, gravel: shovel blocks). Default true.")
            .define("stepSounds", true);
        ALLOW_BOOTS_SLOT = b.comment("Flippers work in the boots armour slot. Default true.")
            .define("allowBootsSlot", true);
        ALLOW_CURIOS_SLOT = b.comment("Flippers work in a Curios feet slot, when Curios is installed. Worn in both, they count once. Default true.")
            .define("allowCuriosSlot", true);
        b.pop();

        SERVER_SPEC = b.build();
    }

    /** A config value, or its default when no world is loaded (the main menu, a tooltip before joining). */
    public static double get(ModConfigSpec.DoubleValue v) {
        return SERVER_SPEC.isLoaded() ? v.get() : v.getDefault();
    }

    public static int get(ModConfigSpec.IntValue v) {
        return SERVER_SPEC.isLoaded() ? v.get() : v.getDefault();
    }

    public static boolean get(ModConfigSpec.BooleanValue v) {
        return SERVER_SPEC.isLoaded() ? v.get() : v.getDefault();
    }

    private FFConfig() {}
}
