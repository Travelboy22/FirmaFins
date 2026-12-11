package dev.travelboy.firmafins.client;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.registry.FFItems;

/**
 * Client setup: bakes {@link FlipperModel}, gives every flipper item that model when worn in the boots slot and,
 * with Curios, the same look in a Curios feet slot ({@link FlipperCurioRenderer}).
 */
@EventBusSubscriber(modid = FirmaFins.MOD_ID, value = Dist.CLIENT)
public final class FFClient {
    @Nullable
    private static FlipperModel model;

    /** The baked model, or null before the first resource load. */
    @Nullable
    public static FlipperModel model() {
        return model;
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FlipperModel.LAYER, FlipperModel::createLayer);
    }

    /** Rebaked on every resource reload, after the layer definitions are known. */
    @SubscribeEvent
    static void bake(EntityRenderersEvent.AddLayers event) {
        model = new FlipperModel(event.getEntityModels().bakeLayer(FlipperModel.LAYER));
    }

    @SubscribeEvent
    static void extensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions ext = new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (model == null) return original;
                model.setSwim(entity.getSwimAmount(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)));
                return model;
            }
        };
        event.registerItem(ext, FFItems.FLIPPERS.values().stream().map(d -> (Item) d.get()).toArray(Item[]::new));
    }

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("curios")) event.enqueueWork(FlipperCurioRenderer::registerAll);
    }

    private FFClient() {}
}
