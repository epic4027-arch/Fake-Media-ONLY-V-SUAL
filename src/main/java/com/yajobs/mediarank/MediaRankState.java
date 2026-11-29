package com.yajobs.mediarank;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MediaRankState {
    private static boolean mediaRankEnabled = false;
    private static final Map<UUID, Boolean> remoteStates = new ConcurrentHashMap<>();

    public static boolean isMediaRankEnabled() {
        return mediaRankEnabled;
    }

    public static void toggle() {
        mediaRankEnabled = !mediaRankEnabled;
    }

    public static void setRemoteState(UUID uuid, boolean enabled) {
        if (uuid != null) {
            remoteStates.put(uuid, enabled);
        }
    }

    public static boolean hasMediaRank(UUID uuid, UUID selfUuid) {
        if (uuid == null) return false;
        if (uuid.equals(selfUuid)) {
            return mediaRankEnabled;
        }
        return remoteStates.getOrDefault(uuid, false);
    }

    public static void clearRemote() {
        remoteStates.clear();
    }
}
