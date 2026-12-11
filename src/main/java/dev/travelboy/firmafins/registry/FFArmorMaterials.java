package dev.travelboy.firmafins.registry;

import java.util.EnumMap;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.FirmaFins;

/**
 * The one armour material all flippers share: no protection, repaired with {@code #firmafins:flipper_repair}.
 * The layer texture here is only a fallback; each wood supplies its own through
 * {@link dev.travelboy.firmafins.item.FlipperItem#getArmorTexture}.
 */
public final class FFArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, FirmaFins.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FLIPPERS = MATERIALS.register("flippers", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type t : ArmorItem.Type.values()) defense.put(t, 0);
        return new ArmorMaterial(defense, 1, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(FFTags.FLIPPER_REPAIR),
            List.of(new ArmorMaterial.Layer(FirmaFins.id("flippers"))), 0f, 0f);
    });

    private FFArmorMaterials() {}
}
