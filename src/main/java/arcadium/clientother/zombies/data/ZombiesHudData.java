package arcadium.clientother.zombies.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ZombiesHudData {
    public boolean inZombiesGame = false;
    public ZombiesMap map = ZombiesMap.UNKNOWN;
    public String currentRoom = "";
    public int currentRound = 0;
    public int maxRounds = 30;
    public int zombiesLeft = 0;
    public String difficulty = "Normal";
    public String gameTime = "";

    // Active Bosses and Threats
    public List<BossState> activeBosses = new ArrayList<>();
    public List<TrackedThreat> activeThreats = new ArrayList<>();
    public List<IndicatorTarget> indicatorTargets = new ArrayList<>();

    // Nearest Threat & Primary Target for HUD
    public IndicatorTarget primaryTarget = null;
    public TrackedThreat nearestThreat = null;

    // Lucky Chest & PowerUps
    public LuckyChestState luckyChest = new LuckyChestState();
    public List<PowerUpState> activePowerUps = new ArrayList<>();

    // Map Specific Mechanisms
    public MapSpecialData mapSpecial = new MapSpecialData();

    // Unknown Entity Logger (for runtime diagnostics without guessing)
    public List<String> unrecordedEntities = new ArrayList<>();

    public synchronized void sortAndSelectPrimaryTarget() {
        if (!indicatorTargets.isEmpty()) {
            Collections.sort(indicatorTargets);
            primaryTarget = indicatorTargets.get(0);
        } else {
            primaryTarget = null;
        }

        if (!activeThreats.isEmpty()) {
            Collections.sort(activeThreats);
            nearestThreat = activeThreats.get(0);
        } else {
            nearestThreat = null;
        }
    }
}
