package com.newbeta.newbeta;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class FlintStats {

    // Скільки перших використань працює шовковий дотик і "алмазна" швидкість
    public static final int SILK_USES = 15;

    private static final String SILK_TAG = "NewBetaFlintSilk";

    // Швидкість копання залежно від пошкодження предмета
    public static float speed(ItemStack stack) {
        int d = stack.getItemDamage();
        if (d < SILK_USES) return 7.5F;               // майже алмазна
        if (d <= 50) {
            return 6.0F - (d - SILK_USES) * (2.0F / (50 - SILK_USES)); // залізна -> кам'яна
        }
        float s = 4.0F - (d - 50) * (2.0F / 81.0F);    // кам'яна -> дерев'яна
        return Math.max(2.0F, s);
    }

    // Бонус до шкоди меча відносно кам'яного (5): 6.75 -> 5 -> 4
    public static float swordBonus(ItemStack stack) {
        return (speed(stack) - 4.0F) * 0.5F;
    }

    // Додає або забирає шовковий дотик залежно від пошкодження
    public static void updateSilk(ItemStack stack) {
        boolean wanted = stack.getItemDamage() < SILK_USES;
        boolean has = EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, stack) > 0;
        NBTTagCompound tag = stack.getTagCompound();
        boolean ours = tag != null && tag.getBoolean(SILK_TAG);

        if (wanted && !has) {
            stack.addEnchantment(Enchantment.silkTouch, 1);
            stack.getTagCompound().setBoolean(SILK_TAG, true);
        } else if (!wanted && ours) {
            removeSilk(stack);
            stack.getTagCompound().removeTag(SILK_TAG);
        }
    }

    private static void removeSilk(ItemStack stack) {
        NBTTagList old = stack.getEnchantmentTagList();
        if (old == null) return;
        NBTTagList kept = new NBTTagList();
        for (int i = 0; i < old.tagCount(); i++) {
            NBTTagCompound e = old.getCompoundTagAt(i);
            if (e.getShort("id") != Enchantment.silkTouch.effectId) {
                kept.appendTag(e);
            }
        }
        if (kept.tagCount() == 0) {
            stack.getTagCompound().removeTag("ench");
        } else {
            stack.getTagCompound().setTag("ench", kept);
        }
    }
}
