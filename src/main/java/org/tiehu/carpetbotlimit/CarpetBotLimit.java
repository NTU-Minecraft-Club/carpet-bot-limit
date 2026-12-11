package org.tiehu.carpetbotlimit;

import net.fabricmc.api.ModInitializer;

public class CarpetBotLimit implements ModInitializer {
    @Override
    public void onInitialize() {
        BotLimitConfig.load();
    }
}
