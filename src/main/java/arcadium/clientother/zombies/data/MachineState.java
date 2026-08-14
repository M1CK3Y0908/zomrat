package arcadium.clientother.zombies.data;

import net.minecraft.util.Vec3;

public class MachineState {
    public String id;
    public String displayName;
    public String room;
    public Vec3 position;

    public boolean available;
    public boolean unlocked;
    public boolean purchased;
    public boolean activated;
    public int price;

    public MachineState(String id, String displayName, String room, int price) {
        this.id = id;
        this.displayName = displayName;
        this.room = room;
        this.price = price;
    }
}
