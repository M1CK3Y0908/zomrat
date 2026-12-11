/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class Timer {
    float ticksPerSecond;
    private double lastHRTime;
    public int elapsedTicks;
    public float renderPartialTicks;
    public float timerSpeed = 1.0f;
    public float elapsedPartialTicks;
    private long lastSyncSysClock;
    private long lastSyncHRClock;
    private long counter;
    private double timeSyncAdjustment = 1.0;

    public Timer(float f) {
        this.ticksPerSecond = f;
        this.lastSyncSysClock = Minecraft.getSystemTime();
        this.lastSyncHRClock = System.nanoTime() / 1000000L;
    }

    public void updateTimer() {
        long l = Minecraft.getSystemTime();
        \u2603 = l - this.lastSyncSysClock;
        l2 = System.nanoTime() / 1000000L;
        double \u26032 = (double)l2 / 1000.0;
        if (\u2603 > 1000L || \u2603 < 0L) {
            this.lastHRTime = \u26032;
        } else {
            this.counter += \u2603;
            if (this.counter > 1000L) {
                \u2603 = l2 - this.lastSyncHRClock;
                double d = (double)this.counter / (double)\u2603;
                this.timeSyncAdjustment += (d - this.timeSyncAdjustment) * (double)0.2f;
                this.lastSyncHRClock = l2;
                this.counter = 0L;
            }
            if (this.counter < 0L) {
                long l2;
                this.lastSyncHRClock = l2;
            }
        }
        this.lastSyncSysClock = l;
        double \u26033 = (\u26032 - this.lastHRTime) * this.timeSyncAdjustment;
        this.lastHRTime = \u26032;
        \u26033 = MathHelper.clamp_double(\u26033, 0.0, 1.0);
        this.elapsedPartialTicks = (float)((double)this.elapsedPartialTicks + \u26033 * (double)this.timerSpeed * (double)this.ticksPerSecond);
        this.elapsedTicks = (int)this.elapsedPartialTicks;
        this.elapsedPartialTicks -= (float)this.elapsedTicks;
        if (this.elapsedTicks > 10) {
            this.elapsedTicks = 10;
        }
        this.renderPartialTicks = this.elapsedPartialTicks;
    }
}

