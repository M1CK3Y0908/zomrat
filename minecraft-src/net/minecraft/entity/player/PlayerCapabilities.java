/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.player;

import net.minecraft.nbt.NBTTagCompound;

public class PlayerCapabilities {
    public boolean disableDamage;
    public boolean isFlying;
    public boolean allowFlying;
    public boolean isCreativeMode;
    public boolean allowEdit = true;
    private float flySpeed = 0.05f;
    private float walkSpeed = 0.1f;

    public void writeCapabilitiesToNBT(NBTTagCompound nBTTagCompound) {
        \u2603 = new NBTTagCompound();
        \u2603.setBoolean("invulnerable", this.disableDamage);
        \u2603.setBoolean("flying", this.isFlying);
        \u2603.setBoolean("mayfly", this.allowFlying);
        \u2603.setBoolean("instabuild", this.isCreativeMode);
        \u2603.setBoolean("mayBuild", this.allowEdit);
        \u2603.setFloat("flySpeed", this.flySpeed);
        \u2603.setFloat("walkSpeed", this.walkSpeed);
        nBTTagCompound.setTag("abilities", \u2603);
    }

    public void readCapabilitiesFromNBT(NBTTagCompound nBTTagCompound) {
        if (nBTTagCompound.hasKey("abilities", 10)) {
            \u2603 = nBTTagCompound.getCompoundTag("abilities");
            this.disableDamage = \u2603.getBoolean("invulnerable");
            this.isFlying = \u2603.getBoolean("flying");
            this.allowFlying = \u2603.getBoolean("mayfly");
            this.isCreativeMode = \u2603.getBoolean("instabuild");
            if (\u2603.hasKey("flySpeed", 99)) {
                this.flySpeed = \u2603.getFloat("flySpeed");
                this.walkSpeed = \u2603.getFloat("walkSpeed");
            }
            if (\u2603.hasKey("mayBuild", 1)) {
                this.allowEdit = \u2603.getBoolean("mayBuild");
            }
        }
    }

    public float getFlySpeed() {
        return this.flySpeed;
    }

    public void setFlySpeed(float f) {
        this.flySpeed = f;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    public void setPlayerWalkSpeed(float f) {
        this.walkSpeed = f;
    }
}

