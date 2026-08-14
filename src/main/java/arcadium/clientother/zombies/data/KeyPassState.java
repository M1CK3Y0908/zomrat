package arcadium.clientother.zombies.data;

import net.minecraft.util.Vec3;

public class KeyPassState {
    public String color; // "GREEN", "YELLOW", "RED", "BLACK"
    public String displayName;
    public boolean obtained;
    public boolean crafted;
    public boolean used;
    public Vec3 position;

    public KeyPassState(String color, String displayName) {
        this.color = color;
        this.displayName = displayName;
    }
}
