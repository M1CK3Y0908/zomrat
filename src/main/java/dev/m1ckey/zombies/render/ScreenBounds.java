package dev.m1ckey.zombies.render;

/**
 * Reusable screen-space result of projecting an entity's bounding box.
 *
 * <p>The legacy code returned a fresh {@code Vector4d} plus ~20 intermediate objects per entity per
 * frame (audit F-03). Callers now own one of these and pass it in, so projecting N entities allocates
 * nothing.</p>
 */
public final class ScreenBounds {

    private double minX;
    private double minY;
    private double maxX;
    private double maxY;
    private float minDepth;
    private float maxDepth;
    private boolean visible;
    private int corners;

    public void reset() {
        this.minX = Double.MAX_VALUE;
        this.minY = Double.MAX_VALUE;
        this.maxX = -Double.MAX_VALUE;
        this.maxY = -Double.MAX_VALUE;
        this.minDepth = Float.MAX_VALUE;
        this.maxDepth = -Float.MAX_VALUE;
        this.visible = false;
        this.corners = 0;
    }

    /** Adds a projected corner; ignored when the depth is outside the visible range. */
    public void accumulate(float winX, float winY, float winZ) {
        if (!(winZ >= 0.0F) || !(winZ < 1.0F)) {
            return; // legacy clip test: the near plane is inclusive, the far plane is not
        }
        if (winX < this.minX) {
            this.minX = winX;
        }
        if (winY < this.minY) {
            this.minY = winY;
        }
        if (winX > this.maxX) {
            this.maxX = winX;
        }
        if (winY > this.maxY) {
            this.maxY = winY;
        }
        if (winZ < this.minDepth) {
            this.minDepth = winZ;
        }
        if (winZ > this.maxDepth) {
            this.maxDepth = winZ;
        }
        this.visible = true;
        this.corners++;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public double minX() {
        return this.minX;
    }

    public double minY() {
        return this.minY;
    }

    public double maxX() {
        return this.maxX;
    }

    public double maxY() {
        return this.maxY;
    }

    public float minDepth() {
        return this.minDepth;
    }

    public float maxDepth() {
        return this.maxDepth;
    }

    public int projectedCorners() {
        return this.corners;
    }

    public double width() {
        return this.maxX - this.minX;
    }

    public double height() {
        return this.maxY - this.minY;
    }

    @Override
    public String toString() {
        return this.visible
                ? String.format("ScreenBounds[%.1f..%.1f x %.1f..%.1f]", this.minX, this.maxX, this.minY, this.maxY)
                : "ScreenBounds[not visible]";
    }
}
