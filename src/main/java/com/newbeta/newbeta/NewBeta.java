package com.newbeta.newbeta;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.LanguageRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = NewBeta.MODID, name = NewBeta.NAME, version = NewBeta.VERSION)
public class NewBeta {

    public static final String MODID = "newbeta";
    public static final String NAME = "NewBeta";
    public static final String VERSION = "1.0";

    public static final Logger LOGGER = LogManager.getLogger(NAME);

    @Mod.Instance(MODID)
    public static NewBeta instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.init(event.getSuggestedConfigurationFile());
        ModBlocks.init();
        ModItems.init();
        ModBiomes.init();

        WorldGenHandler worldGenHandler = new WorldGenHandler();
        MinecraftForge.TERRAIN_GEN_BUS.register(worldGenHandler);
        MinecraftForge.EVENT_BUS.register(worldGenHandler);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new DropHandler());
        MinecraftForge.EVENT_BUS.register(new ToolBoostHandler());

        FlintHandler flint = new FlintHandler();
        MinecraftForge.EVENT_BUS.register(flint);
        FMLCommonHandler.instance().bus().register(flint);

        // Бомба: сутність
        EntityRegistry.registerModEntity(EntityBomb.class, "Bomb", 0, this, 64, 10, true);

        // Усе клієнтське реєструється тільки ОДИН раз
        if (event.getSide() == Side.CLIENT) {
            ClientProxy.init();
            MinecraftForge.EVENT_BUS.register(new VanillaTextureOverride());
            CreativeTabCustomizer.applyIconChanges();
            MinecraftForge.EVENT_BUS.register(new CreativeTabCustomizer());
            MinecraftForge.EVENT_BUS.register(new BackpackBackRenderHandler());
            PeacefulTransitionHandler peacefulHandler = new PeacefulTransitionHandler();
            MinecraftForge.EVENT_BUS.register(peacefulHandler);
            FMLCommonHandler.instance().bus().register(peacefulHandler);

            PanoramaCaptureTool panoramaTool = new PanoramaCaptureTool();
            FMLCommonHandler.instance().bus().register(panoramaTool);

            // Глибокий / об'ємний туман
            MinecraftForge.EVENT_BUS.register(new FogHandler());

            MinecraftForge.EVENT_BUS.register(new MenuCleaner());
        }

        ItemLifeVest.register();
        ItemBackpack.register();
        ItemHeadphones.register();
        BackpackNetwork.init();

        ModRecipes.init();

        MinecraftForge.EVENT_BUS.register(new ContentFilter());

        // Мак -> Rose
        LanguageRegistry.instance().addStringLocalization("tile.flower2.poppy.name", "en_US", "Rose");
        LOGGER.info("NewBeta: init завершено (версія з FlowerCleaner)");
        // Лазурит -> Blue Dye
LanguageRegistry.instance().addStringLocalization("item.dyePowder.blue.name", "en_US", "Blue Dye");
        

        BetaHealth health = new BetaHealth();
        MinecraftForge.EVENT_BUS.register(health);
        FMLCommonHandler.instance().bus().register(health);

        BetaTerrain terrain = new BetaTerrain();
        MinecraftForge.EVENT_BUS.register(terrain);
        MinecraftForge.TERRAIN_GEN_BUS.register(terrain);

        NetherTerrainChaos nether = new NetherTerrainChaos();
        MinecraftForge.EVENT_BUS.register(nether);
        MinecraftForge.TERRAIN_GEN_BUS.register(nether);

        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());

        MinecraftForge.EVENT_BUS.register(new ZombieHandler());
        MinecraftForge.EVENT_BUS.register(new StunHandler());
        MinecraftForge.EVENT_BUS.register(new SkeletonHandler());
        MinecraftForge.EVENT_BUS.register(new SwordCooldown());
        MinecraftForge.EVENT_BUS.register(new HeartLootHandler());
        MinecraftForge.EVENT_BUS.register(new ToolDamageNerfHandler());
        MinecraftForge.EVENT_BUS.register(new DifficultyHandler());
        MinecraftForge.EVENT_BUS.register(new MobStats());
        MinecraftForge.EVENT_BUS.register(new InventoryHandler());
        MinecraftForge.EVENT_BUS.register(new RegenHandler());
        FMLCommonHandler.instance().bus().register(new FireHandler());
        MinecraftForge.EVENT_BUS.register(new AnimalFeedHandler());
        MobInvulnHandler.register();
        MinecraftForge.EVENT_BUS.register(new SwordBlockDefense());
        MinecraftForge.ORE_GEN_BUS.register(new LapisOreGenBlock());
        

        // Блок мечем після утримання ПКМ
        SwordBlock.register();

        BackpackHandler backpackHandler = new BackpackHandler();
        MinecraftForge.EVENT_BUS.register(backpackHandler);
        FMLCommonHandler.instance().bus().register(backpackHandler);

        LifeVestHandler lifeVestHandler = new LifeVestHandler();
        MinecraftForge.EVENT_BUS.register(lifeVestHandler);

        // Родюча земля: грядки не витоптуються
        MinecraftForge.EVENT_BUS.register(new FertileHandler());

        DarkWorldProvider.register();

        // Normal називається Standard
        LanguageRegistry.instance().addStringLocalization("options.difficulty.normal", "en_US", "Standard");
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Моби з'являються по одному
        SingleSpawnHandler.register();

        // Колоди не згоряють, а обвуглюються
        FireHandler.setup();
    }
}
