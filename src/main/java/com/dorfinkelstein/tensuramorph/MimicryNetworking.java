package com.dorfinkelstein.tensuramorph;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import tocraft.craftedcore.network.ModernNetworking;

/**
 * Tells a player's client to open ReMorphed's morph menu. Reuses CraftedCore's
 * ModernNetworking helper (the same one ReMorphed/Tensura themselves use) instead of
 * wiring up raw NeoForge payload registration.
 */
public class MimicryNetworking {
    public static final ResourceLocation OPEN_MENU = ResourceLocation.fromNamespaceAndPath(TensuraMorphMod.MODID, "open_morph_menu");

    public static void registerCommon() {
        ModernNetworking.registerType(OPEN_MENU);
    }

    public static void sendOpenMenu(ServerPlayer player) {
        ModernNetworking.sendToPlayer(player, OPEN_MENU, new CompoundTag());
    }
}
