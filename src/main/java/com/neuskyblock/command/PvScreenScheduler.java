package com.neuskyblock.command;

import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.ProfileTab;
import net.minecraft.client.Minecraft;

public final class PvScreenScheduler {
    private record PendingOpen(String username, String profileName, ProfileTab initialTab) {}

    private static volatile PendingOpen pending;

    private PvScreenScheduler() {}

    public static void scheduleOpen(String username, String profileName, ProfileTab initialTab) {
        pending = new PendingOpen(username, profileName, initialTab != null ? initialTab : ProfileTab.BASIC);
    }

    public static void onEndClientTick(Minecraft client) {
        PendingOpen req = pending;
        if (req == null) {
            return;
        }
        pending = null;
            client.gui.setScreen(new GuiProfileViewer(req.username(), req.profileName(), req.initialTab()));
    }
}
