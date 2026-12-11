package dev.travelboy.firmafins.recipe;

import java.util.Optional;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import dev.travelboy.firmafins.FFConfig;
import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.registry.FFRecipes;

/**
 * Repair in the crafting grid: one worn pair of flippers ({@code #firmafins:flippers}) plus one to eight repair items
 * ({@code #firmafins:flipper_repair}, any TFC lumber by default). Each restores {@code repairPerLumber} durability.
 * Recipe file: {@code {"type": "firmafins:flipper_repair"}}.
 */
public class FlipperRepairRecipe extends CustomRecipe {
    public FlipperRepairRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return result(input).isPresent();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return result(input).orElse(ItemStack.EMPTY);
    }

    private static Optional<ItemStack> result(CraftingInput input) {
        ItemStack flippers = ItemStack.EMPTY;
        int lumber = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty()) continue;
            if (s.is(FFTags.FLIPPERS) && s.isDamageableItem()) {
                if (!flippers.isEmpty()) return Optional.empty();
                flippers = s;
            } else if (s.is(FFTags.FLIPPER_REPAIR)) {
                lumber++;
            } else {
                return Optional.empty();
            }
        }
        if (flippers.isEmpty() || lumber == 0 || flippers.getDamageValue() <= 0) return Optional.empty();
        ItemStack out = flippers.copyWithCount(1);
        out.setDamageValue(Math.max(0, flippers.getDamageValue() - lumber * FFConfig.get(FFConfig.REPAIR_PER_LUMBER)));
        return Optional.of(out);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return FFRecipes.FLIPPER_REPAIR.get();
    }
}
