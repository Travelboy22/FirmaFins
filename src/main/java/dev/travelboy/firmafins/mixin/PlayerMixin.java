package dev.travelboy.firmafins.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;

import dev.travelboy.firmafins.logic.FlipperLogic;

/**
 * Players wearing flippers are not pushed by TFC river currents. Overrides NeoForge's per-fluid push check, which
 * {@code Entity.updateFluidHeightAndDoFluidPushing} asks for every fluid block the player touches. Pushing of the
 * local player runs on the client, so this is read on both sides.
 */
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {
    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isPushedByFluid(FluidType type) {
        if (FlipperLogic.ignoresRiverCurrent((Player) (Object) this)) return false;
        return this.isPushedByFluid() && type.canPushEntity(this);
    }
}
