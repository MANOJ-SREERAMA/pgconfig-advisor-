package com.pgadvisor.util;

public final class MemoryCalculator {
    private MemoryCalculator() {
    }

    public static int percentage(int totalMb, double ratio) {
        return Math.max(1, (int) Math.round(totalMb * ratio));
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int recommendedSharedBuffersMb(int totalMemoryMb, boolean dedicated) {
        return clamp(percentage(totalMemoryMb, dedicated ? 0.25d : 0.15d), 128, 16384);
    }

    public static int recommendedEffectiveCacheSizeMb(int totalMemoryMb, boolean dedicated) {
        return clamp(percentage(totalMemoryMb, dedicated ? 0.75d : 0.50d), 512, totalMemoryMb);
    }

    public static int recommendedWorkMemMb(int totalMemoryMb, int maxConnections) {
        int estimate = Math.max(4, (int) ((totalMemoryMb * 0.20d) / Math.max(20, maxConnections)));
        return clamp(estimate, 4, 256);
    }

    public static int recommendedMaintenanceWorkMemMb(int totalMemoryMb) {
        return clamp(percentage(totalMemoryMb, 0.05d), 64, 2048);
    }
}
