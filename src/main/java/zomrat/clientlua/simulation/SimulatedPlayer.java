package zomrat.clientlua.simulation;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.util.*;
import net.minecraft.world.World;

import java.util.List;

public class SimulatedPlayer {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public double posX;
    public double posY;
    public double posZ;
    public double motionX;
    public double motionY;
    public double motionZ;
    public float rotationYaw;
    public float rotationPitch;
    public boolean onGround;
    public boolean isCollidedHorizontally;
    public boolean isCollidedVertically;
    public AxisAlignedBB boundingBox;

    public float moveForward = 0.0f;
    public float moveStrafe = 0.0f;
    public boolean jump = false;
    public boolean sneak = false;
    public boolean sprinting = false;
    public float stepHeight = 0.6f;

    public SimulatedPlayer(double x, double y, double z, double mx, double my, double mz, float yaw, float pitch, boolean onGround) {
        this.posX = x;
        this.posY = y;
        this.posZ = z;
        this.motionX = mx;
        this.motionY = my;
        this.motionZ = mz;
        this.rotationYaw = yaw;
        this.rotationPitch = pitch;
        this.onGround = onGround;
        float w = 0.6f / 2.0f;
        float h = 1.8f;
        this.boundingBox = new AxisAlignedBB(x - w, y, z - w, x + w, y + h, z + w);
    }

    public static SimulatedPlayer fromClientPlayer() {
        if (mc.thePlayer == null) {
            return new SimulatedPlayer(0, 0, 0, 0, 0, 0, 0, 0, true);
        }
        EntityPlayerSP p = mc.thePlayer;
        SimulatedPlayer sim = new SimulatedPlayer(p.posX, p.posY, p.posZ, p.motionX, p.motionY, p.motionZ, p.rotationYaw, p.rotationPitch, p.onGround);
        if (p.movementInput != null) {
            sim.moveForward = p.movementInput.moveForward;
            sim.moveStrafe = p.movementInput.moveStrafe;
            sim.jump = p.movementInput.jump;
            sim.sneak = p.movementInput.sneak;
        }
        sim.sprinting = p.isSprinting();
        sim.stepHeight = p.stepHeight;
        return sim;
    }

    public void tick() {
        World world = mc.theWorld;
        if (world == null) return;

        // 1. Handle Jumping
        if (this.jump && this.onGround) {
            this.motionY = 0.42F;
            if (mc.thePlayer != null && mc.thePlayer.isPotionActive(Potion.jump)) {
                this.motionY += (float) (mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
            }
            if (this.sprinting) {
                float f = this.rotationYaw * 0.017453292F;
                this.motionX -= MathHelper.sin(f) * 0.2F;
                this.motionZ += MathHelper.cos(f) * 0.2F;
            }
        }

        // 2. Move Strafe & Forward
        float strafe = this.moveStrafe * 0.98F;
        float forward = this.moveForward * 0.98F;
        if (this.sneak) {
            strafe = (float) ((double) strafe * 0.3D);
            forward = (float) ((double) forward * 0.3D);
        }

        float friction = 0.91F;
        if (this.onGround) {
            BlockPos underPos = new BlockPos(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ));
            Block block = world.getBlockState(underPos).getBlock();
            friction = block.slipperiness * 0.91F;
        }

        float f4 = 0.16277136F / (friction * friction * friction);
        float moveFactor = this.onGround ? (0.1F * (this.sprinting ? 1.3F : 1.0F) * f4) : (this.sprinting ? 0.026F : 0.02F);

        // Move Flying logic (apply input acceleration)
        float f = strafe * strafe + forward * forward;
        if (f >= 1.0E-4F) {
            f = MathHelper.sqrt_float(f);
            if (f < 1.0F) f = 1.0F;
            f = moveFactor / f;
            strafe *= f;
            forward *= f;
            float f1 = MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F);
            float f2 = MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F);
            this.motionX += (double) (strafe * f2 - forward * f1);
            this.motionZ += (double) (forward * f2 + strafe * f1);
        }

        // 3. Move Entity with Collisions
        moveEntity(this.motionX, this.motionY, this.motionZ, world);

        // 4. Gravity & Drag
        this.motionY -= 0.08D;
        this.motionY *= 0.9800000190734863D;
        this.motionX *= (double) friction;
        this.motionZ *= (double) friction;
    }

    private void moveEntity(double x, double y, double z, World world) {
        double originalX = x;
        double originalY = y;
        double originalZ = z;

        List<AxisAlignedBB> list = world.getCollidingBoundingBoxes(mc.thePlayer != null ? mc.thePlayer : null, this.boundingBox.addCoord(x, y, z));

        for (AxisAlignedBB aabb : list) {
            y = aabb.calculateYOffset(this.boundingBox, y);
        }
        this.boundingBox = this.boundingBox.offset(0.0D, y, 0.0D);

        for (AxisAlignedBB aabb : list) {
            x = aabb.calculateXOffset(this.boundingBox, x);
        }
        this.boundingBox = this.boundingBox.offset(x, 0.0D, 0.0D);

        for (AxisAlignedBB aabb : list) {
            z = aabb.calculateZOffset(this.boundingBox, z);
        }
        this.boundingBox = this.boundingBox.offset(0.0D, 0.0D, z);

        this.posX = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0D;
        this.posY = this.boundingBox.minY;
        this.posZ = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0D;

        this.isCollidedHorizontally = originalX != x || originalZ != z;
        this.isCollidedVertically = originalY != y;
        this.onGround = this.isCollidedVertically && originalY < 0.0D;

        if (originalX != x) this.motionX = 0.0D;
        if (originalZ != z) this.motionZ = 0.0D;
        if (originalY != y) this.motionY = 0.0D;
    }
}
