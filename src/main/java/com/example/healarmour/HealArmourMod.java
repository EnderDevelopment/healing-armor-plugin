package com.example.healarmour;

import net.fabricmc.api.ModInitializer;

public final class HealArmourMod implements ModInitializer {
    public static final String MOD_ID = "healarmour";

    @Override
    public void onInitialize() {
        ModCommands.init();
    }
}
