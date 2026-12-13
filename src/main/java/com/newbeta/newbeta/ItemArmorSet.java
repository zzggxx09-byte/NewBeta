package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.ISpecialArmor;

// Один предмет = цілий сет (кладеться у слот нагрудника)
public class ItemArmorSet extends ItemArmor implements ISpecialArmor {

    public static Item leather;
    public static Item chain;
    public static Item golden;
    public static Item iron;
    public static Item diamond;

    private final String texture; // назва ванільної текстури броні
    private final int defense;    // захист (2 = одна іконка броні)

    @SideOnly(Side.CLIENT)
    private ModelBiped model;

    private ItemArmorSet(ArmorMaterial material, String texture, int defense,
                         String name) {
        super(material, 0, 1);
        this.texture = texture;
        this.defense = defense;
        this.setUnlocalizedName(name);
        this.setTextureName(NewBeta.MODID + ":" + name);
        this.setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(this, name);
    }

    public static void register() {
        leather = new ItemArmorSet(ArmorMaterial.CLOTH, "leather", 7,
                "leather_armor");
        chain = new ItemArmorSet(ArmorMaterial.CHAIN, "chainmail", 12,
                "chain_armor");
        golden = new ItemArmorSet(ArmorMaterial.GOLD, "gold", 11,
                "golden_armor");
        iron = new ItemArmorSet(ArmorMaterial.IRON, "iron", 15,
                "iron_armor");
        diamond = new ItemArmorSet(ArmorMaterial.DIAMOND, "diamond", 20,
                "diamond_armor");
    }

    // ----- Власна іконка предмета -----

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon(this.getIconString());
    }

    // Без ванільного фарбування шкіряної іконки
    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return 0xFFFFFF;
    }

    // ----- Захист і міцність -----

    @Override
    public ArmorProperties getProperties(EntityLivingBase player, ItemStack armor,
                                         DamageSource source, double damage, int slot) {
        // Падіння, утоплення тощо броня не блокує
        double ratio = source.isUnblockable() ? 0.0D : defense / 25.0D;
        return new ArmorProperties(0, ratio, Integer.MAX_VALUE);
    }

    @Override
    public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) {
        return defense;
    }

    @Override
    public void damageArmor(EntityLivingBase entity, ItemStack stack,
                            DamageSource source, int damage, int slot) {
        stack.damageItem(damage, entity);
    }

    // ----- Вигляд: шолом і нагрудник -----

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        String suffix = type == null ? "" : "_" + type;
        return "minecraft:textures/models/armor/" + texture + "_layer_1" + suffix + ".png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        if (model == null) model = new ModelBiped(1.0F);

        model.bipedHead.showModel = true;
        model.bipedHeadwear.showModel = true;
        model.bipedBody.showModel = true;
        model.bipedRightArm.showModel = true;
        model.bipedLeftArm.showModel = true;
        model.bipedRightLeg.showModel = false;
        model.bipedLeftLeg.showModel = false;

        // Щоб броня рухалась разом із гравцем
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
