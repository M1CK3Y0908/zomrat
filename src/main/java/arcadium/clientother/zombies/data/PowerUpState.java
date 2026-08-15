package arcadium.clientother.zombies.data;

import net.minecraft.util.Vec3;

public class PowerUpState {
    public String type; // "INSTANT_KILL", "MAX_AMMO", "DOUBLE_GOLD", "CARPENTER", "SHOPPING_SPREE", "BONUS_GOLD"
    public String displayName;
    public Vec3 position;
    public boolean active = true;
    public long spawnTick;
    public int totalDurationSeconds;
    public int remainingSeconds;
    public long startTimeMs;
    public long durationMs;

    public PowerUpState(String type, String displayName, int totalDurationSeconds) {
        this.type = type;
        this.displayName = displayName;
        this.totalDurationSeconds = totalDurationSeconds;
        this.remainingSeconds = totalDurationSeconds;
        this.startTimeMs = System.currentTimeMillis();
        this.durationMs = totalDurationSeconds * 1000L;
    }

    public void refreshTimer(int durationSeconds) {
        this.totalDurationSeconds = durationSeconds;
        this.remainingSeconds = durationSeconds;
        this.durationMs = durationSeconds * 1000L;
        this.startTimeMs = System.currentTimeMillis();
    }

    public long getRemainingMs() {
        if (durationMs <= 0) return 0;
        long elapsed = System.currentTimeMillis() - startTimeMs;
        return Math.max(0, durationMs - elapsed);
    }

    public String getFormattedTime() {
        long remMs = getRemainingMs();
        int totalSec = (int) Math.ceil(remMs / 1000.0);
        int min = totalSec / 60;
        int sec = totalSec % 60;
        return String.format("%d:%02d", min, sec);
    }

    public float getProgress() {
        if (durationMs <= 0) return 0.0f;
        return Math.min(1.0f, Math.max(0.0f, (float) getRemainingMs() / (float) durationMs));
    }

    public boolean isExpired() {
        return getRemainingMs() <= 0;
    }
}
