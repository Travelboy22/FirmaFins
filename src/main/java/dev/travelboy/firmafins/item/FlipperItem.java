package dev.travelboy.firmafins.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.fml.ModList;

import dev.travelboy.firmafins.FFConfig;
import dev.travelboy.firmafins.FirmaFins;
import dev.travelboy.firmafins.registry.FFArmorMaterials;

/**
 * A pair of wooden flippers. A boots-slot armour item with no protection; the speed effects are not item attributes
 * but come from {@link dev.travelboy.firmafins.logic.FlipperLogic}, so they work the same from a Curios slot and
 * the land penalty can switch off in water.
 *
 * <p>Worn, the flippers draw with {@link dev.travelboy.firmafins.client.FlipperModel}: fins in front of the feet,
 * textured per wood from {@code textures/models/armor/<wood>_flippers.png}.
 */
public class FlipperItem extends ArmorItem {
    private final Wood wood;
    private final ResourceLocation wornTexture;

    public FlipperItem(Wood wood, Properties properties) {
        super(FFArmorMaterials.FLIPPERS, Type.BOOTS, properties);
        this.wood = wood;
        this.wornTexture = FirmaFins.id("textures/models/armor/" + wood.name() + "_flippers.png");
    }

    public Wood wood() {
        return wood;
    }

    public ResourceLocation wornTexture() {
        return wornTexture;
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return wornTexture;
    }

    /** No armour attributes, so the tooltip shows no empty "When on Feet:" section. */
    @Override
    @SuppressWarnings("deprecation")
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return ItemAttributeModifiers.EMPTY;
    }

    /** The boots slot can be switched off in the config, leaving only the Curios feet slot. */
    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity) {
        return armorType == EquipmentSlot.FEET && FFConfig.get(FFConfig.ALLOW_BOOTS_SLOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int swim = (int) Math.round(FFConfig.get(FFConfig.SWIM_SPEED_BONUS) * 100);
        int wade = (int) Math.round(FFConfig.get(FFConfig.WADE_SPEED_BONUS) * 100);
        int land = (int) Math.round(FFConfig.get(FFConfig.LAND_SPEED_PENALTY) * 100);
        if (swim > 0) tooltip.add(Component.translatable("tooltip.firmafins.swim", swim).withStyle(ChatFormatting.BLUE));
        if (wade > 0) tooltip.add(Component.translatable("tooltip.firmafins.wade", wade).withStyle(ChatFormatting.BLUE));
        if (FFConfig.get(FFConfig.IGNORE_RIVER_CURRENT)) tooltip.add(Component.translatable("tooltip.firmafins.river").withStyle(ChatFormatting.BLUE));
        if (land > 0) tooltip.add(Component.translatable("tooltip.firmafins.land", land).withStyle(ChatFormatting.RED));
        boolean boots = FFConfig.get(FFConfig.ALLOW_BOOTS_SLOT);
        boolean curios = FFConfig.get(FFConfig.ALLOW_CURIOS_SLOT) && ModList.get().isLoaded("curios");
        String where = boots && curios ? "both" : curios ? "curios" : "boots";
        tooltip.add(Component.translatable("tooltip.firmafins.worn." + where).withStyle(ChatFormatting.GRAY));
    }
}
