package com.dorfinkelstein.tensuramorph;

import dev.architectury.event.EventResult;

import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.api.SkillEvents.SkillActivationEvent;

import io.github.manasmods.tensura.registry.skill.UniqueSkills;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Predator's mode 3 ("predator.mimicry") and Gluttony's mode 2 ("predator.mimicry") are
 * reserved by Tensura for a "Mimicry" ability that isn't actually implemented yet - pressing
 * it just shows a "coming soon" message (see PredatorSkill/GluttonySkill#onPressed). This
 * intercepts that exact activation (before Tensura's own onPressed runs) and repurposes it
 * as the trigger to open ReMorphed's morph menu instead, so activating Mimicry is the only
 * way to bring up the menu.
 */
public class MimicryMenuHandler {
    private static final int PREDATOR_MIMICRY_MODE = 3;
    private static final int GLUTTONY_MIMICRY_MODE = 2;

    public static void register() {
        SkillEvents.ACTIVATE_SKILL.register((SkillActivationEvent) MimicryMenuHandler::onActivateSkill);
    }

    private static EventResult onActivateSkill(Changeable<ManasSkillInstance> instance, LivingEntity entity, int keyNumber, int mode) {
        ManasSkillInstance skillInstance = instance.get();
        if (skillInstance == null || !(entity instanceof ServerPlayer player)) {
            return EventResult.pass();
        }

        boolean isMimicryActivation = (skillInstance.getSkill() == UniqueSkills.PREDATOR.get() && mode == PREDATOR_MIMICRY_MODE)
                || (skillInstance.getSkill() == UniqueSkills.GLUTTONY.get() && mode == GLUTTONY_MIMICRY_MODE);
        if (!isMimicryActivation) {
            return EventResult.pass();
        }

        MimicryNetworking.sendOpenMenu(player);
        return EventResult.interruptFalse();
    }
}
