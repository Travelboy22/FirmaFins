package dev.travelboy.firmafins.api;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

/**
 * Fired on the NeoForge event bus, server side, every tick for each player wearing flippers, before the speed
 * modifiers are applied. Listeners can change both values, for example per wood, per biome or for a quest reward.
 * Setting both to 0 turns the flippers off for that tick.
 *
 * <p>KubeJS (server script):
 * <pre>{@code
 * NativeEvents.onEvent('dev.travelboy.firmafins.api.FlipperSpeedEvent', e => {
 *   if (e.stack.id == 'firmafins:ironwood_flippers') e.swimBonus = e.swimBonus * 1.5
 * })
 * }</pre>
 */
public class FlipperSpeedEvent extends Event {
    private final Player player;
    private final ItemStack stack;
    private final boolean inWater;
    private final boolean swimming;
    private double swimBonus;
    private double landPenalty;

    public FlipperSpeedEvent(Player player, ItemStack stack, boolean inWater, boolean swimming, double swimBonus, double landPenalty) {
        this.player = player;
        this.stack = stack;
        this.inWater = inWater;
        this.swimming = swimming;
        this.swimBonus = swimBonus;
        this.landPenalty = landPenalty;
    }

    public Player getPlayer() { return player; }

    /** The worn flippers. Do not change it here; use a copy if you need one. */
    public ItemStack getStack() { return stack; }

    /** Whether the player is in a fluid they can swim in (any water, TFC salt and river water included). */
    public boolean isInWater() { return inWater; }

    /** Whether the player is really swimming (sprinting in water, the swimming pose) rather than walking or paddling. */
    public boolean isSwimming() { return swimming; }

    /**
     * Extra speed in water as a fraction (0.75 = 75 percent faster). Starts at {@code swimSpeedBonus} while swimming,
     * {@code wadeSpeedBonus} otherwise.
     */
    public double getSwimBonus() { return swimBonus; }

    public void setSwimBonus(double swimBonus) { this.swimBonus = Math.max(0, swimBonus); }

    /** Walking speed lost as a fraction (0.15 = 15 percent slower). Starts at the config value on land, 0 in water. */
    public double getLandPenalty() { return landPenalty; }

    public void setLandPenalty(double landPenalty) { this.landPenalty = Math.max(0, Math.min(1, landPenalty)); }
}
