package dev.travelboy.firmafins.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;

import dev.travelboy.firmafins.logic.FlipperLogic;

/**
 * Two hooks for flipper wearers:
 * <ul>
 *   <li>TFC river currents do not push them. Overrides NeoForge's per-fluid push check, which
 *       {@code Entity.updateFluidHeightAndDoFluidPushing} asks for every fluid block the player touches. Pushing of
 *       the local player runs on the client, so this is read on both sides.</li>
 *   <li>Each footstep on land also slaps wetly (hard ground) or flaps (soft ground), after the block's own step sound.</li>
 * </ul>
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

    @Inject(method = "playStepSound", at = @At("TAIL"))
    private void firmafins$flipperStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        FlipperLogic.playFlipperStep((Player) (Object) this, pos, state);
    }
}
