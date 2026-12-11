package dev.travelboy.firmafins.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import dev.travelboy.firmafins.FFTags;
import dev.travelboy.firmafins.item.FlipperItem;
import dev.travelboy.firmafins.registry.FFItems;

/**
 * Draws flippers worn in a Curios slot with the same {@link FlipperModel} as the boots slot, posed like the
 * wearer's legs. Skipped when the boots slot also holds flippers, so a pair is never drawn twice.
 * Only loaded when Curios is installed.
 */
public class FlipperCurioRenderer implements ICurioRenderer {
    static void registerAll() {
        FFItems.FLIPPERS.values().forEach(item -> CuriosRendererRegistry.register(item.get(), FlipperCurioRenderer::new));
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext, PoseStack pose,
                                                                          RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light,
                                                                          float limbSwing, float limbSwingAmount, float partialTicks,
                                                                          float ageInTicks, float netHeadYaw, float headPitch) {
        FlipperModel model = FFClient.model();
        if (model == null || !(stack.getItem() instanceof FlipperItem item)) return;
        if (!(parent.getModel() instanceof HumanoidModel wearer)) return;
        if (slotContext.entity().getItemBySlot(EquipmentSlot.FEET).is(FFTags.FLIPPERS)) return;

        wearer.copyPropertiesTo(model);
        model.setSwim(slotContext.entity().getSwimAmount(partialTicks));
        model.setAllVisible(false);
        model.rightLeg.visible = true;
        model.leftLeg.visible = true;
        VertexConsumer vc = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(item.wornTexture()), stack.hasFoil());
        model.renderToBuffer(pose, vc, light, OverlayTexture.NO_OVERLAY);
    }
}
