package com.dorfinkelstein.tensuramorph;

import net.neoforged.neoforge.common.ModConfigSpec;

public class TensuraMorphConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue UNLOCK_THRESHOLD = BUILDER
            .comment(
                    "ReMorphed unlocks a mob's form for ANY player once their personal kill count for it",
                    "reaches ReMorphed's own 'killToUnlock' setting (default 1). This raises that value so",
                    "ordinary kills never realistically reach it, leaving Predator/Gluttony's predation",
                    "attack as the only realistic way to unlock a form. Set to 0 to leave ReMorphed's",
                    "existing killToUnlock value untouched (e.g. if another mod/pack already configured it)."
            )
            .defineInRange("unlockThreshold", 100_000, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue DISABLE_CREATIVE_UNLOCK_ALL = BUILDER
            .comment(
                    "ReMorphed's own 'creativeUnlockAll' setting shows every mob form as already unlocked",
                    "for any creative-mode player, which would bypass this mod's Predator/Gluttony gating",
                    "entirely. Disable it (default) so mimicry stays the only way to unlock forms."
            )
            .define("disableRemorphedCreativeUnlockAll", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
