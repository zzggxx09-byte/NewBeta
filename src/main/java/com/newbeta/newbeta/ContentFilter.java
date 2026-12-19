package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;

import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class ContentFilter {

    // ==========================================
    // 1. BLOCKS
    // ==========================================

    private static Block[] blocks() {

        return new Block[] {

                // Wooden stairs
                Blocks.spruce_stairs,
                Blocks.birch_stairs,
                Blocks.jungle_stairs,
                Blocks.acacia_stairs,
                Blocks.dark_oak_stairs,

                // Glass and clay
                Blocks.stained_glass,
                Blocks.stained_glass_pane,
                Blocks.glass_pane,
                Blocks.hardened_clay,
                Blocks.stained_hardened_clay,

                // Quartz
                Blocks.quartz_ore,
                Blocks.quartz_block,
                Blocks.quartz_stairs,

                // Flowers
                Blocks.double_plant,

                // Previous blocks
                Blocks.carpet,
                Blocks.beacon,
                Blocks.noteblock,
                Blocks.daylight_detector,
                Blocks.tripwire_hook,
                Blocks.dropper,
                Blocks.light_weighted_pressure_plate,
                Blocks.heavy_weighted_pressure_plate,
                Blocks.redstone_block,
                Blocks.anvil,
                Blocks.ender_chest,
                Blocks.enchanting_table,
                Blocks.emerald_block,
                Blocks.emerald_ore,
                Blocks.packed_ice,
                Blocks.brewing_stand,
                Blocks.coal_block,

                // End
                Blocks.end_stone,
                Blocks.end_portal_frame,
                Blocks.end_portal,

                // Nether Brick
                Blocks.nether_brick,
                Blocks.nether_brick_fence,
                Blocks.nether_brick_stairs,

                // All infested blocks
                Blocks.monster_egg,

                // Mycelium
                Blocks.mycelium,

                // Hay Bale
                Blocks.hay_block,

                // TNT
                Blocks.tnt,

                // Rails
                Blocks.activator_rail,
                Blocks.detector_rail
        };
    }

    // ==========================================
    // 2. ITEMS
    // ==========================================

    private static Item[] items() {

        return new Item[] {

                // Previous items
                Items.iron_door,
                Items.comparator,
                Items.experience_bottle,
                Items.emerald,
                Items.quartz,
                Items.map,
                Items.nether_star,
                Items.fire_charge,
                Items.poisonous_potato,
                Items.golden_carrot,

                Items.iron_horse_armor,
                Items.golden_horse_armor,
                Items.diamond_horse_armor,

                Items.ghast_tear,
                Items.magma_cream,
                Items.speckled_melon,
                Items.brewing_stand,
                Items.fermented_spider_eye,
                Items.rotten_flesh,
                Items.spider_eye,
                Items.firework_charge,
                Items.flower_pot,
                Items.potionitem,
                Items.enchanted_book,

                // Leather armor
                Items.leather_helmet,
                Items.leather_chestplate,
                Items.leather_leggings,
                Items.leather_boots,

                // Chainmail armor
                Items.chainmail_helmet,
                Items.chainmail_chestplate,
                Items.chainmail_leggings,
                Items.chainmail_boots,

                // Iron armor
                Items.iron_helmet,
                Items.iron_chestplate,
                Items.iron_leggings,
                Items.iron_boots,

                // Golden armor
                Items.golden_helmet,
                Items.golden_chestplate,
                Items.golden_leggings,
                Items.golden_boots,

                // Diamond armor
                Items.diamond_helmet,
                Items.diamond_chestplate,
                Items.diamond_leggings,
                Items.diamond_boots,

                // New items

                // Books and paper
                Items.paper,
                Items.sugar,
                Items.book,
                Items.writable_book,

                // Nether
                Items.nether_wart,
                Items.netherbrick,

                // Gold
                Items.gold_nugget,

                // Minecart with chest
                Items.chest_minecart,

                // Hopper
                Item.getItemFromBlock(Blocks.hopper),

                // All skull variants
                Items.skull,

                // Milk Bucket
                Items.milk_bucket
        };
    }

    // ==========================================
    // 3. ITEM VARIANTS
    // ==========================================

    private static void variants() {

        // Wooden planks
        // 0 Oak
        // 1 Spruce
        // 2 Birch
        // 3 Jungle
        // 4 Acacia
        // 5 Dark Oak

        variant(
                Item.getItemFromBlock(Blocks.planks),
                1, 2, 3, 4, 5
        );

        // Wooden slabs
        variant(
                Item.getItemFromBlock(Blocks.wooden_slab),
                1, 2, 3, 4, 5
        );

        // Saplings
        // 3 Jungle
        // 4 Acacia
        // 5 Dark Oak

        variant(
                Item.getItemFromBlock(Blocks.sapling),
                3, 4, 5
        );

        // Leaves
        // Jungle

        variant(
                Item.getItemFromBlock(Blocks.leaves),
                3
        );

        // Leaves2
        // 0 Acacia
        // 1 Dark Oak

        variant(
                Item.getItemFromBlock(Blocks.leaves2),
                0, 1
        );

        // Logs
        // 3 Jungle

        variant(
                Item.getItemFromBlock(Blocks.log),
                3
        );

        // Logs2
        // 0 Acacia
        // 1 Dark Oak

        variant(
                Item.getItemFromBlock(Blocks.log2),
                0, 1
        );

        // Stone slabs
        // 6 Nether Brick
        // 7 Quartz

        variant(
                Item.getItemFromBlock(Blocks.stone_slab),
                6, 7
        );

        // Double stone slabs
        variant(
                Item.getItemFromBlock(Blocks.double_stone_slab),
                6
        );

        // Red flowers
        // Keep only poppy

        variant(
                Item.getItemFromBlock(Blocks.red_flower),
                2, 3, 4, 5, 6, 7, 8
        );

        // Mossy cobblestone wall
        variant(
                Item.getItemFromBlock(Blocks.cobblestone_wall),
                1
        );

        // Fish
        variant(Items.fish, 1, 2, 3);

        // Cooked fish
        variant(Items.cooked_fished, 1);

        // Spawn eggs
        variant(Items.spawn_egg, MOB_EGG_IDS);

        // Red Sand
        // 1 = Red Sand

        variant(
                Item.getItemFromBlock(Blocks.sand),
                1
        );

        // Podzol
        // 2 = Podzol

        variant(
                Item.getItemFromBlock(Blocks.dirt),
                2
        );

        // Stone Brick
        // 0 = Normal
        // 1 = Mossy
        // 2 = Cracked
        // 3 = Chiseled

        variant(
                Item.getItemFromBlock(Blocks.stonebrick),
                1, 2, 3
        );

        // Sandstone
        // 0 = Normal
        // 1 = Chiseled
        // 2 = Smooth

        variant(
                Item.getItemFromBlock(Blocks.sandstone),
                1, 2
        );

        // Cocoa Beans
        // Dye metadata 3

        variant(Items.dye, 3);
    }

    // ==========================================
    // 4. MOBS
    // ==========================================

    private static final String[] MOB_NAMES = {

            "Ozelot",
            "EntityHorse",
            "Witch",
            "MushroomCow",
            "LavaSlime"
    };

    private static final int[] MOB_EGG_IDS = {

            98,
            100,
            66,
            96,
            62
    };

    // ==========================================
    // 5. REMOVE ALL RECIPES FOR ITEMS
    // ==========================================

    private static Item[] allRecipesRemoved() {

        return new Item[] {

                Item.getItemFromBlock(Blocks.planks)
        };
    }

    // ==========================================
    // 6. FOOD FILTER
    // ==========================================

    // ==========================================
// 6. FOOD FILTER
// ==========================================

private static void addFoodItems() {

    Iterator it = Item.itemRegistry.iterator();

    while (it.hasNext()) {

        Object o = it.next();

        if (o instanceof ItemFood) {

            if (o != Items.wheat) {
                wholeItems.add((Item) o);
            }
        }

        if (o instanceof ItemSeeds) {

            if (o != Items.wheat_seeds) {
                wholeItems.add((Item) o);
            }
        }
    }

    wholeItems.add(Items.cake);
}

    // ==========================================
    // 7. HOE FILTER
    // ==========================================

    private static void addHoeItems() {

        Iterator it = Item.itemRegistry.iterator();

        while (it.hasNext()) {

            Object o = it.next();

            if (o instanceof ItemHoe) {

                wholeItems.add((Item) o);
            }
        }
    }

    // ==========================================
    // MAIN LOGIC
    // ==========================================

    private static boolean built = false;

    private static final Set<Item> wholeItems =
            new HashSet<Item>();

    private static final Map<Item, Set<Integer>> variantMap =
            new HashMap<Item, Set<Integer>>();

    // ==========================================
    // ADD VARIANTS
    // ==========================================

    private static void variant(Item item, int... metas) {

        if (item == null) {
            return;
        }

        Set<Integer> set = variantMap.get(item);

        if (set == null) {

            set = new HashSet<Integer>();

            variantMap.put(item, set);
        }

        for (int m : metas) {

            set.add(m);
        }
    }

    // ==========================================
    // BUILD FILTER
    // ==========================================

    private static void build() {

        if (built) {
            return;
        }

        built = true;

        for (Block b : blocks()) {

            Item i = Item.getItemFromBlock(b);

            if (i != null) {
                wholeItems.add(i);
            }
        }

        for (Item i : items()) {

            if (i != null) {
                wholeItems.add(i);
            }
        }

        variants();

        addHoeItems();

        if (!ModConfig.foodEnabled) {

            addFoodItems();
        }
    }

    // ==========================================
    // CHECK HIDDEN ITEM
    // ==========================================

    public static boolean isHiddenInCreative(ItemStack stack) {

        if (stack == null) {
            return false;
        }

        Item item = stack.getItem();

        if (item == null) {
            return false;
        }

        build();

        if (wholeItems.contains(item)) {
            return true;
        }

        Set<Integer> metas = variantMap.get(item);

        return metas != null &&
                metas.contains(stack.getItemDamage());
    }

    // ==========================================
    // REMOVE CRAFTING RECIPES
    // ==========================================

    @SuppressWarnings("unchecked")
    public static void removeRecipes() {

        build();

        Set<Item> all = new HashSet<Item>();

        for (Item i : allRecipesRemoved()) {

            if (i != null) {
                all.add(i);
            }
        }

        List<IRecipe> list =
                (List<IRecipe>) CraftingManager.getInstance().getRecipeList();

        Iterator<IRecipe> it = list.iterator();

        while (it.hasNext()) {

            ItemStack out = it.next().getRecipeOutput();

            if (out == null) {
                continue;
            }

            if (isHiddenInCreative(out) ||
                    all.contains(out.getItem())) {

                it.remove();
            }
        }

        removeSmelting();
    }

    // ==========================================
    // REMOVE SMELTING RECIPES
    // ==========================================

    private static void removeSmelting() {

        try {

            FurnaceRecipes furnace = FurnaceRecipes.smelting();

            for (Field f : FurnaceRecipes.class.getDeclaredFields()) {

                if (!Map.class.isAssignableFrom(f.getType())) {
                    continue;
                }

                f.setAccessible(true);

                Map map = (Map) f.get(furnace);

                if (map == null) {
                    continue;
                }

                Iterator it = map.entrySet().iterator();

                while (it.hasNext()) {

                    Map.Entry e = (Map.Entry) it.next();

                    Object v = e.getValue();

                    if (v instanceof ItemStack &&
                            isHiddenInCreative((ItemStack) v)) {

                        it.remove();
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // ==========================================
    // HIDE FROM CREATIVE TABS
    // ==========================================

    public static void hideFromCreative() {

        build();

        for (Block b : blocks()) {

            b.setCreativeTab(null);

            Item item = Item.getItemFromBlock(b);

            if (item != null) {
                item.setCreativeTab(null);
            }
        }

        for (Item i : items()) {

            if (i != null) {
                i.setCreativeTab(null);
            }
        }

        for (Item i : wholeItems) {

            i.setCreativeTab(null);
        }
    }

    // ==========================================
    // ENTITY FILTER
    // ==========================================

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {

        // Remove XP orbs

        if (event.entity instanceof EntityXPOrb) {

            event.setCanceled(true);

            return;
        }

        // Disable fishing when food is disabled

        if (!ModConfig.foodEnabled &&
                event.entity instanceof EntityFishHook) {

            event.setCanceled(true);

            return;
        }

        // Remove hidden item drops

        if (event.entity instanceof EntityItem) {

            ItemStack stack =
                    ((EntityItem) event.entity).getEntityItem();

            if (isHiddenInCreative(stack)) {

                event.setCanceled(true);
            }

            return;
        }

        // Remove selected mobs

        String name =
                EntityList.getEntityString(event.entity);

        if (name == null) {
            return;
        }

        for (String mob : MOB_NAMES) {

            if (mob.equals(name)) {

                event.setCanceled(true);

                return;
            }
        }
    }
}
