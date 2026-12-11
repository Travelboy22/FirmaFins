package dev.travelboy.firmafins;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Item tags the mod reads. Pack makers can add to them with a datapack or KubeJS. */
public final class FFTags {
    /** Items that act as flippers when worn on the feet (boots slot or Curios feet slot). All wood flippers by default. */
    public static final TagKey<Item> FLIPPERS = TagKey.create(Registries.ITEM, FirmaFins.id("flippers"));
    /** Items that repair flippers, in the crafting grid and in an anvil. {@code #tfc:lumber} by default. */
    public static final TagKey<Item> FLIPPER_REPAIR = TagKey.create(Registries.ITEM, FirmaFins.id("flipper_repair"));

    private FFTags() {}
}
