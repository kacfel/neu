package com.neuskyblock.data;

import com.neuskyblock.data.api.EliteBotClient;
import com.neuskyblock.data.api.HttpUtil;
import com.neuskyblock.data.api.HypixelV2Client;
import com.neuskyblock.data.api.MojangUuidClient;
import com.neuskyblock.data.api.PvConfig;
import com.neuskyblock.data.api.SkyCryptV2Client;
import com.neuskyblock.data.model.ProfileBundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ProfileManager {
    private static final long CACHE_TTL_MS = 180_000L;
    private static final int MAX_RECENT_PLAYERS = 6;

    private static final ExecutorService EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();
    private static final Map<String, ProfileBundle> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<ProfileBundle>> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final Set<String> RECENT_PLAYERS = Collections.synchronizedSet(new LinkedHashSet<>());

    private ProfileManager() {}

    public static void clearCache() {
        CACHE.clear();
    }

    public static CompletableFuture<ProfileBundle> loadProfile(String username, boolean forceRefresh) {
        if (username == null || username.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Username cannot be empty."));
        }
        String key = username.trim().toLowerCase(Locale.ROOT);
        recordRecentPlayer(username.trim());

        if (!forceRefresh) {
            ProfileBundle cached = CACHE.get(key);
            if (cached != null && (System.currentTimeMillis() - cached.fetchedAtMillis()) < CACHE_TTL_MS) {
                return CompletableFuture.completedFuture(cached);
            }
        }

        return IN_FLIGHT.computeIfAbsent(key, k -> CompletableFuture.supplyAsync(() -> {
            try {
                MojangUuidClient.PlayerIdentity identity = MojangUuidClient.resolve(username.trim());
                ProfileBundle bundle;
                if (PvConfig.hasApiKey()) {
                    bundle = HypixelV2Client.fetch(identity);
                } else {
                    try {
                        bundle = SkyCryptV2Client.fetch(identity);
                    } catch (HttpUtil.ApiException skyCryptError) {
                        if (skyCryptError.statusCode == 404) {
                            throw new RuntimeException(skyCryptError.getMessage(), skyCryptError);
                        }
                        try {
                            bundle = EliteBotClient.fetch(identity);
                        } catch (HttpUtil.ApiException fallbackError) {
                            throw new RuntimeException("Set your Hypixel API key using /pvkey <key>", skyCryptError);
                        }
                    }
                }
                CACHE.put(k, bundle);
                CACHE.put(bundle.username().toLowerCase(Locale.ROOT), bundle);
                return bundle;
            } catch (HttpUtil.ApiException e) {
                throw new RuntimeException(e.getMessage(), e);
            } finally {
                IN_FLIGHT.remove(k);
            }
        }, EXECUTOR));
    }

    public static void recordRecentPlayer(String username) {
        if (username == null || username.isBlank()) return;
        synchronized (RECENT_PLAYERS) {
            RECENT_PLAYERS.removeIf(existing -> existing.equalsIgnoreCase(username));
            List<String> reordered = new ArrayList<>();
            reordered.add(username);
            reordered.addAll(RECENT_PLAYERS);
            RECENT_PLAYERS.clear();
            for (int i = 0; i < Math.min(reordered.size(), MAX_RECENT_PLAYERS); i++) {
                RECENT_PLAYERS.add(reordered.get(i));
            }
        }
    }

    public static List<String> getRecentPlayers() {
        synchronized (RECENT_PLAYERS) {
            return new ArrayList<>(RECENT_PLAYERS);
        }
    }
}
