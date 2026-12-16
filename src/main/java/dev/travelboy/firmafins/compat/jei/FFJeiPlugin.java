package dev.travelboy.firmafins.compat.jei;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.fml.ModList;

import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.compat.viewer.RepairDisplays;

/**
 * JEI support, loaded only by JEI (through {@link JeiPlugin}): the same worked repair examples as in EMI, shown as
 * crafting recipes, and an info page on every pair. When EMI is also installed it shows our own EMI plugin, so this
 * one registers nothing (EMI would otherwise import it a second time through JEMI).
 */
@JeiPlugin
public class FFJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return FirmaFins.id("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (ModList.get().isLoaded("emi")) return;
        Ingredient lumber = Ingredient.of(FFTags.FLIPPER_REPAIR);
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        for (RepairDisplays.Example ex : RepairDisplays.examples()) {
            NonNullList<Ingredient> in = NonNullList.create();
            in.add(Ingredient.of(ex.worn()));
            for (int i = 0; i < RepairDisplays.LUMBER; i++) in.add(lumber);
            recipes.add(new RecipeHolder<>(FirmaFins.id("flipper_repair/" + ex.wood().name()),
                new ShapelessRecipe("", CraftingBookCategory.EQUIPMENT, ex.mended(), in)));
        }
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
        registration.addIngredientInfo(RepairDisplays.flippers(), VanillaTypes.ITEM_STACK, RepairDisplays.info().toArray(Component[]::new));
    }
}
