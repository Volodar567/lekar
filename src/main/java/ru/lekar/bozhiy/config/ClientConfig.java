package ru.lekar.bozhiy.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue PANEL_LEFT;
    public static final ForgeConfigSpec.DoubleValue PANEL_SCALE;
    public static final ForgeConfigSpec.BooleanValue CROSS_PARTICLES;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        PANEL_LEFT = b.comment("Panel on the left side of the screen (false = right side)")
                .define("panelLeft", false);
        PANEL_SCALE = b.comment("Panel scale").defineInRange("panelScale", 1.0, 0.5, 2.0);
        CROSS_PARTICLES = b.comment("Sparkle particles around the cross (turn off on weak devices)")
                .define("crossParticles", false);
        SPEC = b.build();
    }
}
