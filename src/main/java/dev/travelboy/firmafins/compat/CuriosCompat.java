package dev.travelboy.firmafins.compat;

import java.util.Optional;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.logic.FlipperLogic;

/**
 * The only server-side class that touches the Curios API. Only called after checking that Curios is loaded.
 * Flippers are allowed in the feet slot by the item tag {@code curios:feet}; the slot itself is given to players by
 * {@code data/firmafins/curios/entities/flippers.json}.
 */
public final class CuriosCompat {
    public static Optional<FlipperLogic.Worn> findFlippers(Player player) {
        return CuriosApi.getCuriosInventory(player)
            .flatMap(inv -> inv.findFirstCurio(s -> s.is(FFTags.FLIPPERS), "feet"))
            .map(r -> new FlipperLogic.Worn(r.stack(), null, r.slotContext()));
    }

    public static void wear(Player player, FlipperLogic.Worn worn) {
        if (!(player.level() instanceof ServerLevel level)) return;
        SlotContext ctx = (SlotContext) worn.curioSlot();
        worn.stack().hurtAndBreak(1, level, player, item -> CuriosApi.broadcastCurioBreakEvent(ctx));
    }

    private CuriosCompat() {}
}
