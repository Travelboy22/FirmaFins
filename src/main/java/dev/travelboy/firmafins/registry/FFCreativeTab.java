package dev.travelboy.firmafins.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.firmafins.FirmaFins;

/** The creative tab: flippers for every wood whose mod is installed. */
public final class FFCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FirmaFins.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("flippers", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.firmafins"))
        .icon(() -> FFItems.get("oak").getDefaultInstance())
        .displayItems((params, out) -> FFItems.FLIPPERS.forEach((wood, item) -> {
            if (wood.isPresent()) out.accept(item.get());
        }))
        .build());

    private FFCreativeTab() {}
}
