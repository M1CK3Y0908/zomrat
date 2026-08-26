package arcadium.clientother.zombies.data;

import net.minecraft.util.Vec3;
import java.util.ArrayList;
import java.util.List;

public class LuckyChestState {
    public ZombiesMap map = ZombiesMap.UNKNOWN;
    public String currentRoom = "未知";
    public Vec3 position = null;
    public double distance = -1.0;
    public double horizontalAngle = 0.0;

    public boolean isOpen = false;
    public boolean active = false;
    public String lastRolledWeapon = "";
    public DetectionConfidence confidence = DetectionConfidence.CONFIRMED;

    public List<String> candidateRooms = new ArrayList<>();
    public List<String> availableWeaponPool = new ArrayList<>();
}
