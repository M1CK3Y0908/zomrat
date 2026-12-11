/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Strings
 *  com.google.common.collect.Lists
 *  org.lwjgl.opengl.Display
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.gui;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3i;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class GuiOverlayDebug
extends Gui {
    private final Minecraft mc;
    private final FontRenderer fontRenderer;

    public GuiOverlayDebug(Minecraft minecraft) {
        this.mc = minecraft;
        this.fontRenderer = minecraft.fontRendererObj;
    }

    public void renderDebugInfo(ScaledResolution scaledResolution) {
        this.mc.mcProfiler.startSection("debug");
        GlStateManager.pushMatrix();
        this.renderDebugInfoLeft();
        this.renderDebugInfoRight(scaledResolution);
        GlStateManager.popMatrix();
        if (this.mc.gameSettings.showLagometer) {
            this.renderLagometer();
        }
        this.mc.mcProfiler.endSection();
    }

    private boolean isReducedDebug() {
        return this.mc.thePlayer.hasReducedDebug() || this.mc.gameSettings.reducedDebugInfo;
    }

    protected void renderDebugInfoLeft() {
        List<String> list = this.call();
        for (int i = 0; i < list.size(); ++i) {
            String string = list.get(i);
            if (Strings.isNullOrEmpty((String)string)) continue;
            int \u26032 = this.fontRenderer.FONT_HEIGHT;
            int \u26033 = this.fontRenderer.getStringWidth(string);
            int \u26034 = 2;
            int \u26035 = 2 + \u26032 * i;
            GuiOverlayDebug.drawRect(1, \u26035 - 1, 2 + \u26033 + 1, \u26035 + \u26032 - 1, -1873784752);
            this.fontRenderer.drawString(string, 2, \u26035, 0xE0E0E0);
        }
    }

    protected void renderDebugInfoRight(ScaledResolution scaledResolution) {
        List<String> list = this.getDebugInfoRight();
        for (int i = 0; i < list.size(); ++i) {
            String string = list.get(i);
            if (Strings.isNullOrEmpty((String)string)) continue;
            int \u26032 = this.fontRenderer.FONT_HEIGHT;
            int \u26033 = this.fontRenderer.getStringWidth(string);
            int \u26034 = scaledResolution.getScaledWidth() - 2 - \u26033;
            int \u26035 = 2 + \u26032 * i;
            GuiOverlayDebug.drawRect(\u26034 - 1, \u26035 - 1, \u26034 + \u26033 + 1, \u26035 + \u26032 - 1, -1873784752);
            this.fontRenderer.drawString(string, \u26034, \u26035, 0xE0E0E0);
        }
    }

    protected List<String> call() {
        BlockPos blockPos = new BlockPos(this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().getEntityBoundingBox().minY, this.mc.getRenderViewEntity().posZ);
        if (this.isReducedDebug()) {
            return Lists.newArrayList((Object[])new String[]{"Minecraft 1.8.9 (" + this.mc.getVersion() + "/" + ClientBrandRetriever.getClientModName() + ")", this.mc.debug, this.mc.renderGlobal.getDebugInfoRenders(), this.mc.renderGlobal.getDebugInfoEntities(), "P: " + this.mc.effectRenderer.getStatistics() + ". T: " + this.mc.theWorld.getDebugLoadedEntities(), this.mc.theWorld.getProviderName(), "", String.format("Chunk-relative: %d %d %d", blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF)});
        }
        Entity \u26032 = this.mc.getRenderViewEntity();
        EnumFacing \u26033 = \u26032.getHorizontalFacing();
        String \u26034 = "Invalid";
        switch (\u26033) {
            case NORTH: {
                \u26034 = "Towards negative Z";
                break;
            }
            case SOUTH: {
                \u26034 = "Towards positive Z";
                break;
            }
            case WEST: {
                \u26034 = "Towards negative X";
                break;
            }
            case EAST: {
                \u26034 = "Towards positive X";
            }
        }
        ArrayList \u26035 = Lists.newArrayList((Object[])new String[]{"Minecraft 1.8.9 (" + this.mc.getVersion() + "/" + ClientBrandRetriever.getClientModName() + ")", this.mc.debug, this.mc.renderGlobal.getDebugInfoRenders(), this.mc.renderGlobal.getDebugInfoEntities(), "P: " + this.mc.effectRenderer.getStatistics() + ". T: " + this.mc.theWorld.getDebugLoadedEntities(), this.mc.theWorld.getProviderName(), "", String.format("XYZ: %.3f / %.5f / %.3f", this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().getEntityBoundingBox().minY, this.mc.getRenderViewEntity().posZ), String.format("Block: %d %d %d", blockPos.getX(), blockPos.getY(), blockPos.getZ()), String.format("Chunk: %d %d %d in %d %d %d", blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF, blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4), String.format("Facing: %s (%s) (%.1f / %.1f)", \u26033, \u26034, Float.valueOf(MathHelper.wrapAngleTo180_float(\u26032.rotationYaw)), Float.valueOf(MathHelper.wrapAngleTo180_float(\u26032.rotationPitch)))});
        if (this.mc.theWorld != null && this.mc.theWorld.isBlockLoaded(blockPos)) {
            Object object = this.mc.theWorld.getChunkFromBlockCoords(blockPos);
            \u26035.add("Biome: " + ((Chunk)object).getBiome((BlockPos)blockPos, (WorldChunkManager)this.mc.theWorld.getWorldChunkManager()).biomeName);
            \u26035.add("Light: " + ((Chunk)object).getLightSubtracted(blockPos, 0) + " (" + ((Chunk)object).getLightFor(EnumSkyBlock.SKY, blockPos) + " sky, " + ((Chunk)object).getLightFor(EnumSkyBlock.BLOCK, blockPos) + " block)");
            DifficultyInstance \u26036 = this.mc.theWorld.getDifficultyForLocation(blockPos);
            if (this.mc.isIntegratedServerRunning() && this.mc.getIntegratedServer() != null && (\u2603 = this.mc.getIntegratedServer().getConfigurationManager().getPlayerByUUID(this.mc.thePlayer.getUniqueID())) != null) {
                \u26036 = \u2603.worldObj.getDifficultyForLocation(new BlockPos(\u2603));
            }
            \u26035.add(String.format("Local Difficulty: %.2f (Day %d)", Float.valueOf(\u26036.getAdditionalDifficulty()), this.mc.theWorld.getWorldTime() / 24000L));
        }
        if (this.mc.entityRenderer != null && this.mc.entityRenderer.isShaderActive()) {
            \u26035.add("Shader: " + this.mc.entityRenderer.getShaderGroup().getShaderGroupName());
        }
        if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && this.mc.objectMouseOver.getBlockPos() != null) {
            object = this.mc.objectMouseOver.getBlockPos();
            \u26035.add(String.format("Looking at: %d %d %d", ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ()));
        }
        return \u26035;
    }

    protected List<String> getDebugInfoRight() {
        long l = Runtime.getRuntime().maxMemory();
        \u2603 = Runtime.getRuntime().totalMemory();
        \u2603 = Runtime.getRuntime().freeMemory();
        \u2603 = \u2603 - \u2603;
        ArrayList \u26032 = Lists.newArrayList((Object[])new String[]{String.format("Java: %s %dbit", System.getProperty("java.version"), this.mc.isJava64bit() ? 64 : 32), String.format("Mem: % 2d%% %03d/%03dMB", \u2603 * 100L / l, GuiOverlayDebug.bytesToMb(\u2603), GuiOverlayDebug.bytesToMb(l)), String.format("Allocated: % 2d%% %03dMB", \u2603 * 100L / l, GuiOverlayDebug.bytesToMb(\u2603)), "", String.format("CPU: %s", OpenGlHelper.getCpu()), "", String.format("Display: %dx%d (%s)", Display.getWidth(), Display.getHeight(), GL11.glGetString((int)7936)), GL11.glGetString((int)7937), GL11.glGetString((int)7938)});
        if (this.isReducedDebug()) {
            return \u26032;
        }
        if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && this.mc.objectMouseOver.getBlockPos() != null) {
            BlockPos blockPos = this.mc.objectMouseOver.getBlockPos();
            IBlockState \u26033 = this.mc.theWorld.getBlockState(blockPos);
            if (this.mc.theWorld.getWorldType() != WorldType.DEBUG_WORLD) {
                \u26033 = \u26033.getBlock().getActualState(\u26033, this.mc.theWorld, blockPos);
            }
            \u26032.add("");
            \u26032.add(String.valueOf(Block.blockRegistry.getNameForObject(\u26033.getBlock())));
            for (Map.Entry entry : \u26033.getProperties().entrySet()) {
                String string = ((Comparable)entry.getValue()).toString();
                if (entry.getValue() == Boolean.TRUE) {
                    string = (Object)((Object)EnumChatFormatting.GREEN) + string;
                } else if (entry.getValue() == Boolean.FALSE) {
                    string = (Object)((Object)EnumChatFormatting.RED) + string;
                }
                \u26032.add(((IProperty)entry.getKey()).getName() + ": " + string);
            }
        }
        return \u26032;
    }

    private void renderLagometer() {
        GlStateManager.disableDepth();
        FrameTimer frameTimer = this.mc.getFrameTimer();
        int \u26032 = frameTimer.getLastIndex();
        int \u26033 = frameTimer.getIndex();
        long[] \u26034 = frameTimer.getFrames();
        ScaledResolution \u26035 = new ScaledResolution(this.mc);
        int \u26036 = \u26032;
        int \u26037 = 0;
        GuiOverlayDebug.drawRect(0, \u26035.getScaledHeight() - 60, 240, \u26035.getScaledHeight(), -1873784752);
        while (\u26036 != \u26033) {
            int n = frameTimer.getLagometerValue(\u26034[\u26036], 30);
            \u2603 = this.getFrameColor(MathHelper.clamp_int(n, 0, 60), 0, 30, 60);
            this.drawVerticalLine(\u26037, \u26035.getScaledHeight(), \u26035.getScaledHeight() - n, \u2603);
            ++\u26037;
            \u26036 = frameTimer.parseIndex(\u26036 + 1);
        }
        GuiOverlayDebug.drawRect(1, \u26035.getScaledHeight() - 30 + 1, 14, \u26035.getScaledHeight() - 30 + 10, -1873784752);
        this.fontRenderer.drawString("60", 2, \u26035.getScaledHeight() - 30 + 2, 0xE0E0E0);
        this.drawHorizontalLine(0, 239, \u26035.getScaledHeight() - 30, -1);
        GuiOverlayDebug.drawRect(1, \u26035.getScaledHeight() - 60 + 1, 14, \u26035.getScaledHeight() - 60 + 10, -1873784752);
        this.fontRenderer.drawString("30", 2, \u26035.getScaledHeight() - 60 + 2, 0xE0E0E0);
        this.drawHorizontalLine(0, 239, \u26035.getScaledHeight() - 60, -1);
        this.drawHorizontalLine(0, 239, \u26035.getScaledHeight() - 1, -1);
        this.drawVerticalLine(0, \u26035.getScaledHeight() - 60, \u26035.getScaledHeight(), -1);
        this.drawVerticalLine(239, \u26035.getScaledHeight() - 60, \u26035.getScaledHeight(), -1);
        if (this.mc.gameSettings.limitFramerate <= 120) {
            this.drawHorizontalLine(0, 239, \u26035.getScaledHeight() - 60 + this.mc.gameSettings.limitFramerate / 2, -16711681);
        }
        GlStateManager.enableDepth();
    }

    private int getFrameColor(int n, int n2, int n3, int n4) {
        if (n < n3) {
            return this.blendColors(-16711936, -256, (float)n / (float)n3);
        }
        return this.blendColors(-256, -65536, (float)(n - n3) / (float)(n4 - n3));
    }

    private int blendColors(int n, int n2, float f) {
        int n3 = n >> 24 & 0xFF;
        \u2603 = n >> 16 & 0xFF;
        \u2603 = n >> 8 & 0xFF;
        \u2603 = n & 0xFF;
        \u2603 = n2 >> 24 & 0xFF;
        \u2603 = n2 >> 16 & 0xFF;
        \u2603 = n2 >> 8 & 0xFF;
        \u2603 = n2 & 0xFF;
        \u2603 = MathHelper.clamp_int((int)((float)n3 + (float)(\u2603 - n3) * f), 0, 255);
        \u2603 = MathHelper.clamp_int((int)((float)\u2603 + (float)(\u2603 - \u2603) * f), 0, 255);
        \u2603 = MathHelper.clamp_int((int)((float)\u2603 + (float)(\u2603 - \u2603) * f), 0, 255);
        \u2603 = MathHelper.clamp_int((int)((float)\u2603 + (float)(\u2603 - \u2603) * f), 0, 255);
        return \u2603 << 24 | \u2603 << 16 | \u2603 << 8 | \u2603;
    }

    private static long bytesToMb(long l) {
        return l / 1024L / 1024L;
    }
}

