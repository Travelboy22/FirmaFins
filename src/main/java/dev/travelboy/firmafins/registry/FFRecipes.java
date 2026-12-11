package dev.travelboy.firmafins.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.recipe.FlipperRepairRecipe;

/** The one special recipe: repairing flippers with lumber in the crafting grid ({@code firmafins:flipper_repair}). */
public final class FFRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, FirmaFins.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<FlipperRepairRecipe>> FLIPPER_REPAIR =
        SERIALIZERS.register("flipper_repair", () -> new SimpleCraftingRecipeSerializer<>(FlipperRepairRecipe::new));

    private FFRecipes() {}
}
