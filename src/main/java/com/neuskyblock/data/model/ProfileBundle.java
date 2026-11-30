package com.neuskyblock.data.model;

import java.util.List;
import java.util.Locale;

public record ProfileBundle(
        String username,
        String uuid,
        String skinTextureBase64,
        List<SkyBlockProfile> profiles,
        long fetchedAtMillis,
        String sourceName
) {
    public SkyBlockProfile findProfile(String requestedProfileName) {
        if (profiles == null || profiles.isEmpty()) {
            return null;
        }
        if (requestedProfileName != null && !requestedProfileName.isBlank()) {
            String target = requestedProfileName.trim().toLowerCase(Locale.ROOT);
            for (SkyBlockProfile p : profiles) {
                if (p.cuteName.toLowerCase(Locale.ROOT).equals(target)
                        || p.profileId.equalsIgnoreCase(target)) {
                    return p;
                }
            }
        }
        for (SkyBlockProfile p : profiles) {
            if (p.current) {
                return p;
            }
        }
        return profiles.getFirst();
    }
}
