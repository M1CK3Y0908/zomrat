package arcadium.clientother.zombies.data;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

import java.util.ArrayList;
import java.util.List;

public class MapRoom {
    public String id;
    public String displayName;
    public AxisAlignedBB bounds;
    public boolean unlocked;

    public List<Vec3> specialPoints = new ArrayList<>();
    public List<Vec3> machinePoints = new ArrayList<>();
    public List<Vec3> luckyChestPoints = new ArrayList<>();

    public MapRoom(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }
}
