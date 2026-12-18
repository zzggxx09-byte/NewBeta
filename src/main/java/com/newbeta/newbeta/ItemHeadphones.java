package com.newbeta.newbeta;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

// Навушники: слот нагрудника, на гравці малюються як шолом
public class ItemHeadphones extends ItemArmor {

    public static Item headphones;

    @SideOnly(Side.CLIENT)
    private ModelBiped model;

    private ItemHeadphones(ArmorMaterial material) {
        super(material, 0, 1); // 1 = слот нагрудника
        this.setMaxStackSize(1);
        this.setUnlocalizedName("headphones");
        this.setTextureName(NewBeta.MODID + ":headphones");
        this.setCreativeTab(CreativeTabs.tabMisc);
        GameRegistry.registerItem(this, "headphones");
    }

    public static void register() {
        if (headphones != null) return;

        // Без захисту й без міцності
        ArmorMaterial material = EnumHelper.addArmorMaterial(
                "HEADPHONES", 0, new int[] { 0, 0, 0, 0 }, 0);
        headphones = new ItemHeadphones(material);

        // Музика працює тільки на клієнті
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            new HeadphonesClient().init();
        }
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return NewBeta.MODID + ":textures/models/armor/headphones_layer_1.png";
    }

    // Тільки голова, як у шолома
    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        if (model == null) model = new ModelBiped(1.0F);

        model.bipedHead.showModel = true;
        model.bipedHeadwear.showModel = true;
        model.bipedBody.showModel = false;
        model.bipedRightArm.showModel = false;
        model.bipedLeftArm.showModel = false;
        model.bipedRightLeg.showModel = false;
        model.bipedLeftLeg.showModel = false;

        model.isSneak = entity.isSneaking();
        model.isRiding = entity.isRiding();
        model.isChild = false;
        model.onGround = entity.swingProgress;

        return model;
    }
}
