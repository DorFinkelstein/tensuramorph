package com.dorfinkelstein.tensuramorph;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(TensuraMorphMod.MODID)
public class TensuraMorphMod {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tensuramorph";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public TensuraMorphMod(IEventBus modEventBus, ModContainer modContainer) {
        // The mimicry bridge is pure event-listening glue between Tensura and ReMorphed,
        // so it only needs to hook the game (NeoForge) event bus, not the mod event bus.
        NeoForge.EVENT_BUS.register(new MimicryHandler());
        MimicryMenuHandler.register();
        MimicryNetworking.registerCommon();

        modContainer.registerConfig(ModConfig.Type.COMMON, TensuraMorphConfig.SPEC);
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Reads our own config, so this must run after configs are loaded rather than at
        // class-load time.
        MimicryHandler.applyRemorphedConfigOverrides();
    }
}
