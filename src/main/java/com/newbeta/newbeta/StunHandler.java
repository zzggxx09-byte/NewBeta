package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class StunHandler {

    public static final int STUN_WATCHER = 27;

    private static final int STUN_TICKS = 60;   // 3 с
    private static final int COMBO_TICKS = 60;  // скидання лічильника
    private static final float[] CHANCE = {0.0F, 0.10F, 0.25F, 0.50F, 0.80F, 1.0F};

    private static final String END = "NewBetaStunEnd";
    private static final String HITS = "NewBetaFistHits";
    private static final String LAST = "NewBetaFistLast";

    @SubscribeEvent
    public void onConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityLiving) {
            event.entity.getDataWatcher().addObject(STUN_WATCHER, Byte.valueOf((byte) 0));
        }
    }

    private static boolean isStunned(Entity e) {
        return e instanceof EntityLiving
                && e.getDataWatcher().getWatchableObjectByte(STUN_WATCHER) == 1;
    }

    // Оглушити моба (боси мають імунітет)
    public static void stun(EntityLiving mob) {
        if (mob instanceof IBossDisplayData || isStunned(mob)) return;

        mob.getEntityData().setInteger(HITS, 0);
        mob.getEntityData().setLong(END, mob.worldObj.getTotalWorldTime() + STUN_TICKS);
        mob.getDataWatcher().updateObject(STUN_WATCHER, Byte.valueOf((byte) 1));
        mob.getNavigator().clearPathEntity();
        if (mob instanceof EntityCreeper) ((EntityCreeper) mob).setCreeperState(-1);
    }

    private static boolean isWeapon(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item instanceof ItemSword || item instanceof ItemTool
                || item instanceof ItemHoe;
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!"player".equals(event.source.getDamageType())) return;
        if (!(event.source.getEntity() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.source.getEntity();
        if (isWeapon(player.getCurrentEquippedItem())) return;

        event.ammount = 0.0F;

        if (!(event.entityLiving instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.entityLiving;
        if (isStunned(mob)) return;

        NBTTagCompound data = mob.getEntityData();
        long now = mob.worldObj.getTotalWorldTime();
        int hits = now - data.getLong(LAST) > COMBO_TICKS ? 0 : data.getInteger(HITS);
        hits++;
        data.setLong(LAST, now);
        data.setInteger(HITS, hits);

        float chance = CHANCE[Math.min(hits, CHANCE.length) - 1];
        if (mob.getRNG().nextFloat() < chance) {
            stun(mob);
        }
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.entityLiving.worldObj.isRemote || !isStunned(event.entityLiving)) return;
        EntityLiving mob = (EntityLiving) event.entityLiving;

        long left = mob.getEntityData().getLong(END) - mob.worldObj.getTotalWorldTime();
        if (left <= 0 || mob.getHealth() <= 0.0F) {
            mob.getDataWatcher().updateObject(STUN_WATCHER, Byte.valueOf((byte) 0));
            return;
        }

        // Даємо відлетіти й впасти на землю
        if (!mob.onGround && left > STUN_TICKS - 10) return;

        event.setCanceled(true);
        mob.motionX = mob.motionY = mob.motionZ = 0.0D;
        if (mob.hurtResistantTime > 0) mob.hurtResistantTime--;
        if (mob.hurtTime > 0) mob.hurtTime--;
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        if (isStunned(event.source.getSourceOfDamage())) event.setCanceled(true);
    }
}
