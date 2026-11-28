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
        if (r < 35) return 0;  // 35% нічого
        if (r < 65) return 1;  // 30% +1
        if (r < 85) return 3;  // 20% +3
        if (r < 95) return 6;  // 10% +6
        return 12;             // 5%  раптовий злам: +12
    }
}
