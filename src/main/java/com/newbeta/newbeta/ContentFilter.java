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
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class ContentFilter {

    // ===================== СПИСКИ =====================

    // 1. Блоки, які прибираємо повністю (всі варіанти)
    private static Block[] blocks() {
        return new Block[] {
                // дошки: сходи інших порід (дубові лишаються)
                Blocks.spruce_stairs, Blocks.birch_stairs, Blocks.jungle_stairs,
                Blocks.acacia_stairs, Blocks.dark_oak_stairs,
                // скло, теракота, кварц
                Blocks.stained_glass, Blocks.stained_glass_pane, Blocks.glass_pane,
                Blocks.hardened_clay, Blocks.stained_hardened_clay,
                Blocks.quartz_ore, Blocks.quartz_block, Blocks.quartz_stairs,
                // квіти: великі рослини (всі 6)
                Blocks.double_plant,
                // інше
                Blocks.carpet, Blocks.beacon, Blocks.noteblock, Blocks.daylight_detector,
                Blocks.tripwire_hook, Blocks.dropper,
                Blocks.light_weighted_pressure_plate, Blocks.heavy_weighted_pressure_plate,
                Blocks.redstone_block, Blocks.anvil, Blocks.ender_chest, Blocks.enchanting_table,
                Blocks.emerald_block, Blocks.emerald_ore, Blocks.packed_ice,
                Blocks.brewing_stand, Blocks.coal_block
        };
    }

    // 2. Предмети (не блоки), які прибираємо повністю
    private static Item[] items() {
        return new Item[] {
                Items.iron_door, Items.comparator, Items.experience_bottle,
                Items.emerald, Items.quartz, Items.map, Items.nether_star, Items.fire_charge,
                Items.poisonous_potato, Items.golden_carrot,
                Items.iron_horse_armor, Items.golden_horse_armor, Items.diamond_horse_armor,
                Items.ghast_tear, Items.magma_cream, Items.speckled_melon,
                Items.brewing_stand, Items.fermented_spider_eye, Items.rotten_flesh,
                Items.spider_eye, Items.firework_charge, Items.flower_pot,
                Items.potionitem,      // усі зілля
                Items.enchanted_book   // усі зачаровані книжки
        };
    }

    // 3. Окремі варіанти (предмет, потім номери варіантів)
    private static void variants() {
        variant(Item.getItemFromBlock(Blocks.planks), 1, 2, 3, 4, 5);       // дошки крім дубових
        variant(Item.getItemFromBlock(Blocks.wooden_slab), 1, 2, 3, 4, 5);  // плити крім дубової
        variant(Item.getItemFromBlock(Blocks.stone_slab), 7);               // кварцова плита
        variant(Item.getItemFromBlock(Blocks.red_flower), 1, 2, 3, 4, 5, 6, 7, 8); // лишаємо тільки мак (0)
        variant(Item.getItemFromBlock(Blocks.cobblestone_wall), 1);         // мохова стіна
        variant(Items.fish, 1, 2, 3);                                       // лосось, клоун, іглобрюх
        variant(Items.cooked_fished, 1);                                    // смажений лосось
        variant(Items.spawn_egg, MOB_EGG_IDS);                              // яйця прибраних мобів
    }

    // 4. Моби (імена з EntityList і номери їхніх яєць, тримайте в однаковому порядку)
    private static final String[] MOB_NAMES = {
            "Ozelot", "EntityHorse", "Witch", "MushroomCow", "LavaSlime"
    };
    private static final int[] MOB_EGG_IDS = {
            98, 100, 66, 96, 62
    };

    // 5. Предмети, у яких видаляємо ВСІ рецепти (навіть якщо варіант лишається)
    private static Item[] allRecipesRemoved() {
        return new Item[] { Item.getItemFromBlock(Blocks.planks) }; // потім додамо власний крафт
    }

    // 6. Їжа: діє, тільки якщо в конфігу food=0
    private static void addFoodItems() {
        Iterator it = Item.itemRegistry.iterator();
        while (it.hasNext()) {
            Object o = it.next();
            if (o instanceof ItemFood || (o instanceof ItemSeeds && o != Items.nether_wart)) {
                wholeItems.add((Item) o);
            }
        }
        wholeItems.add(Items.cake);
        wholeItems.add(Items.fishing_rod);
        wholeItems.add(Items.carrot_on_a_stick);
        if (ModItems.diggingStick != null) {
            wholeItems.add(ModItems.diggingStick);
        }
    }

    // ===================== ЛОГІКА =====================

    private static boolean built = false;
    private static final Set<Item> wholeItems = new HashSet<Item>();
    private static final Map<Item, Set<Integer>> variantMap = new HashMap<Item, Set<Integer>>();

    private static void variant(Item item, int... metas) {
        if (item == null) return;
        Set<Integer> set = variantMap.get(item);
        if (set == null) {
            set = new HashSet<Integer>();
            variantMap.put(item, set);
        }
        for (int m : metas) set.add(m);
    }

    private static void build() {
        if (built) return;
        built = true;
        for (Block b : blocks()) {
            Item i = Item.getItemFromBlock(b);
            if (i != null) wholeItems.add(i);
        }
        for (Item i : items()) {
            if (i != null) wholeItems.add(i);
        }
        variants();
        if (!ModConfig.foodEnabled) {
            addFoodItems();
        }
    }

    // Чи треба цей предмет прибрати (креатив, крафт, випалювання, дропи)
    public static boolean isHiddenInCreative(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        if (item == null) return false;
        build();
        if (wholeItems.contains(item)) return true;
        Set<Integer> metas = variantMap.get(item);
        return metas != null && metas.contains(stack.getItemDamage());
    }

    // Видалення крафту і випалювання
    @SuppressWarnings("unchecked")
    public static void removeRecipes() {
        build();
        Set<Item> all = new HashSet<Item>();
        for (Item i : allRecipesRemoved()) if (i != null) all.add(i);

        List<IRecipe> list = (List<IRecipe>) CraftingManager.getInstance().getRecipeList();
        Iterator<IRecipe> it = list.iterator();
        while (it.hasNext()) {
            ItemStack out = it.next().getRecipeOutput();
            if (out == null) continue;
            if (isHiddenInCreative(out) || all.contains(out.getItem())) {
                it.remove();
            }
        }

        removeSmelting();
    }

    // Випалювання (за типом полів, щоб не залежати від імен)
    private static void removeSmelting() {
        try {
            FurnaceRecipes furnace = FurnaceRecipes.smelting();
            for (Field f : FurnaceRecipes.class.getDeclaredFields()) {
                if (!Map.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Map map = (Map) f.get(furnace);
                if (map == null) continue;
                Iterator it = map.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry e = (Map.Entry) it.next();
                    Object v = e.getValue();
                    if (v instanceof ItemStack && isHiddenInCreative((ItemStack) v)) {
                        it.remove();
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    // Приховати блоки й предмети з креативу (варіанти ховає CreativeFilter)
    public static void hideFromCreative() {
        build();
        for (Block b : blocks()) {
            b.setCreativeTab(null);
            Item item = Item.getItemFromBlock(b);
            if (item != null) item.setCreativeTab(null);
        }
        for (Item i : items()) {
            if (i != null) i.setCreativeTab(null);
        }
        // Усе, що в списку (зокрема їжа, коли food=0)
        for (Item i : wholeItems) {
            i.setCreativeTab(null);
        }
    }

    // Моби, дропи, кулі досвіду і гачки: не дають їм з'явитися
    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        // Кулі досвіду: прибрані повністю (разом зі звуком підбору)
        if (event.entity instanceof EntityXPOrb) {
            event.setCanceled(true);
            return;
        }

        // Риболовля вимкнена разом з їжею
        if (!ModConfig.foodEnabled && event.entity instanceof EntityFishHook) {
            event.setCanceled(true);
            return;
        }

        // Дропи: предмети зі списку не з'являються на землі
        if (event.entity instanceof EntityItem) {
            ItemStack stack = ((EntityItem) event.entity).getEntityItem();
            if (isHiddenInCreative(stack)) {
                event.setCanceled(true);
            }
            return;
        }

        // Моби
        String name = EntityList.getEntityString(event.entity);
        if (name == null) return;
        for (String mob : MOB_NAMES) {
            if (mob.equals(name)) {
                event.setCanceled(true);
                return;
            }
        }
    }
                 }
