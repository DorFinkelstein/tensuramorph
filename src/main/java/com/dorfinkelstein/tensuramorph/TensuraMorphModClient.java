package com.dorfinkelstein.tensuramorph;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import tocraft.craftedcore.network.ModernNetworking;
import tocraft.craftedcore.network.ModernNetworking.Side;
import tocraft.remorphed.RemorphedClient;
import tocraft.remorphed.screen.RemorphedScreen;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = TensuraMorphMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = TensuraMorphMod.MODID, value = Dist.CLIENT)
public class TensuraMorphModClient {
    public TensuraMorphModClient(ModContainer container) {
        ModernNetworking.registerReceiver(Side.S2C, MimicryNetworking.OPEN_MENU, (context, tag) -> Minecraft.getInstance().setScreen(new RemorphedScreen()));
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Mod construction runs before Minecraft's Options are loaded from options.txt, so
        // unbinding here would just get overwritten by whatever key was previously saved to
        // disk. FMLClientSetupEvent fires after Options are loaded, so this sticks: only
        // Predator/Gluttony's Mimicry ability (see MimicryMenuHandler) can open the morph menu.
        RemorphedClient.MENU_KEY.setKey(InputConstants.UNKNOWN);
        // Persist immediately so a previously-saved binding in options.txt (e.g. from before
        // this mod was installed) doesn't get re-read as bound again on the next launch.
        Minecraft.getInstance().options.save();
    }
}
