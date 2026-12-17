package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

// Рюкзак: одягається в слот броні, захисту не дає
public class ItemBackpack extends ItemArmor {

    public static Item backpack;

    @SideOnly(Side.CLIENT)
    private ModelBiped model;

    private ItemBackpack(ArmorMaterial material) {
        super(material, 0, 1);
        this.setMaxStackSize(1);
        this.setUnlocalizedName("backpack");
        this.setTextureName(NewBeta.MODID + ":backpack");
        this.setCreativeTab(CreativeTabs.tabMisc);
        GameRegistry.registerItem(this, "backpack");
    }

    public static void register() {
        // Без захисту й без міцності
        ArmorMaterial material = EnumHelper.addArmorMaterial(
                "BACKPACK", 0, new int[] { 0, 0, 0, 0 }, 0);
        backpack = new ItemBackpack(material);
    }

    // ПКМ з рюкзаком у руці відкриває його (замість одягання)
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            InventoryBackpack.open((EntityPlayerMP) player, stack);
        }
        return stack;
    }

    // ----- Вигляд: нагрудник із власною текстурою -----

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return NewBeta.MODID + ":textures/models/armor/backpack_layer_1.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        if (model == null) model = new ModelBiped(1.0F);

        // Як ванільний нагрудник: тулуб і руки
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
