package arcadium.clientother.zombies.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapSpecialData {
    public ZombiesMap map = ZombiesMap.UNKNOWN;
    public boolean powerActive = false;
    public boolean isRaining = false;

    public List<MapRoom> rooms = new ArrayList<>();
    public List<MachineState> machines = new ArrayList<>();
    public List<KeyPassState> keyPasses = new ArrayList<>();
    public List<HazardZone> hazardZones = new ArrayList<>();

    // Prison escape state
    public boolean escapeAvailable = false;
    public boolean escapeStarted = false;
    public int escapeTimerSeconds = 0;

    // Turret state (Prison)
    public boolean turretBuilt = false;
    public boolean turretActive = false;
    public int turretDurationSeconds = 0;

    // 提示词 §58 要求的完整字段: SpecialEvents, Buildables, Weapons, Perks, etc.
    public List<SpecialEvent> specialEvents = new ArrayList<>();
    public List<String> specialWeapons = new ArrayList<>();
    public List<String> specialPerks = new ArrayList<>();

    // Buildable Parts (Prison)
    public int buildablePartsCollected = 0;
    public int buildablePartsTotal = 0;
    public boolean buildableReady = false;
    public boolean buildableBuilt = false;

    // Boiler Room (Prison)
    public boolean boilerActive = false;
    public boolean waterDrained = false;

    // Blackhole Gun (Prison secret weapon)
    public boolean blackholeGunUnlocked = false;
    public boolean blackholeGunAvailable = false;

    // Custom key-value tags
    public Map<String, String> customProperties = new HashMap<>();
}
