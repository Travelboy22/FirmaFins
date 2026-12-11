package dev.travelboy.firmafins.registry;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.item.FlipperItem;
import dev.travelboy.firmafins.item.Wood;

/** One {@code <wood>_flippers} item per {@link Wood}. */
public final class FFItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FirmaFins.MOD_ID);

    /** Durability of a new pair. Pack makers can change it per item with KubeJS ({@code maxDamage}). */
    public static final int DURABILITY = 360;

    public static final Map<Wood, DeferredItem<FlipperItem>> FLIPPERS = new LinkedHashMap<>();

    static {
        for (Wood wood : Wood.ALL) {
            FLIPPERS.put(wood, ITEMS.register(wood.name() + "_flippers",
                () -> new FlipperItem(wood, new Item.Properties().durability(DURABILITY))));
        }
    }

    public static FlipperItem get(String wood) {
        for (Map.Entry<Wood, DeferredItem<FlipperItem>> e : FLIPPERS.entrySet()) {
            if (e.getKey().name().equals(wood)) return e.getValue().get();
        }
        throw new IllegalArgumentException("No flippers for wood " + wood);
    }

    private FFItems() {}
}
