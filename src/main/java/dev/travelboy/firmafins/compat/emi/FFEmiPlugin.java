package dev.travelboy.firmafins.compat.emi;

import java.util.ArrayList;
import java.util.List;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;

import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.compat.viewer.RepairDisplays;

/**
 * EMI support, loaded only by EMI (through {@link EmiEntrypoint}). The repair recipe is a special recipe EMI cannot
 * list, so this adds one worked crafting example per pair (worn flippers plus two lumber gives the mended pair) and
 * an info page on every pair.
 */
@EmiEntrypoint
public class FFEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        EmiIngredient lumber = EmiIngredient.of(FFTags.FLIPPER_REPAIR);
        for (RepairDisplays.Example ex : RepairDisplays.examples()) {
            List<EmiIngredient> in = new ArrayList<>();
            in.add(EmiStack.of(ex.worn()));
            for (int i = 0; i < RepairDisplays.LUMBER; i++) in.add(lumber);
            registry.addRecipe(new EmiCraftingRecipe(in, EmiStack.of(ex.mended()),
                FirmaFins.id("/flipper_repair/" + ex.wood().name()), true));
        }
        List<EmiIngredient> pairs = RepairDisplays.flippers().stream().map(s -> (EmiIngredient) EmiStack.of(s)).toList();
        registry.addRecipe(new EmiInfoRecipe(pairs, RepairDisplays.info(), FirmaFins.id("/info/flippers")));
    }
}
