package arcadium.clientvisual.skins.render;

import arcadium.clientvisual.skins.Direction;
import java.util.ArrayList;
import java.util.List;

public class CustomizableCubeListBuilder {
    private final List<CustomizableCube> cubes = new ArrayList<>();
    private int xTexOffs;
    private int yTexOffs;
    private boolean mirror;

    public static CustomizableCubeListBuilder create() {
        return new CustomizableCubeListBuilder();
    }

    public CustomizableCubeListBuilder texOffs(int x, int y) {
        this.xTexOffs = x;
        this.yTexOffs = y;
        return this;
    }

    public CustomizableCubeListBuilder mirror(boolean mirror) {
        this.mirror = mirror;
        return this;
    }

    public List<CustomizableCube> getCubes() {
        return this.cubes;
    }

    public CustomizableCubeListBuilder addBox(float x, float y, float z, float pixelSize, Direction[] hide) {
        int textureSize = 64;
        this.cubes.add(new CustomizableCube(this.xTexOffs, this.yTexOffs, x, y, z, pixelSize, pixelSize, pixelSize, 0, 0, 0,
                this.mirror, textureSize, textureSize, hide));
        return this;
    }
}
