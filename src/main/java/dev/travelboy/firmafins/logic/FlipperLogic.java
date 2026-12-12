package dev.travelboy.firmafins.logic;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.dries007.tfc.common.fluids.TFCFluids;

import dev.travelboy.firmafins.FFConfig;
import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.api.FlipperSpeedEvent;
import dev.travelboy.firmafins.compat.CuriosCompat;
import dev.travelboy.firmafins.registry.FFSounds;

/**
 * What flippers do, run once per player tick on the server.
 *
 * <p>Two transient attribute modifiers with fixed ids, so they never stack and vanish on logout:
 * <ul>
 *   <li>{@code firmafins:swim_speed} on {@code neoforge:swim_speed}: +{@code swimSpeedBonus} of the base value while
 *       the player really swims (sprinting in water, the swimming pose), +{@code wadeSpeedBonus} while walking along
 *       the bottom or paddling. NeoForge applies swim speed in every fluid that uses the water movement code, which
 *       includes TFC's salt, spring and river water.</li>
 *   <li>{@code firmafins:land_speed} on {@code minecraft:movement_speed}, -{@code landSpeedPenalty} of the total,
 *       only while the player is out of the water.</li>
 * </ul>
 * Modifiers sync to the client with the vanilla attribute packet. They are only touched when the value changes,
 * so no packet is sent on a steady tick.
 *
 * <p>Wear: a tick counts as use while the player swims, or moves through water. Every {@code wearInterval} ticks of
 * use cost one durability. Standing still in water or walking on land does not wear the flippers. The counter lives
 * in memory only, so at most one interval of use is lost on logout.
 */
public final class FlipperLogic {
    public static final ResourceLocation SWIM_ID = FirmaFins.id("swim_speed");
    public static final ResourceLocation LAND_ID = FirmaFins.id("land_speed");

    /** Movement below this many blocks per tick does not count as using the flippers. */
    private static final double MIN_MOVE = 0.01;

    /** Per player: position last tick and ticks of use since the last point of wear. */
    private static final Map<Player, Use> USE = new WeakHashMap<>();

    private static final class Use {
        Vec3 last;
        int ticks;
    }

    /**
     * A worn pair. {@code slot} is {@link EquipmentSlot#FEET} for the boots slot; {@code curioSlot} is a Curios
     * {@code SlotContext} (kept as Object so this class loads without Curios) for a Curios slot.
     */
    public record Worn(ItemStack stack, @Nullable EquipmentSlot slot, @Nullable Object curioSlot) {}

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) update(player);
    }

    /** The flippers a player wears: the boots slot first, then a Curios feet slot. Worn in both, only one counts. */
    public static Optional<Worn> findWorn(Player player) {
        if (FFConfig.get(FFConfig.ALLOW_BOOTS_SLOT)) {
            ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
            if (feet.is(FFTags.FLIPPERS)) return Optional.of(new Worn(feet, EquipmentSlot.FEET, null));
        }
        if (FFConfig.get(FFConfig.ALLOW_CURIOS_SLOT) && ModList.get().isLoaded("curios")) {
            return CuriosCompat.findFlippers(player);
        }
        return Optional.empty();
    }

    /** In any fluid the player swims in: vanilla water, or a modded fluid type such as TFC salt water. Not lava. */
    public static boolean inSwimmableFluid(Player player) {
        return player.isInWater() || player.isInFluidType((type, height) ->
            type != NeoForgeMod.LAVA_TYPE.value() && type != NeoForgeMod.EMPTY_TYPE.value() && player.canSwimInFluidType(type));
    }

    /**
     * True when this player wears flippers and touches TFC river water, so river currents should not push them.
     * Called from {@code PlayerMixin} for each fluid block during fluid pushing, on the client for the local player.
     */
    public static boolean ignoresRiverCurrent(Player player) {
        if (!FFConfig.get(FFConfig.IGNORE_RIVER_CURRENT) || !touchesRiverWater(player)) return false;
        return findWorn(player).isPresent();
    }

    /**
     * The extra footstep of a flipper wearer on land, called after the block's own step sound (both sides, like the
     * vanilla step: the server sends it to others, the client plays it for the walker). Hard ground, pickaxe and axe
     * blocks (stone, tiles, wood), gets a wet slap; soft ground, the blocks a shovel mines (dirt, grass, sand, gravel,
     * snow), a soft flap.
     */
    public static void playFlipperStep(Player player, BlockPos pos, BlockState state) {
        if (!FFConfig.get(FFConfig.STEP_SOUNDS) || player.isInWater() || player.isSpectator() || player.isCrouching()) return;
        SoundEvent sound;
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) sound = FFSounds.STEP_FLAP.get();
        else if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_AXE)) sound = FFSounds.STEP_SLAP.get();
        else return;
        if (findWorn(player).isEmpty()) return;
        player.playSound(sound, 0.45F, 0.9F + player.getRandom().nextFloat() * 0.2F);
    }

    private static boolean touchesRiverWater(Player player) {
        AABB box = player.getBoundingBox().deflate(0.001);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX); x < Mth.ceil(box.maxX); x++)
            for (int y = Mth.floor(box.minY); y < Mth.ceil(box.maxY); y++)
                for (int z = Mth.floor(box.minZ); z < Mth.ceil(box.maxZ); z++)
                    if (player.level().getFluidState(pos.set(x, y, z)).getType() == TFCFluids.RIVER_WATER.get()) return true;
        return false;
    }

    /** One tick of flipper work for this player: speed modifiers and wear. Public for the GameTests. */
    public static void update(Player player) {
        Optional<Worn> worn = findWorn(player);
        Use use = USE.computeIfAbsent(player, p -> new Use());
        Vec3 pos = player.position();
        boolean moved = use.last != null && use.last.distanceToSqr(pos) > MIN_MOVE * MIN_MOVE;
        use.last = pos;

        double swim = 0, land = 0;
        if (worn.isPresent()) {
            boolean inWater = inSwimmableFluid(player);
            boolean swimming = inWater && player.isSwimming();
            double bonus = swimming ? FFConfig.get(FFConfig.SWIM_SPEED_BONUS) : FFConfig.get(FFConfig.WADE_SPEED_BONUS);
            FlipperSpeedEvent event = NeoForge.EVENT_BUS.post(new FlipperSpeedEvent(player, worn.get().stack(), inWater, swimming,
                bonus, inWater ? 0 : FFConfig.get(FFConfig.LAND_SPEED_PENALTY)));
            swim = event.getSwimBonus();
            land = event.getLandPenalty();

            int interval = FFConfig.get(FFConfig.WEAR_INTERVAL);
            if (inWater && interval > 0 && (swimming || moved) && ++use.ticks >= interval) {
                use.ticks = 0;
                wear(player, worn.get());
            }
        }
        setModifier(player, NeoForgeMod.SWIM_SPEED, SWIM_ID, swim, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setModifier(player, Attributes.MOVEMENT_SPEED, LAND_ID, -land, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** One point of wear. Breaking plays the normal break sound and particles; creative players take no wear. */
    public static void wear(Player player, Worn worn) {
        if (worn.slot() != null) {
            worn.stack().hurtAndBreak(1, player, worn.slot());
        } else if (worn.curioSlot() != null) {
            CuriosCompat.wear(player, worn);
        }
    }

    private static void setModifier(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) return;
        AttributeModifier current = inst.getModifier(id);
        if (amount == 0) {
            if (current != null) inst.removeModifier(id);
            return;
        }
        if (current != null && current.amount() == amount && current.operation() == op) return;
        inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
    }

    private FlipperLogic() {}
}
