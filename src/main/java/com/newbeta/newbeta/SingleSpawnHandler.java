package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingPackSizeEvent;

// Моби з'являються по одному, а не стаями
public class SingleSpawnHandler {

    // Викликати один раз у postInit
    public static void register() {
        // Спавн під час генерації нових чанків
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;

            for (EnumCreatureType type : EnumCreatureType.values()) {
                for (Object o : biome.getSpawnableList(type)) {
                    BiomeGenBase.SpawnListEntry entry = (BiomeGenBase.SpawnListEntry) o;
                    entry.minGroupCount = 1;
                    entry.maxGroupCount = 1;
                }
            }
        }
        // Звичайний спавн під час гри
        MinecraftForge.EVENT_BUS.register(new SingleSpawnHandler());
    }

    @SubscribeEvent
    public void onPackSize(LivingPackSizeEvent event) {
        event.maxPackSize = 1;
        event.setResult(Event.Result.ALLOW);
    }
          }
