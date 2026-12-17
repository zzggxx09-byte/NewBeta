package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

// Рятувальний жилет: слот нагрудника, без броні від прямих ударів
public class ItemLifeVest extends ItemArmor {

    public static Item lifeVest;

    @SideOnly(Side.CLIENT)
    private ModelBiped model;

    private ItemLifeVest(ArmorMaterial material) {
        super(material, 0, 1); // 1 = нагрудник (chestplate)
        this.setMaxStackSize(1);
        this.setUnlocalizedName("life_vest");
        this.setTextureName(NewBeta.MODID + ":life_vest");
        this.setCreativeTab(CreativeTabs.tabMisc);
        GameRegistry.registerItem(this, "life_vest");
    }

    public static void register() {
        // 0 захисту у всіх слотах: від прямих ударів мобів не рятує
        ArmorMaterial material = EnumHelper.addArmorMaterial(
                "LIFE_VEST", 0, new int[] { 0, 0, 0, 0 }, 0);
        lifeVest = new ItemLifeVest(material);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return NewBeta.MODID + ":textures/models/armor/life_vest_layer_1.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        if (model == null) model = new ModelBiped(1.0F);

        model.bipedHead.showModel = false;
        model.bipedHeadwear.showModel = false;
        model.bipedBody.showModel = true;
        model.bipedRightArm.showModel = true;
        model.bipedLeftArm.showModel = true;
        model.bipedRightLeg.showModel = false;
        model.bipedLeftLeg.showModel = false;

        model.isSneak = entity.isSneaking();
        model.isRiding = entity.isRiding();
        model.isChild = false;
        model.onGround = entity.swingProgress;
        model.aimedBow = false;
        model.heldItemRight = entity.getHeldItem() != null ? 1 : 0;

        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (player.getItemInUseCount() > 0 && player.getHeldItem() != null) {
                EnumAction action = player.getHeldItem().getItemUseAction();
                if (action == EnumAction.block) model.heldItemRight = 3;
                if (action == EnumAction.bow) model.aimedBow = true;
            }
        }
        return model;
    }
}
