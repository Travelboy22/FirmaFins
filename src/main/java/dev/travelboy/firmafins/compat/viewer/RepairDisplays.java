package dev.travelboy.firmafins.compat.viewer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredItem;

import dev.travelboy.firmafins.FFConfig;
import dev.travelboy.firmafins.item.FlipperItem;
import dev.travelboy.firmafins.item.Wood;
import dev.travelboy.firmafins.registry.FFItems;

/**
 * What the recipe viewers show for {@code firmafins:flipper_repair}, a special recipe they cannot list on their own:
 * one worked example per pair (worn flippers plus two lumber gives the mended pair), and an info page on every pair.
 */
public final class RepairDisplays {
    /** Lumber in each worked example. */
    public static final int LUMBER = 2;

    public record Example(Wood wood, ItemStack worn, ItemStack mended) {}

    /** Pairs of the woods whose mod is loaded (AFC and Beneath pairs only with those mods). */
    public static List<ItemStack> flippers() {
        List<ItemStack> out = new ArrayList<>();
        for (Map.Entry<Wood, DeferredItem<FlipperItem>> e : FFItems.FLIPPERS.entrySet()) {
            if (ModList.get().isLoaded(e.getKey().modId())) out.add(new ItemStack(e.getValue().get()));
        }
        return out;
    }

    public static List<Example> examples() {
        int per = FFConfig.get(FFConfig.REPAIR_PER_LUMBER);
        List<Example> out = new ArrayList<>();
        for (ItemStack pair : flippers()) {
            int max = pair.getMaxDamage();
            int worn = Math.min(max - 1, (LUMBER + 1) * per);
            ItemStack wornStack = pair.copy();
            wornStack.setDamageValue(worn);
            ItemStack mended = pair.copy();
            mended.setDamageValue(Math.max(0, worn - LUMBER * per));
            out.add(new Example(((FlipperItem) pair.getItem()).wood(), wornStack, mended));
        }
        return out;
    }

    public static List<Component> info() {
        return List.of(
            Component.translatable("firmafins.info.flippers.wear"),
            Component.translatable("firmafins.info.flippers.repair", FFConfig.get(FFConfig.REPAIR_PER_LUMBER)));
    }

    private RepairDisplays() {}
}
