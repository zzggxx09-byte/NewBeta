
package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

public class SwordBlockDefense {

    private static final int BLOCK_STUN_TICKS = 10;
    private static final double BLOCK_KNOCKBACK = 0.9D;
    private static final double BLOCK_UPWARD = 0.25D;

    private static final String[] PARRY_SOUNDS = {
            NewBeta.MODID + ":block_parry1",
            NewBeta.MODID + ":block_parry2",
            NewBeta.MODID + ":block_parry3",
            NewBeta.MODID + ":block_parry4"
    };

    private static final String PARRY_POOL_SOUND =
            NewBeta.MODID + ":block_parry";

    private static boolean isBlockingWithSword(EntityPlayer player) {
        if (!player.isUsingItem()) return false;

        ItemStack held = player.getCurrentEquippedItem();

        return held != null
                && held.getItem() instanceof ItemSword
                && held.getItemUseAction() == EnumAction.block;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingAttack(LivingAttackEvent event) {

        if (!(event.entityLiving instanceof EntityPlayer)) return;

        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (!isBlockingWithSword(player)) return;

        Entity direct = event.source.getSourceOfDamage();
        Entity attacker = event.source.getEntity();

        boolean isArrow = direct instanceof EntityArrow;
        boolean isMeleeMob =
                attacker instanceof EntityLiving && !isArrow;

        if (!isArrow && !isMeleeMob) return;

        event.setCanceled(true);

        if (player.worldObj.isRemote) return;

        playParrySound(player);

        SwordBlock.startBlockCooldown(player);

        player.clearItemInUse();

        if (player instanceof EntityPlayerMP) {
            SwordBlock.CHANNEL.sendTo(
                    new SwordBlock.ResetMessage(),
                    (EntityPlayerMP) player
            );
        }

        if (isMeleeMob) {

            EntityLiving mob = (EntityLiving) attacker;

            double dx = mob.posX - player.posX;
            double dz = mob.posZ - player.posZ;

            double dist = MathHelper.sqrt_double(
                    dx * dx + dz * dz
            );

            if (dist > 0.001D) {

                mob.addVelocity(
                        (dx / dist) * BLOCK_KNOCKBACK,
                        BLOCK_UPWARD,
                        (dz / dist) * BLOCK_KNOCKBACK
                );

                mob.velocityChanged = true;
            }

            // 100% оглушення на 500 мс після успішного блоку
            if (mob.isEntityAlive()) {
                StunHandler.stun(mob, BLOCK_STUN_TICKS);
            }
        }
    }

    private static void playParrySound(EntityPlayer player) {

        float pitch = 0.95F
                + player.worldObj.rand.nextFloat() * 0.10F;

        player.worldObj.playSoundEffect(
                player.posX,
                player.posY,
                player.posZ,
                PARRY_POOL_SOUND,
                1.0F,
                pitch
        );
    }
}
