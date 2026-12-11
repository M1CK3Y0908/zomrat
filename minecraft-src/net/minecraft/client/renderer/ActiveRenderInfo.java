/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.glu.GLU
 */
package net.minecraft.client.renderer;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class ActiveRenderInfo {
    private static final IntBuffer VIEWPORT = GLAllocation.createDirectIntBuffer(16);
    private static final FloatBuffer MODELVIEW = GLAllocation.createDirectFloatBuffer(16);
    private static final FloatBuffer PROJECTION = GLAllocation.createDirectFloatBuffer(16);
    private static final FloatBuffer OBJECTCOORDS = GLAllocation.createDirectFloatBuffer(3);
    private static Vec3 position = new Vec3(0.0, 0.0, 0.0);
    private static float rotationX;
    private static float rotationXZ;
    private static float rotationZ;
    private static float rotationYZ;
    private static float rotationXY;

    public static void updateRenderInfo(EntityPlayer entityPlayer, boolean bl) {
        GlStateManager.getFloat(2982, MODELVIEW);
        GlStateManager.getFloat(2983, PROJECTION);
        GL11.glGetInteger((int)2978, (IntBuffer)VIEWPORT);
        float f = (VIEWPORT.get(0) + VIEWPORT.get(2)) / 2;
        \u2603 = (VIEWPORT.get(1) + VIEWPORT.get(3)) / 2;
        GLU.gluUnProject((float)f, (float)\u2603, (float)0.0f, (FloatBuffer)MODELVIEW, (FloatBuffer)PROJECTION, (IntBuffer)VIEWPORT, (FloatBuffer)OBJECTCOORDS);
        position = new Vec3(OBJECTCOORDS.get(0), OBJECTCOORDS.get(1), OBJECTCOORDS.get(2));
        int \u26032 = bl ? 1 : 0;
        \u2603 = entityPlayer.rotationPitch;
        \u2603 = entityPlayer.rotationYaw;
        rotationX = MathHelper.cos(\u2603 * (float)Math.PI / 180.0f) * (float)(1 - \u26032 * 2);
        rotationZ = MathHelper.sin(\u2603 * (float)Math.PI / 180.0f) * (float)(1 - \u26032 * 2);
        rotationYZ = -rotationZ * MathHelper.sin(\u2603 * (float)Math.PI / 180.0f) * (float)(1 - \u26032 * 2);
        rotationXY = rotationX * MathHelper.sin(\u2603 * (float)Math.PI / 180.0f) * (float)(1 - \u26032 * 2);
        rotationXZ = MathHelper.cos(\u2603 * (float)Math.PI / 180.0f);
    }

    public static Vec3 projectViewFromEntity(Entity entity, double d) {
        \u2603 = entity.prevPosX + (entity.posX - entity.prevPosX) * d;
        \u2603 = entity.prevPosY + (entity.posY - entity.prevPosY) * d;
        \u2603 = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * d;
        \u2603 = \u2603 + ActiveRenderInfo.position.xCoord;
        \u2603 = \u2603 + ActiveRenderInfo.position.yCoord;
        \u2603 = \u2603 + ActiveRenderInfo.position.zCoord;
        return new Vec3(\u2603, \u2603, \u2603);
    }

    public static Block getBlockAtEntityViewpoint(World world, Entity entity, float f) {
        Vec3 vec3 = ActiveRenderInfo.projectViewFromEntity(entity, f);
        BlockPos \u26032 = new BlockPos(vec3);
        IBlockState \u26033 = world.getBlockState(\u26032);
        Block \u26034 = \u26033.getBlock();
        if (\u26034.getMaterial().isLiquid()) {
            float f2 = 0.0f;
            if (\u26033.getBlock() instanceof BlockLiquid) {
                f2 = BlockLiquid.getLiquidHeightPercent(\u26033.getValue(BlockLiquid.LEVEL)) - 0.11111111f;
            }
            if (vec3.yCoord >= (double)(\u2603 = (float)(\u26032.getY() + 1) - f2)) {
                \u26034 = world.getBlockState(\u26032.up()).getBlock();
            }
        }
        return \u26034;
    }

    public static Vec3 getPosition() {
        return position;
    }

    public static float getRotationX() {
        return rotationX;
    }

    public static float getRotationXZ() {
        return rotationXZ;
    }

    public static float getRotationZ() {
        return rotationZ;
    }

    public static float getRotationYZ() {
        return rotationYZ;
    }

    public static float getRotationXY() {
        return rotationXY;
    }
}

