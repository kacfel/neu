package com.neuskyblock;

import com.neuskyblock.command.PvCommands;
import com.neuskyblock.command.PvScreenScheduler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class NeuPvClient implements ClientModInitializer {
    public static final String MOD_ID = "neuskyblock";

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                PvCommands.register(dispatcher)
        );
        ClientTickEvents.END_CLIENT_TICK.register(PvScreenScheduler::onEndClientTick);
    }
}
