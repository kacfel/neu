package com.neuskyblock.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.neuskyblock.data.ProfileManager;
import com.neuskyblock.data.api.PvConfig;
import com.neuskyblock.pv.ProfileTab;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class PvCommands {
    private static final SuggestionProvider<FabricClientCommandSource> PLAYER_SUGGESTIONS = (ctx, builder) -> {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        Set<String> names = new LinkedHashSet<>();

        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
                String name = info.getProfile().name();
                if (isValidMinecraftUsername(name)) {
                    names.add(name);
                }
            }
        }
        names.addAll(ProfileManager.getRecentPlayers());

        for (String name : names) {
            if (name.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    };

    private PvCommands() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        registerAlias(dispatcher, "pv", ProfileTab.BASIC);
        registerAlias(dispatcher, "pvv", ProfileTab.BASIC);
        registerAlias(dispatcher, "neuprofile", ProfileTab.BASIC);
        registerAlias(dispatcher, "viewprofile", ProfileTab.BASIC);
        registerAlias(dispatcher, "cata", ProfileTab.DUNGEON);

        dispatcher.register(ClientCommands.literal("pvkey")
                .then(ClientCommands.argument("key", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            String key = StringArgumentType.getString(ctx, "key").trim();
                            if (PvConfig.setApiKey(key)) {
                                ProfileManager.clearCache();
                                ctx.getSource().sendFeedback(Component.literal("§a[NEU-PV] Hypixel API key saved."));
                            } else {
                                ctx.getSource().sendError(Component.literal("§c[NEU-PV] Failed to save config/neuskyblock.json."));
                            }
                            return 1;
                        })
                )
        );
    }

    private static void registerAlias(CommandDispatcher<FabricClientCommandSource> dispatcher, String literal, ProfileTab tab) {
        dispatcher.register(ClientCommands.literal(literal)
                .executes(ctx -> {
                    String self = Minecraft.getInstance().getUser().getName();
                    PvScreenScheduler.scheduleOpen(self, null, tab);
                    return 1;
                })
                .then(ClientCommands.argument("player", StringArgumentType.word())
                        .suggests(PLAYER_SUGGESTIONS)
                        .executes(ctx -> {
                            String player = StringArgumentType.getString(ctx, "player");
                            PvScreenScheduler.scheduleOpen(player, null, tab);
                            return 1;
                        })
                        .then(ClientCommands.argument("profile", StringArgumentType.word())
                                .executes(ctx -> {
                                    String player = StringArgumentType.getString(ctx, "player");
                                    String profile = StringArgumentType.getString(ctx, "profile");
                                    PvScreenScheduler.scheduleOpen(player, profile, tab);
                                    return 1;
                                })
                        )
                )
        );
    }

    private static boolean isValidMinecraftUsername(String name) {
        if (name == null || name.length() < 3 || name.length() > 16) return false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
            if (!ok) return false;
        }
        return true;
    }
}
