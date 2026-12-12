package dev.travelboy.firmafins;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

import dev.travelboy.firmafins.logic.FlipperLogic;
import dev.travelboy.firmafins.registry.FFArmorMaterials;
import dev.travelboy.firmafins.registry.FFCreativeTab;
import dev.travelboy.firmafins.registry.FFItems;
import dev.travelboy.firmafins.registry.FFRecipes;
import dev.travelboy.firmafins.registry.FFSounds;

/**
 * Firma Fins: wooden swim fins for TerraFirmaCraft.
 *
 * <p>One pair of flippers per wood (TFC, plus ArborFirmaCraft and Beneath woods when those mods are present),
 * carved from lumber with a knife and bound with leather and glue. Worn in the boots slot, or in a Curios feet slot
 * when Curios is installed, they raise swim speed and slow walking on land. All the work happens in
 * {@link FlipperLogic}, once per player tick on the server, through two transient attribute modifiers.
 */
@Mod(FirmaFins.MOD_ID)
public class FirmaFins {
    public static final String MOD_ID = "firmafins";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FirmaFins(IEventBus modBus, ModContainer container) {
        FFArmorMaterials.MATERIALS.register(modBus);
        FFItems.ITEMS.register(modBus);
        FFRecipes.SERIALIZERS.register(modBus);
        FFSounds.SOUNDS.register(modBus);
        FFCreativeTab.TABS.register(modBus);

        container.registerConfig(ModConfig.Type.SERVER, FFConfig.SERVER_SPEC);

        NeoForge.EVENT_BUS.addListener(FlipperLogic::onPlayerTick);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
