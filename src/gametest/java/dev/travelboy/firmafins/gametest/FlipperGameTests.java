package dev.travelboy.firmafins.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import dev.travelboy.firmafins.FFConfig;
import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.logic.FlipperLogic;
import dev.travelboy.firmafins.recipe.FlipperRepairRecipe;
import dev.travelboy.firmafins.registry.FFItems;

/**
 * Dev-only tests (not in the mod jar). A mock player is put in a pool of the water under test, or on dry stone, and
 * {@link FlipperLogic#update} is run once, then the attribute modifiers and durability are checked.
 * Run with {@code gradlew runGameTestServer}.
 */
@GameTestHolder(FirmaFins.MOD_ID)
@PrefixGameTestTemplate(false)
public class FlipperGameTests {
    private static final String T = "floor";

    // ---------- helpers ----------

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    /** A stone basin with water from y=2 to y=4 over [x0, x0+w) x [z0, z0+w); floor at y=1. */
    private static void pool(GameTestHelper h, Block water, int x0, int z0, int w) {
        for (int x = x0 - 1; x <= x0 + w; x++) {
            for (int z = z0 - 1; z <= z0 + w; z++) {
                h.setBlock(x, 1, z, Blocks.STONE);
                boolean wall = x < x0 || z < z0 || x >= x0 + w || z >= z0 + w;
                for (int y = 2; y <= 5; y++) {
                    h.setBlock(x, y, z, wall ? Blocks.STONE.defaultBlockState()
                        : (y <= 4 ? water.defaultBlockState() : Blocks.AIR.defaultBlockState()));
                }
            }
        }
    }

    /** A survival mock player at a test-relative position, with its water state worked out. */
    private static Player playerAt(GameTestHelper h, double x, double y, double z) {
        Player p = h.makeMockPlayer(GameType.SURVIVAL);
        Vec3 abs = h.absoluteVec(new Vec3(x, y, z));
        p.setPos(abs.x, abs.y, abs.z);
        p.baseTick();
        return p;
    }

    private static double swimModifier(Player p) {
        AttributeModifier m = p.getAttribute(NeoForgeMod.SWIM_SPEED).getModifier(FlipperLogic.SWIM_ID);
        return m == null ? 0 : m.amount();
    }

