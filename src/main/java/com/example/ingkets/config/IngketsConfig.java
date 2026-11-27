package com.example.ingkets.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class IngketsConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue STACK_SIZE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        STACK_SIZE = b.comment("Max stack size of ingkets, including ones filled with fluid.")
                .defineInRange("stackSize", 16, 1, 64);
        SPEC = b.build();
    }

    private IngketsConfig() {}
}
