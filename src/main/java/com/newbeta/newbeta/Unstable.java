package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class Unstable {

    private static final Random RAND = new Random();

    // Додаткова втрата міцності зверху ванільної 1 одиниці
    public static void damage(ItemStack stack, EntityLivingBase user) {
        if (stack == null || stack.stackSize <= 0) return;
        int extra = roll();
        if (extra > 0) stack.damageItem(extra, user);
    }

    private static int roll() {
        int r = RAND.nextInt(100);
        if (r < 50) return 0; // 50% нічого
        if (r < 80) return 1; // 30% +1
        if (r < 95) return 2; // 15% +2
        return 4;             // 5%  різкий злам: +4
    }
}