    private static double landModifier(Player p) {
        AttributeModifier m = p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(FlipperLogic.LAND_ID);
        return m == null ? 0 : m.amount();
    }

    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) h.fail(what);
    }

    private static void near(GameTestHelper h, double actual, double expected, String what) {
        check(h, Math.abs(actual - expected) < 1e-6, what + ": expected " + expected + ", got " + actual);
    }

    private static ItemStack oak() {
        return new ItemStack(FFItems.get("oak"));
    }

    // ---------- speed ----------

    /** In fresh water: the full bonus while swimming, the small one while walking or paddling; no land penalty. */
    @GameTest(template = T)
    public static void freshWaterSwimBonus(GameTestHelper h) {
        pool(h, Blocks.WATER, 4, 4, 4);
        Player p = playerAt(h, 6.5, 2.2, 6.5);
        check(h, FlipperLogic.inSwimmableFluid(p), "player in the pool is not counted as in water");
        p.setItemSlot(EquipmentSlot.FEET, oak());
        FlipperLogic.update(p);
        near(h, swimModifier(p), FFConfig.WADE_SPEED_BONUS.get(), "swim modifier walking in fresh water");
        near(h, landModifier(p), 0, "land modifier in fresh water");
        p.setSwimming(true);
        FlipperLogic.update(p);
        near(h, swimModifier(p), FFConfig.SWIM_SPEED_BONUS.get(), "swim modifier swimming in fresh water");
        near(h, p.getAttributeValue(NeoForgeMod.SWIM_SPEED), 1 + FFConfig.SWIM_SPEED_BONUS.get(), "swim speed attribute while swimming");
        h.succeed();
    }

    /** TFC salt water and river water count as water too. */
    @GameTest(template = T)
    public static void tfcWaterSwimBonus(GameTestHelper h) {
        for (String fluid : List.of("tfc:fluid/salt_water", "tfc:fluid/river_water")) {
            pool(h, block(fluid), 4, 4, 4);
            Player p = playerAt(h, 6.5, 2.2, 6.5);
            check(h, FlipperLogic.inSwimmableFluid(p), "player in " + fluid + " is not counted as in water");
            p.setItemSlot(EquipmentSlot.FEET, oak());
            p.setSwimming(true);
            FlipperLogic.update(p);
            near(h, swimModifier(p), FFConfig.SWIM_SPEED_BONUS.get(), "swim modifier in " + fluid);
            near(h, landModifier(p), 0, "land modifier in " + fluid);
        }
        h.succeed();
    }

    /** A TFC river current pushes a player without flippers, and not one wearing them. */
    @GameTest(template = T)
    public static void riverCurrentIgnored(GameTestHelper h) {
        Block river = block("tfc:fluid/river_water");
        net.minecraft.world.level.block.state.BlockState flowing = river.defaultBlockState();
        for (net.minecraft.world.level.block.state.properties.Property<?> prop : flowing.getProperties()) {
            if (prop.getName().equals("flow")) flowing = withValue(flowing, prop, "s");
        }
        pool(h, river, 4, 4, 4);
        for (int x = 4; x < 8; x++) for (int y = 2; y <= 4; y++) for (int z = 4; z < 8; z++) h.setBlock(x, y, z, flowing);

        Player bare = playerAt(h, 6.5, 2.2, 6.5);
        bare.setDeltaMovement(Vec3.ZERO);
        bare.baseTick();
        check(h, bare.getDeltaMovement().horizontalDistanceSqr() > 1e-8, "river current does not push a player without flippers");

        Player finned = playerAt(h, 6.5, 2.2, 6.5);
        finned.setItemSlot(EquipmentSlot.FEET, oak());
        finned.setDeltaMovement(Vec3.ZERO);
        finned.baseTick();
        near(h, finned.getDeltaMovement().horizontalDistanceSqr(), 0, "river push on a player wearing flippers");
        h.succeed();
    }

    private static <T extends Comparable<T>> net.minecraft.world.level.block.state.BlockState withValue(
            net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.state.properties.Property<T> prop, String name) {
        return prop.getValue(name).map(v -> state.setValue(prop, v)).orElse(state);
    }

    /** On land: the walking penalty applies. Taking the flippers off removes both modifiers. */
    @GameTest(template = T)
    public static void landPenaltyAndRemoval(GameTestHelper h) {
        h.setBlock(10, 1, 10, Blocks.STONE);
        Player p = playerAt(h, 10.5, 2, 10.5);
        check(h, !FlipperLogic.inSwimmableFluid(p), "player on stone is counted as in water");
        double walk = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
        p.setItemSlot(EquipmentSlot.FEET, oak());
        FlipperLogic.update(p);
        near(h, landModifier(p), -FFConfig.LAND_SPEED_PENALTY.get(), "land modifier on land");
        near(h, p.getAttributeValue(Attributes.MOVEMENT_SPEED), walk * (1 - FFConfig.LAND_SPEED_PENALTY.get()), "walking speed on land");

        p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        FlipperLogic.update(p);
        near(h, landModifier(p), 0, "land modifier after taking flippers off");
        near(h, swimModifier(p), 0, "swim modifier after taking flippers off");
        near(h, p.getAttributeValue(Attributes.MOVEMENT_SPEED), walk, "walking speed after taking flippers off");
        h.succeed();
    }

    /** Other boots do nothing. */
    @GameTest(template = T)
    public static void otherBootsDoNothing(GameTestHelper h) {
        pool(h, Blocks.WATER, 4, 4, 4);
        Player p = playerAt(h, 6.5, 2.2, 6.5);
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(net.minecraft.world.item.Items.LEATHER_BOOTS));
        FlipperLogic.update(p);
        near(h, swimModifier(p), 0, "swim modifier with leather boots");
        h.succeed();
    }

    // ---------- durability ----------

    /** One point of wear per wearInterval ticks of moving through water; none standing still in water or walking on land. */
    @GameTest(template = T)
    public static void wearOnlyWhenUsed(GameTestHelper h) {
        int interval = FFConfig.WEAR_INTERVAL.get();
        pool(h, Blocks.WATER, 2, 2, 12);
        Player swimmer = playerAt(h, 2.5, 2.2, 6.5);
        swimmer.setItemSlot(EquipmentSlot.FEET, oak());
        FlipperLogic.update(swimmer);
        for (int t = 0; t < interval * 3; t++) {
            swimmer.setPos(2.5 + (t % 90) * 0.1, swimmer.getY(), swimmer.getZ());
            FlipperLogic.update(swimmer);
        }
        int dmg = swimmer.getItemBySlot(EquipmentSlot.FEET).getDamageValue();
        check(h, dmg == 3, "expected 3 wear after " + interval * 3 + " ticks moving in water, got " + dmg);

        Player floater = playerAt(h, 8.5, 2.2, 10.5);
        floater.setItemSlot(EquipmentSlot.FEET, oak());
        for (int t = 0; t < interval * 3; t++) FlipperLogic.update(floater);
        check(h, floater.getItemBySlot(EquipmentSlot.FEET).getDamageValue() == 0, "flippers wore down standing still in water");

        h.setBlock(20, 1, 20, Blocks.STONE);
        Player walker = playerAt(h, 20.5, 2, 20.5);
        walker.setItemSlot(EquipmentSlot.FEET, oak());
        for (int t = 0; t < interval * 3; t++) {
            walker.setPos(walker.getX(), walker.getY(), walker.getZ() + (t % 2 == 0 ? 0.1 : -0.1));
            FlipperLogic.update(walker);
        }
        check(h, walker.getItemBySlot(EquipmentSlot.FEET).getDamageValue() == 0, "flippers wore down on land");
        h.succeed();
    }

    /** A pair with 1 durability left breaks on the next wear and the slot empties. */
    @GameTest(template = T)
    public static void breaksWhenWornOut(GameTestHelper h) {
        pool(h, Blocks.WATER, 4, 4, 4);
        Player p = playerAt(h, 6.5, 2.2, 6.5);
        ItemStack worn = oak();
        worn.setDamageValue(worn.getMaxDamage() - 1);
        p.setItemSlot(EquipmentSlot.FEET, worn);
        p.setSwimming(true);
        for (int t = 0; t < FFConfig.WEAR_INTERVAL.get(); t++) FlipperLogic.update(p);
        check(h, p.getItemBySlot(EquipmentSlot.FEET).isEmpty(), "worn-out flippers did not break");
        FlipperLogic.update(p);
        near(h, swimModifier(p), 0, "swim modifier after the flippers broke");
        h.succeed();
    }

    // ---------- recipes ----------

    /** Repair: flippers plus two lumber restore twice repairPerLumber; flippers plus stone do not match. */
    @GameTest(template = T)
    public static void repairRecipe(GameTestHelper h) {
        FlipperRepairRecipe recipe = new FlipperRepairRecipe(CraftingBookCategory.EQUIPMENT);
        ItemStack worn = oak();
        worn.setDamageValue(300);
        ItemStack lumber = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tfc:wood/lumber/birch")));
        CraftingInput input = CraftingInput.of(2, 2, List.of(worn, lumber, lumber.copy(), ItemStack.EMPTY));
        check(h, recipe.matches(input, h.getLevel()), "flippers + 2 lumber does not match the repair recipe");
        ItemStack out = recipe.assemble(input, h.getLevel().registryAccess());
        check(h, out.getDamageValue() == 300 - 2 * FFConfig.REPAIR_PER_LUMBER.get(), "repair left damage " + out.getDamageValue());

        CraftingInput wrong = CraftingInput.of(2, 1, List.of(worn, new ItemStack(Blocks.STONE)));
        check(h, !recipe.matches(wrong, h.getLevel()), "flippers + stone matched the repair recipe");
        CraftingInput fresh = CraftingInput.of(2, 1, List.of(oak(), lumber));
        check(h, !recipe.matches(fresh, h.getLevel()), "undamaged flippers matched the repair recipe");
        h.succeed();
    }

    /** TFC wood recipes load; AFC and Beneath ones only when those mods are present (they are not in the dev run). */
    @GameTest(template = T)
    public static void craftingRecipesLoad(GameTestHelper h) {
        var recipes = h.getLevel().getRecipeManager();
        check(h, recipes.byKey(FirmaFins.id("oak_flippers")).isPresent(), "oak flippers recipe missing");
        check(h, recipes.byKey(FirmaFins.id("white_cedar_flippers")).isPresent(), "white cedar flippers recipe missing");
        boolean afc = net.neoforged.fml.ModList.get().isLoaded("afc");
        check(h, recipes.byKey(FirmaFins.id("teak_flippers")).isPresent() == afc, "teak flippers recipe present without AFC");
        check(h, recipes.byKey(FirmaFins.id("flipper_repair")).isPresent(), "repair recipe missing");
        h.succeed();
    }
}
