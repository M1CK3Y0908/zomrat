package arcadium.clientother.zombies.data;

import net.minecraft.util.AxisAlignedBB;

public class HazardZone {
    public String id;
    public ZombiesMap map;
    public AxisAlignedBB bounds;
    public ThreatLevel threat = ThreatLevel.CRITICAL;
    public boolean active = true;
    public String description;

    public HazardZone(String id, ZombiesMap map, String description, ThreatLevel threat) {
        this.id = id;
        this.map = map;
        this.description = description;
        this.threat = threat;
    }
}
