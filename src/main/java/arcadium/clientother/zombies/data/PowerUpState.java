package arcadium.clientother.zombies.data;

import net.minecraft.util.Vec3;

public class PowerUpState {
    public String type; // "INSTA_KILL", "MAX_AMMO", "DOUBLE_GOLD", "CARPENTER", "SHOPPING_SPREE", "BONUS_GOLD"
    public String displayName;
    public Vec3 position;
    public boolean active;
    public long spawnTick;
    public int totalDurationSeconds;
    public int remainingSeconds;

    public PowerUpState(String type, String displayName, int totalDurationSeconds) {
        this.type = type;
        this.displayName = displayName;
        this.totalDurationSeconds = totalDurationSeconds;
        this.remainingSeconds = totalDurationSeconds;
    }
}
