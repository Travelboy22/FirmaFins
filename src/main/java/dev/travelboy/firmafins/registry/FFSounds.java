package dev.travelboy.firmafins.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.firmafins.FirmaFins;

/** Footsteps in flippers: a wet slap on hard ground (stone, tiles, planks), a soft flap on soft ground (dirt, grass, sand). */
public final class FFSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, FirmaFins.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> STEP_SLAP =
        SOUNDS.register("step.slap", () -> SoundEvent.createVariableRangeEvent(FirmaFins.id("step.slap")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STEP_FLAP =
        SOUNDS.register("step.flap", () -> SoundEvent.createVariableRangeEvent(FirmaFins.id("step.flap")));

    private FFSounds() {}
}
