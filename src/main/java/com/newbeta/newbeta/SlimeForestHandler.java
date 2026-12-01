package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

public class SlimeForestHandler {

    @SubscribeEvent
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (!(event.entityLiving instanceof EntitySlime)) return;

        BiomeGenBase biome = event.world.getBiomeGenForCoords((int) event.x, (int) event.z);
        if (biome == ModBiomes.slimeForest) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
