package net.vaprant.firework_indicator.boost;

public final class BoostTracker {
    private static long expiryWorldTick = -1;
    private static int totalBoostDurationTicks = 0;

    private BoostTracker() {}

    public static void updateBoost(int remainingTicks, int lifetimeTicks, long currentWorldTick) {
        long newExpiryTick = currentWorldTick + remainingTicks;
        
        if (newExpiryTick > expiryWorldTick) {
            expiryWorldTick = newExpiryTick;
            totalBoostDurationTicks = lifetimeTicks;
        }
    }

    public static float getProgressRatio(long currentWorldTick) {
        if (expiryWorldTick < currentWorldTick || totalBoostDurationTicks <= 0) {
            return 0.0f;
        }
        
        float remainingTicks = (float) (expiryWorldTick - currentWorldTick);
        float progress = remainingTicks / totalBoostDurationTicks;
        
        return Math.clamp(progress, 0.0f, 1.0f);
    }

    public static boolean isBoostActive(long currentWorldTick) {
        return expiryWorldTick >= currentWorldTick;
    }
}
