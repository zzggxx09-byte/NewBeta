package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class ToolBoostHandler {

    // Дерев'яний 2.0 -> 3.5, кам'яний 4.0. Змінюйте тут.
    private static final float BOOST = 1.75F;

    private static final Set<Block> AXE_BLOCKS = new HashSet<Block>();

    static {
        AXE_BLOCKS.add(Blocks.planks);
        AXE_BLOCKS.add(Blocks.fence);
        AXE_BLOCKS.add(Blocks.fence_gate);
        AXE_BLOCKS.add(Blocks.oak_stairs);
        AXE_BLOCKS.add(Blocks.spruce_stairs);
        AXE_BLOCKS.add(Blocks.birch_stairs);
        AXE_BLOCKS.add(Blocks.jungle_stairs);
        AXE_BLOCKS.add(Blocks.acacia_stairs);
        AXE_BLOCKS.add(Blocks.dark_oak_stairs);
        AXE_BLOCKS.add(Blocks.crafting_table);
        AXE_BLOCKS.add(Blocks.chest);
        AXE_BLOCKS.add(Blocks.trapped_chest);
        AXE_BLOCKS.add(Blocks.wooden_slab);
        AXE_BLOCKS.add(Blocks.double_wooden_slab);
    }

    private static boolean isPickaxeBlock(Block block, int meta) {
        if (block == Blocks.cobblestone) return true;
        if (block == Blocks.stone_stairs) return true;       // сходи з булижника
        if (block == Blocks.cobblestone_wall) return true;
        // кам'яні плити: тільки булижникова (meta 3), біт 8 це верхня половина
        if (block == Blocks.stone_slab || block == Blocks.double_stone_slab) {
            return (meta & 7) == 3;
        }
        return false;
    }

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null) return;
        Item item = held.getItem();

        if (item == Items.wooden_axe && AXE_BLOCKS.contains(event.block)) {
            event.newSpeed *= BOOST;
        } else if (item == Items.wooden_pickaxe && isPickaxeBlock(event.block, event.metadata)) {
            event.newSpeed *= BOOST;
        }
    }
}
