package com.newbeta.newbeta;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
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
        LOGGER.info("NewBeta: preInit");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LOGGER.info("NewBeta: init");
    }
}
