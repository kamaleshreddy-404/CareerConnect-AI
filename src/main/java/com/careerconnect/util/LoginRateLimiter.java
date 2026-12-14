package com.careerconnect.util;

import java.util.concurrent.ConcurrentHashMap;

public class LoginRateLimiter {
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MS = 15 * 60 * 1000L; // 15 minutes
    private static final ConcurrentHashMap<String, AttemptInfo> ATTEMPTS = new ConcurrentHashMap<>();

    private static class AttemptInfo {
        int count;
        long lockedUntil;
    }

    public static boolean isBlocked(String key) {
        if (key == null) return false;
        AttemptInfo info = ATTEMPTS.get(key.toLowerCase());
        if (info == null) return false;
        if (info.lockedUntil > System.currentTimeMillis()) {
            return true;
        }
        if (info.lockedUntil > 0 && info.lockedUntil <= System.currentTimeMillis()) {
            ATTEMPTS.remove(key.toLowerCase());
        }
        return false;
    }

    public static long getRemainingLockSeconds(String key) {
        if (key == null) return 0;
        AttemptInfo info = ATTEMPTS.get(key.toLowerCase());
        if (info == null) return 0;
        long diff = info.lockedUntil - System.currentTimeMillis();
        return diff > 0 ? (diff / 1000L) + 1 : 0;
    }

    public static void recordFailure(String key) {
        if (key == null) return;
        String normalized = key.toLowerCase();
        ATTEMPTS.compute(normalized, (k, existing) -> {
            AttemptInfo info = (existing == null) ? new AttemptInfo() : existing;
            info.count++;
            if (info.count >= MAX_ATTEMPTS) {
                info.lockedUntil = System.currentTimeMillis() + LOCK_DURATION_MS;
            }
            return info;
        });
    }

    public static void recordSuccess(String key) {
        if (key != null) {
            ATTEMPTS.remove(key.toLowerCase());
        }
    }

    public static void clearAll() {
        ATTEMPTS.clear();
    }
}
