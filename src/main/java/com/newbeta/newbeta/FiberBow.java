package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;

public class FiberBow extends ItemBow {

    private static final float DRAW_TICKS = 14.0F;          // у ванілі 20 (швидший натяг)
    private static final float ARROW_SPEED = 1.0F;          // у ванілі 2.0 (дальність і шкода)
    private static final double WOODEN_ARROW_DAMAGE = 1.0D; // у ванілі 2.0
    private static final float INACCURACY = 5.0F;           // у ванілі 1.0 (розкид)
    private static final int DURABILITY = 60;               // у ванілі 385

    public FiberBow() {
        super();
        this.setMaxDamage(DURABILITY);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        ArrowNockEvent event = new ArrowNockEvent(player, stack);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isCanceled()) return event.result;

        if (player.capabilities.isCreativeMode
                || player.inventory.hasItem(Items.arrow)
                || player.inventory.hasItem(ModItems.woodenArrow)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int useRemaining) {
        int j = getMaxItemUseDuration(stack) - useRemaining;
        ArrowLooseEvent event = new ArrowLooseEvent(player, stack, j);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isCanceled()) return;
        j = event.charge;

        boolean infinite = player.capabilities.isCreativeMode
                || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, stack) > 0;
        boolean hasWooden = player.inventory.hasItem(ModItems.woodenArrow);
        boolean hasNormal = player.inventory.hasItem(Items.arrow);
        if (!infinite && !hasWooden && !hasNormal) return;

        float f = j / DRAW_TICKS;
        f = (f * f + f * 2.0F) / 3.0F;
        if (f < 0.1F) return;
        if (f > 1.0F) f = 1.0F;

        EntityArrow arrow = new EntityArrow(world, player, f * ARROW_SPEED);
        // Додатковий розкид стріли (критичних влучань у цього лука немає)
        arrow.setThrowableHeading(arrow.motionX, arrow.motionY, arrow.motionZ,
                f * ARROW_SPEED * 1.5F, INACCURACY);

        if (hasWooden) arrow.setDamage(WOODEN_ARROW_DAMAGE);

        int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, stack);
        if (power > 0) arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, stack);
        if (punch > 0) arrow.setKnockbackStrength(punch);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, stack) > 0) arrow.setFire(100);

        stack.damageItem(1, player);
        world.playSoundAtEntity(player, "random.bow", 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);

        if (infinite) {
            arrow.canBePickedUp = 2;
        } else if (hasWooden) {
            player.inventory.consumeInventoryItem(ModItems.woodenArrow);
            arrow.canBePickedUp = 0; // дерев'яну стрілу не підняти
        } else {
            player.inventory.consumeInventoryItem(Items.arrow);
        }

        if (!world.isRemote) world.spawnEntityInWorld(arrow);
    }

    // Анімація натягу підлаштована під швидший натяг
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        if (usingItem != null && usingItem.getItem() == this) {
            int j = (int) ((stack.getMaxItemUseDuration() - useRemaining) * 20.0F / DRAW_TICKS);
            if (j >= 18) return getItemIconForUseDuration(2);
            if (j > 13) return getItemIconForUseDuration(1);
            if (j > 0) return getItemIconForUseDuration(0);
        }
        return getIconIndex(stack);
    }
}
