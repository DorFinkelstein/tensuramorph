package com.dorfinkelstein.tensuramorph;

import io.github.manasmods.tensura.damage.TensuraDamageTypes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import tocraft.remorphed.Remorphed;
import tocraft.remorphed.impl.PlayerMorph;
import tocraft.walkers.api.variant.ShapeType;

/**
 * Bridges Tensura's Predator/Gluttony unique skills to ReMorphed: whenever the predation
 * attack (Predator's or Gluttony's "predation" mode, fired via their shared
 * PredatorMistProjectile) kills a mob, the victim's form is permanently unlocked in the
 * player's ReMorphed collection (mimicking Tensura's "Mimicry" concept). The player still
 * switches shape through ReMorphed's own menu/key.
 *
 * Tensura tags that specific attack with its own damage type, {@code tensura:devoured}
 * (see PredatorMistProjectile.getDamageType()) - both Predator's own predation and
 * Gluttony's predation mode share this same projectile/damage type, while Gluttony's
 * separate "corrosion" ability uses a different damage type and is correctly excluded.
 * Checking the damage type (rather than merely "did a player with the skill toggled on
 * land the kill") is what actually restricts unlocking to real predation - a normal sword
 * kill never carries this damage type, even while Predator/Gluttony happens to be active.
 *
 * ReMorphed itself unlocks a form for ANY player killing ANY mob once their personal kill
 * count for that mob reaches {@code killToUnlock} (default 1 - see ReMorphed's own
 * LivingDeathHandler and Remorphed.canUseShape), completely independent of Tensura. See
 * {@link #applyRemorphedConfigOverrides()} for how we make Predator/Gluttony predation the
 * actual gate instead.
 */
public class MimicryHandler {
    // Key into the player's own persistent data (NeoForge copies this across death/respawn),
    // used purely to decide whether to show the "mimicked" message - completely separate from
    // ReMorphed's own unlockedShapes map, which is keyed by (EntityType, variant) rather than
    // just EntityType and so isn't a reliable "have we told the player about this species yet" check.
    private static final String NOTIFIED_SPECIES_TAG = "tensuramorph_notified_species";

    /**
     * Raises ReMorphed's own config so ordinary kills can't unlock a form on their own,
     * per {@link TensuraMorphConfig}. Must run after configs are loaded (FMLCommonSetupEvent),
     * not at class-load time, since it reads our own mod's config values.
     */
    public static void applyRemorphedConfigOverrides() {
        int threshold = TensuraMorphConfig.UNLOCK_THRESHOLD.get();
        // 0 is an explicit opt-out (see config comment); killToUnlock <= 0 already means
        // "always unlocked" in ReMorphed's own logic (an explicit choice on their end too),
        // so only raise it if it's currently a positive-but-low value.
        if (threshold > 0 && Remorphed.CONFIG.killToUnlock > 0 && Remorphed.CONFIG.killToUnlock < threshold) {
            Remorphed.CONFIG.killToUnlock = threshold;
        }
        if (TensuraMorphConfig.DISABLE_CREATIVE_UNLOCK_ALL.get()) {
            Remorphed.CONFIG.creativeUnlockAll = false;
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!event.getSource().is(TensuraDamageTypes.DEVOURED)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim instanceof Player) {
            // ReMorphed tracks player kills through a separate skin-unlock mechanism
            // (PlayerMorph.addPlayerKill), not the shape system - see its own
            // LivingDeathHandler, which excludes players from shape-kill tracking too.
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }

        ShapeType<? extends LivingEntity> shape = ShapeType.from(victim);
        if (shape == null) {
            // Not every entity type is a valid ReMorphed shape (e.g. blacklisted/unsupported
            // types) - ReMorphed's own kill handler null-checks this too. Skipping avoids
            // storing a null-keyed map entry that could break the morph menu UI later.
            return;
        }

        int target = Math.max(1, Remorphed.getKillToUnlock(victim.getType()));
        // PlayerMorph.getUnlockedShapes() returns ReMorphed's own live, mutable per-player map,
        // so writing the count directly is a single O(1) operation - avoids looping
        // PlayerMorph.addKill() (which only increments by 1 per call) up to `target` times on
        // the main thread for every predation kill, which could stall the server if `target`
        // ever ends up large (e.g. a modpack-configured per-entity override).
        PlayerMorph.getUnlockedShapes(player).put(shape, target);

        String typeId = EntityType.getKey(victim.getType()).toString();
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag notifiedSpecies = persistentData.getCompound(NOTIFIED_SPECIES_TAG);
        if (!notifiedSpecies.contains(typeId)) {
            notifiedSpecies.putBoolean(typeId, true);
            persistentData.put(NOTIFIED_SPECIES_TAG, notifiedSpecies);
            player.displayClientMessage(Component.translatable("message.tensuramorph.mimicked", victim.getName()), true);
        }
    }
}
