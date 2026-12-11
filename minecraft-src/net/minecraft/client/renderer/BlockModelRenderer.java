/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer;

import java.util.BitSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3i;
import net.minecraft.world.IBlockAccess;

public class BlockModelRenderer {
    public boolean renderModel(IBlockAccess iBlockAccess, IBakedModel iBakedModel, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer) {
        Block block = iBlockState.getBlock();
        block.setBlockBoundsBasedOnState(iBlockAccess, blockPos);
        return this.renderModel(iBlockAccess, iBakedModel, iBlockState, blockPos, worldRenderer, true);
    }

    public boolean renderModel(IBlockAccess iBlockAccess, IBakedModel iBakedModel, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer, boolean bl) {
        \u2603 = Minecraft.isAmbientOcclusionEnabled() && iBlockState.getBlock().getLightValue() == 0 && iBakedModel.isAmbientOcclusion();
        try {
            Block block = iBlockState.getBlock();
            if (\u2603) {
                return this.renderModelAmbientOcclusion(iBlockAccess, iBakedModel, block, blockPos, worldRenderer, bl);
            }
            return this.renderModelStandard(iBlockAccess, iBakedModel, block, blockPos, worldRenderer, bl);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Tesselating block model");
            CrashReportCategory \u26032 = crashReport.makeCategory("Block model being tesselated");
            CrashReportCategory.addBlockInfo(\u26032, blockPos, iBlockState);
            \u26032.addCrashSection("Using AO", \u2603);
            throw new ReportedException(crashReport);
        }
    }

    public boolean renderModelAmbientOcclusion(IBlockAccess iBlockAccess, IBakedModel iBakedModel, Block block, BlockPos blockPos, WorldRenderer worldRenderer, boolean bl) {
        boolean \u26035;
        \u26035 = false;
        float[] fArray = new float[EnumFacing.values().length * 2];
        BitSet \u26032 = new BitSet(3);
        AmbientOcclusionFace \u26033 = new AmbientOcclusionFace();
        for (EnumFacing enumFacing : EnumFacing.values()) {
            List<BakedQuad> list = iBakedModel.getFaceQuads(enumFacing);
            if (list.isEmpty()) continue;
            BlockPos \u26034 = blockPos.offset(enumFacing);
            if (bl && !block.shouldSideBeRendered(iBlockAccess, \u26034, enumFacing)) continue;
            this.renderModelAmbientOcclusionQuads(iBlockAccess, block, blockPos, worldRenderer, list, fArray, \u26032, \u26033);
            \u26035 = true;
        }
        \u2603 = iBakedModel.getGeneralQuads();
        if (\u2603.size() > 0) {
            this.renderModelAmbientOcclusionQuads(iBlockAccess, block, blockPos, worldRenderer, \u2603, fArray, \u26032, \u26033);
            \u26035 = true;
        }
        return \u26035;
    }

    public boolean renderModelStandard(IBlockAccess iBlockAccess, IBakedModel iBakedModel, Block block, BlockPos blockPos, WorldRenderer worldRenderer, boolean bl) {
        boolean \u26034;
        \u26034 = false;
        BitSet bitSet = new BitSet(3);
        for (EnumFacing enumFacing : EnumFacing.values()) {
            List<BakedQuad> list = iBakedModel.getFaceQuads(enumFacing);
            if (list.isEmpty()) continue;
            BlockPos \u26032 = blockPos.offset(enumFacing);
            if (bl && !block.shouldSideBeRendered(iBlockAccess, \u26032, enumFacing)) continue;
            int \u26033 = block.getMixedBrightnessForBlock(iBlockAccess, \u26032);
            this.renderModelStandardQuads(iBlockAccess, block, blockPos, enumFacing, \u26033, false, worldRenderer, list, bitSet);
            \u26034 = true;
        }
        \u2603 = iBakedModel.getGeneralQuads();
        if (\u2603.size() > 0) {
            this.renderModelStandardQuads(iBlockAccess, block, blockPos, null, -1, true, worldRenderer, \u2603, bitSet);
            \u26034 = true;
        }
        return \u26034;
    }

    private void renderModelAmbientOcclusionQuads(IBlockAccess iBlockAccess, Block block, BlockPos blockPos, WorldRenderer worldRenderer, List<BakedQuad> list2, float[] fArray, BitSet bitSet, AmbientOcclusionFace ambientOcclusionFace) {
        List<BakedQuad> list2;
        double d = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        Block.EnumOffsetType \u26032 = block.getOffsetType();
        if (\u26032 != Block.EnumOffsetType.NONE) {
            long l = MathHelper.getPositionRandom(blockPos);
            d += ((double)((float)(l >> 16 & 0xFL) / 15.0f) - 0.5) * 0.5;
            \u2603 += ((double)((float)(l >> 24 & 0xFL) / 15.0f) - 0.5) * 0.5;
            if (\u26032 == Block.EnumOffsetType.XYZ) {
                \u2603 += ((double)((float)(l >> 20 & 0xFL) / 15.0f) - 1.0) * 0.2;
            }
        }
        for (BakedQuad \u26033 : list2) {
            this.fillQuadBounds(block, \u26033.getVertexData(), \u26033.getFace(), fArray, bitSet);
            ambientOcclusionFace.updateVertexBrightness(iBlockAccess, block, blockPos, \u26033.getFace(), fArray, bitSet);
            worldRenderer.addVertexData(\u26033.getVertexData());
            worldRenderer.putBrightness4(ambientOcclusionFace.vertexBrightness[0], ambientOcclusionFace.vertexBrightness[1], ambientOcclusionFace.vertexBrightness[2], ambientOcclusionFace.vertexBrightness[3]);
            if (\u26033.hasTintIndex()) {
                int n = block.colorMultiplier(iBlockAccess, blockPos, \u26033.getTintIndex());
                if (EntityRenderer.anaglyphEnable) {
                    n = TextureUtil.anaglyphColor(n);
                }
                float \u26034 = (float)(n >> 16 & 0xFF) / 255.0f;
                float \u26035 = (float)(n >> 8 & 0xFF) / 255.0f;
                float \u26036 = (float)(n & 0xFF) / 255.0f;
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[0] * \u26034, ambientOcclusionFace.vertexColorMultiplier[0] * \u26035, ambientOcclusionFace.vertexColorMultiplier[0] * \u26036, 4);
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[1] * \u26034, ambientOcclusionFace.vertexColorMultiplier[1] * \u26035, ambientOcclusionFace.vertexColorMultiplier[1] * \u26036, 3);
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[2] * \u26034, ambientOcclusionFace.vertexColorMultiplier[2] * \u26035, ambientOcclusionFace.vertexColorMultiplier[2] * \u26036, 2);
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[3] * \u26034, ambientOcclusionFace.vertexColorMultiplier[3] * \u26035, ambientOcclusionFace.vertexColorMultiplier[3] * \u26036, 1);
            } else {
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[0], ambientOcclusionFace.vertexColorMultiplier[0], ambientOcclusionFace.vertexColorMultiplier[0], 4);
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[1], ambientOcclusionFace.vertexColorMultiplier[1], ambientOcclusionFace.vertexColorMultiplier[1], 3);
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[2], ambientOcclusionFace.vertexColorMultiplier[2], ambientOcclusionFace.vertexColorMultiplier[2], 2);
                worldRenderer.putColorMultiplier(ambientOcclusionFace.vertexColorMultiplier[3], ambientOcclusionFace.vertexColorMultiplier[3], ambientOcclusionFace.vertexColorMultiplier[3], 1);
            }
            worldRenderer.putPosition(d, \u2603, \u2603);
        }
    }

    private void fillQuadBounds(Block block, int[] nArray, EnumFacing enumFacing, float[] fArray2, BitSet bitSet) {
        float[] fArray2;
        float \u26033;
        float f = 32.0f;
        \u2603 = 32.0f;
        \u2603 = 32.0f;
        \u2603 = -32.0f;
        \u2603 = -32.0f;
        \u2603 = -32.0f;
        for (int i = 0; i < 4; ++i) {
            \u26033 = Float.intBitsToFloat(nArray[i * 7]);
            \u2603 = Float.intBitsToFloat(nArray[i * 7 + 1]);
            \u2603 = Float.intBitsToFloat(nArray[i * 7 + 2]);
            f = Math.min(f, \u26033);
            \u2603 = Math.min(\u2603, \u2603);
            \u2603 = Math.min(\u2603, \u2603);
            \u2603 = Math.max(\u2603, \u26033);
            \u2603 = Math.max(\u2603, \u2603);
            \u2603 = Math.max(\u2603, \u2603);
        }
        if (fArray2 != null) {
            fArray2[EnumFacing.WEST.getIndex()] = f;
            fArray2[EnumFacing.EAST.getIndex()] = \u2603;
            fArray2[EnumFacing.DOWN.getIndex()] = \u2603;
            fArray2[EnumFacing.UP.getIndex()] = \u2603;
            fArray2[EnumFacing.NORTH.getIndex()] = \u2603;
            fArray2[EnumFacing.SOUTH.getIndex()] = \u2603;
            fArray2[EnumFacing.WEST.getIndex() + EnumFacing.values().length] = 1.0f - f;
            fArray2[EnumFacing.EAST.getIndex() + EnumFacing.values().length] = 1.0f - \u2603;
            fArray2[EnumFacing.DOWN.getIndex() + EnumFacing.values().length] = 1.0f - \u2603;
            fArray2[EnumFacing.UP.getIndex() + EnumFacing.values().length] = 1.0f - \u2603;
            fArray2[EnumFacing.NORTH.getIndex() + EnumFacing.values().length] = 1.0f - \u2603;
            fArray2[EnumFacing.SOUTH.getIndex() + EnumFacing.values().length] = 1.0f - \u2603;
        }
        float \u26032 = 1.0E-4f;
        \u26033 = 0.9999f;
        switch (enumFacing) {
            case DOWN: {
                bitSet.set(1, f >= 1.0E-4f || \u2603 >= 1.0E-4f || \u2603 <= 0.9999f || \u2603 <= 0.9999f);
                bitSet.set(0, (\u2603 < 1.0E-4f || block.isFullCube()) && \u2603 == \u2603);
                break;
            }
            case UP: {
                bitSet.set(1, f >= 1.0E-4f || \u2603 >= 1.0E-4f || \u2603 <= 0.9999f || \u2603 <= 0.9999f);
                bitSet.set(0, (\u2603 > 0.9999f || block.isFullCube()) && \u2603 == \u2603);
                break;
            }
            case NORTH: {
                bitSet.set(1, f >= 1.0E-4f || \u2603 >= 1.0E-4f || \u2603 <= 0.9999f || \u2603 <= 0.9999f);
                bitSet.set(0, (\u2603 < 1.0E-4f || block.isFullCube()) && \u2603 == \u2603);
                break;
            }
            case SOUTH: {
                bitSet.set(1, f >= 1.0E-4f || \u2603 >= 1.0E-4f || \u2603 <= 0.9999f || \u2603 <= 0.9999f);
                bitSet.set(0, (\u2603 > 0.9999f || block.isFullCube()) && \u2603 == \u2603);
                break;
            }
            case WEST: {
                bitSet.set(1, \u2603 >= 1.0E-4f || \u2603 >= 1.0E-4f || \u2603 <= 0.9999f || \u2603 <= 0.9999f);
                bitSet.set(0, (f < 1.0E-4f || block.isFullCube()) && f == \u2603);
                break;
            }
            case EAST: {
                bitSet.set(1, \u2603 >= 1.0E-4f || \u2603 >= 1.0E-4f || \u2603 <= 0.9999f || \u2603 <= 0.9999f);
                bitSet.set(0, (\u2603 > 0.9999f || block.isFullCube()) && f == \u2603);
            }
        }
    }

    private void renderModelStandardQuads(IBlockAccess iBlockAccess, Block block, BlockPos blockPos, EnumFacing enumFacing, int n, boolean bl, WorldRenderer worldRenderer2, List<BakedQuad> list, BitSet bitSet) {
        double d = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        Block.EnumOffsetType \u26032 = block.getOffsetType();
        if (\u26032 != Block.EnumOffsetType.NONE) {
            int n2 = blockPos.getX();
            \u2603 = blockPos.getZ();
            long \u26033 = (long)(n2 * 3129871) ^ (long)\u2603 * 116129781L;
            \u26033 = \u26033 * \u26033 * 42317861L + \u26033 * 11L;
            d += ((double)((float)(\u26033 >> 16 & 0xFL) / 15.0f) - 0.5) * 0.5;
            \u2603 += ((double)((float)(\u26033 >> 24 & 0xFL) / 15.0f) - 0.5) * 0.5;
            if (\u26032 == Block.EnumOffsetType.XYZ) {
                \u2603 += ((double)((float)(\u26033 >> 20 & 0xFL) / 15.0f) - 1.0) * 0.2;
            }
        }
        for (BakedQuad \u26034 : list) {
            WorldRenderer worldRenderer2;
            if (bl) {
                this.fillQuadBounds(block, \u26034.getVertexData(), \u26034.getFace(), null, bitSet);
                n = bitSet.get(0) ? block.getMixedBrightnessForBlock(iBlockAccess, blockPos.offset(\u26034.getFace())) : block.getMixedBrightnessForBlock(iBlockAccess, blockPos);
            }
            worldRenderer2.addVertexData(\u26034.getVertexData());
            worldRenderer2.putBrightness4(n, n, n, n);
            if (\u26034.hasTintIndex()) {
                \u2603 = block.colorMultiplier(iBlockAccess, blockPos, \u26034.getTintIndex());
                if (EntityRenderer.anaglyphEnable) {
                    \u2603 = TextureUtil.anaglyphColor(\u2603);
                }
                float f = (float)(\u2603 >> 16 & 0xFF) / 255.0f;
                \u2603 = (float)(\u2603 >> 8 & 0xFF) / 255.0f;
                \u2603 = (float)(\u2603 & 0xFF) / 255.0f;
                worldRenderer2.putColorMultiplier(f, \u2603, \u2603, 4);
                worldRenderer2.putColorMultiplier(f, \u2603, \u2603, 3);
                worldRenderer2.putColorMultiplier(f, \u2603, \u2603, 2);
                worldRenderer2.putColorMultiplier(f, \u2603, \u2603, 1);
            }
            worldRenderer2.putPosition(d, \u2603, \u2603);
        }
    }

    public void renderModelBrightnessColor(IBakedModel iBakedModel, float f5, float f2, float f3, float f4) {
        float f5;
        for (EnumFacing enumFacing : EnumFacing.values()) {
            this.renderModelBrightnessColorQuads(f5, f2, f3, f4, iBakedModel.getFaceQuads(enumFacing));
        }
        this.renderModelBrightnessColorQuads(f5, f2, f3, f4, iBakedModel.getGeneralQuads());
    }

    public void renderModelBrightness(IBakedModel iBakedModel, IBlockState iBlockState, float f, boolean bl) {
        Block block = iBlockState.getBlock();
        block.setBlockBoundsForItemRender();
        GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f);
        int \u26032 = block.getRenderColor(block.getStateForEntityRender(iBlockState));
        if (EntityRenderer.anaglyphEnable) {
            \u26032 = TextureUtil.anaglyphColor(\u26032);
        }
        float \u26033 = (float)(\u26032 >> 16 & 0xFF) / 255.0f;
        float \u26034 = (float)(\u26032 >> 8 & 0xFF) / 255.0f;
        float \u26035 = (float)(\u26032 & 0xFF) / 255.0f;
        if (!bl) {
            GlStateManager.color(f, f, f, 1.0f);
        }
        this.renderModelBrightnessColor(iBakedModel, f, \u26033, \u26034, \u26035);
    }

    private void renderModelBrightnessColorQuads(float f, float f2, float f3, float f4, List<BakedQuad> list) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        for (BakedQuad bakedQuad : list) {
            \u26032.begin(7, DefaultVertexFormats.ITEM);
            \u26032.addVertexData(bakedQuad.getVertexData());
            if (bakedQuad.hasTintIndex()) {
                \u26032.putColorRGB_F4(f2 * f, f3 * f, f4 * f);
            } else {
                \u26032.putColorRGB_F4(f, f, f);
            }
            Vec3i vec3i = bakedQuad.getFace().getDirectionVec();
            \u26032.putNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            tessellator.draw();
        }
    }

    public static enum EnumNeighborInfo {
        DOWN(new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST, EnumFacing.NORTH, EnumFacing.SOUTH}, 0.5f, false, new Orientation[0], new Orientation[0], new Orientation[0], new Orientation[0]),
        UP(new EnumFacing[]{EnumFacing.EAST, EnumFacing.WEST, EnumFacing.NORTH, EnumFacing.SOUTH}, 1.0f, false, new Orientation[0], new Orientation[0], new Orientation[0], new Orientation[0]),
        NORTH(new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN, EnumFacing.EAST, EnumFacing.WEST}, 0.8f, true, new Orientation[]{Orientation.UP, Orientation.FLIP_WEST, Orientation.UP, Orientation.WEST, Orientation.FLIP_UP, Orientation.WEST, Orientation.FLIP_UP, Orientation.FLIP_WEST}, new Orientation[]{Orientation.UP, Orientation.FLIP_EAST, Orientation.UP, Orientation.EAST, Orientation.FLIP_UP, Orientation.EAST, Orientation.FLIP_UP, Orientation.FLIP_EAST}, new Orientation[]{Orientation.DOWN, Orientation.FLIP_EAST, Orientation.DOWN, Orientation.EAST, Orientation.FLIP_DOWN, Orientation.EAST, Orientation.FLIP_DOWN, Orientation.FLIP_EAST}, new Orientation[]{Orientation.DOWN, Orientation.FLIP_WEST, Orientation.DOWN, Orientation.WEST, Orientation.FLIP_DOWN, Orientation.WEST, Orientation.FLIP_DOWN, Orientation.FLIP_WEST}),
        SOUTH(new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST, EnumFacing.DOWN, EnumFacing.UP}, 0.8f, true, new Orientation[]{Orientation.UP, Orientation.FLIP_WEST, Orientation.FLIP_UP, Orientation.FLIP_WEST, Orientation.FLIP_UP, Orientation.WEST, Orientation.UP, Orientation.WEST}, new Orientation[]{Orientation.DOWN, Orientation.FLIP_WEST, Orientation.FLIP_DOWN, Orientation.FLIP_WEST, Orientation.FLIP_DOWN, Orientation.WEST, Orientation.DOWN, Orientation.WEST}, new Orientation[]{Orientation.DOWN, Orientation.FLIP_EAST, Orientation.FLIP_DOWN, Orientation.FLIP_EAST, Orientation.FLIP_DOWN, Orientation.EAST, Orientation.DOWN, Orientation.EAST}, new Orientation[]{Orientation.UP, Orientation.FLIP_EAST, Orientation.FLIP_UP, Orientation.FLIP_EAST, Orientation.FLIP_UP, Orientation.EAST, Orientation.UP, Orientation.EAST}),
        WEST(new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH}, 0.6f, true, new Orientation[]{Orientation.UP, Orientation.SOUTH, Orientation.UP, Orientation.FLIP_SOUTH, Orientation.FLIP_UP, Orientation.FLIP_SOUTH, Orientation.FLIP_UP, Orientation.SOUTH}, new Orientation[]{Orientation.UP, Orientation.NORTH, Orientation.UP, Orientation.FLIP_NORTH, Orientation.FLIP_UP, Orientation.FLIP_NORTH, Orientation.FLIP_UP, Orientation.NORTH}, new Orientation[]{Orientation.DOWN, Orientation.NORTH, Orientation.DOWN, Orientation.FLIP_NORTH, Orientation.FLIP_DOWN, Orientation.FLIP_NORTH, Orientation.FLIP_DOWN, Orientation.NORTH}, new Orientation[]{Orientation.DOWN, Orientation.SOUTH, Orientation.DOWN, Orientation.FLIP_SOUTH, Orientation.FLIP_DOWN, Orientation.FLIP_SOUTH, Orientation.FLIP_DOWN, Orientation.SOUTH}),
        EAST(new EnumFacing[]{EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH}, 0.6f, true, new Orientation[]{Orientation.FLIP_DOWN, Orientation.SOUTH, Orientation.FLIP_DOWN, Orientation.FLIP_SOUTH, Orientation.DOWN, Orientation.FLIP_SOUTH, Orientation.DOWN, Orientation.SOUTH}, new Orientation[]{Orientation.FLIP_DOWN, Orientation.NORTH, Orientation.FLIP_DOWN, Orientation.FLIP_NORTH, Orientation.DOWN, Orientation.FLIP_NORTH, Orientation.DOWN, Orientation.NORTH}, new Orientation[]{Orientation.FLIP_UP, Orientation.NORTH, Orientation.FLIP_UP, Orientation.FLIP_NORTH, Orientation.UP, Orientation.FLIP_NORTH, Orientation.UP, Orientation.NORTH}, new Orientation[]{Orientation.FLIP_UP, Orientation.SOUTH, Orientation.FLIP_UP, Orientation.FLIP_SOUTH, Orientation.UP, Orientation.FLIP_SOUTH, Orientation.UP, Orientation.SOUTH});

        protected final EnumFacing[] field_178276_g;
        protected final float field_178288_h;
        protected final boolean field_178289_i;
        protected final Orientation[] field_178286_j;
        protected final Orientation[] field_178287_k;
        protected final Orientation[] field_178284_l;
        protected final Orientation[] field_178285_m;
        private static final EnumNeighborInfo[] VALUES;

        private EnumNeighborInfo(EnumFacing[] enumFacingArray, float f, boolean bl, Orientation[] orientationArray, Orientation[] orientationArray2, Orientation[] orientationArray3, Orientation[] orientationArray4) {
            this.field_178276_g = enumFacingArray;
            this.field_178288_h = f;
            this.field_178289_i = bl;
            this.field_178286_j = orientationArray;
            this.field_178287_k = orientationArray2;
            this.field_178284_l = orientationArray3;
            this.field_178285_m = orientationArray4;
        }

        public static EnumNeighborInfo getNeighbourInfo(EnumFacing enumFacing) {
            return VALUES[enumFacing.getIndex()];
        }

        static {
            VALUES = new EnumNeighborInfo[6];
            EnumNeighborInfo.VALUES[EnumFacing.DOWN.getIndex()] = DOWN;
            EnumNeighborInfo.VALUES[EnumFacing.UP.getIndex()] = UP;
            EnumNeighborInfo.VALUES[EnumFacing.NORTH.getIndex()] = NORTH;
            EnumNeighborInfo.VALUES[EnumFacing.SOUTH.getIndex()] = SOUTH;
            EnumNeighborInfo.VALUES[EnumFacing.WEST.getIndex()] = WEST;
            EnumNeighborInfo.VALUES[EnumFacing.EAST.getIndex()] = EAST;
        }
    }

    public static enum Orientation {
        DOWN(EnumFacing.DOWN, false),
        UP(EnumFacing.UP, false),
        NORTH(EnumFacing.NORTH, false),
        SOUTH(EnumFacing.SOUTH, false),
        WEST(EnumFacing.WEST, false),
        EAST(EnumFacing.EAST, false),
        FLIP_DOWN(EnumFacing.DOWN, true),
        FLIP_UP(EnumFacing.UP, true),
        FLIP_NORTH(EnumFacing.NORTH, true),
        FLIP_SOUTH(EnumFacing.SOUTH, true),
        FLIP_WEST(EnumFacing.WEST, true),
        FLIP_EAST(EnumFacing.EAST, true);

        protected final int field_178229_m;

        private Orientation(EnumFacing enumFacing, boolean bl) {
            this.field_178229_m = enumFacing.getIndex() + (bl ? EnumFacing.values().length : 0);
        }
    }

    class AmbientOcclusionFace {
        private final float[] vertexColorMultiplier = new float[4];
        private final int[] vertexBrightness = new int[4];

        public void updateVertexBrightness(IBlockAccess iBlockAccess, Block block, BlockPos blockPos, EnumFacing enumFacing, float[] fArray, BitSet bitSet) {
            int \u260319;
            int \u260318;
            int \u260317;
            BlockPos \u260316;
            int \u260315;
            BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(enumFacing) : blockPos;
            EnumNeighborInfo \u26032 = EnumNeighborInfo.getNeighbourInfo(enumFacing);
            \u2603 = blockPos2.offset(\u26032.field_178276_g[0]);
            \u2603 = blockPos2.offset(\u26032.field_178276_g[1]);
            \u2603 = blockPos2.offset(\u26032.field_178276_g[2]);
            \u2603 = blockPos2.offset(\u26032.field_178276_g[3]);
            int \u26033 = block.getMixedBrightnessForBlock(iBlockAccess, \u2603);
            int \u26034 = block.getMixedBrightnessForBlock(iBlockAccess, \u2603);
            int \u26035 = block.getMixedBrightnessForBlock(iBlockAccess, \u2603);
            int \u26036 = block.getMixedBrightnessForBlock(iBlockAccess, \u2603);
            float \u26037 = iBlockAccess.getBlockState(\u2603).getBlock().getAmbientOcclusionLightValue();
            float \u26038 = iBlockAccess.getBlockState(\u2603).getBlock().getAmbientOcclusionLightValue();
            float \u26039 = iBlockAccess.getBlockState(\u2603).getBlock().getAmbientOcclusionLightValue();
            float \u260310 = iBlockAccess.getBlockState(\u2603).getBlock().getAmbientOcclusionLightValue();
            boolean \u260311 = iBlockAccess.getBlockState(\u2603.offset(enumFacing)).getBlock().isTranslucent();
            boolean \u260312 = iBlockAccess.getBlockState(\u2603.offset(enumFacing)).getBlock().isTranslucent();
            boolean \u260313 = iBlockAccess.getBlockState(\u2603.offset(enumFacing)).getBlock().isTranslucent();
            boolean \u260314 = iBlockAccess.getBlockState(\u2603.offset(enumFacing)).getBlock().isTranslucent();
            if (\u260313 || \u260311) {
                \u260316 = \u2603.offset(\u26032.field_178276_g[2]);
                float f = iBlockAccess.getBlockState(\u260316).getBlock().getAmbientOcclusionLightValue();
                \u260315 = block.getMixedBrightnessForBlock(iBlockAccess, \u260316);
            } else {
                f = \u26037;
                \u260315 = \u26033;
            }
            if (\u260314 || \u260311) {
                \u260316 = \u2603.offset(\u26032.field_178276_g[3]);
                f = iBlockAccess.getBlockState(\u260316).getBlock().getAmbientOcclusionLightValue();
                \u260317 = block.getMixedBrightnessForBlock(iBlockAccess, \u260316);
            } else {
                f = \u26037;
                \u260317 = \u26033;
            }
            if (\u260313 || \u260312) {
                \u260316 = \u2603.offset(\u26032.field_178276_g[2]);
                \u2603 = iBlockAccess.getBlockState(\u260316).getBlock().getAmbientOcclusionLightValue();
                \u260318 = block.getMixedBrightnessForBlock(iBlockAccess, \u260316);
            } else {
                \u2603 = \u26038;
                \u260318 = \u26034;
            }
            if (\u260314 || \u260312) {
                \u260316 = \u2603.offset(\u26032.field_178276_g[3]);
                \u2603 = iBlockAccess.getBlockState(\u260316).getBlock().getAmbientOcclusionLightValue();
                \u260319 = block.getMixedBrightnessForBlock(iBlockAccess, \u260316);
            } else {
                \u2603 = \u26038;
                \u260319 = \u26034;
            }
            int n = block.getMixedBrightnessForBlock(iBlockAccess, blockPos);
            if (bitSet.get(0) || !iBlockAccess.getBlockState(blockPos.offset(enumFacing)).getBlock().isOpaqueCube()) {
                n = block.getMixedBrightnessForBlock(iBlockAccess, blockPos.offset(enumFacing));
            }
            float \u260320 = bitSet.get(0) ? iBlockAccess.getBlockState(blockPos2).getBlock().getAmbientOcclusionLightValue() : iBlockAccess.getBlockState(blockPos).getBlock().getAmbientOcclusionLightValue();
            VertexTranslations \u260321 = VertexTranslations.getVertexTranslations(enumFacing);
            if (!bitSet.get(1) || !\u26032.field_178289_i) {
                float f = (\u260310 + \u26037 + f + \u260320) * 0.25f;
                \u2603 = (\u26039 + \u26037 + f + \u260320) * 0.25f;
                \u2603 = (\u26039 + \u26038 + \u2603 + \u260320) * 0.25f;
                \u2603 = (\u260310 + \u26038 + \u2603 + \u260320) * 0.25f;
                this.vertexBrightness[((VertexTranslations)\u260321).field_178191_g] = this.getAoBrightness(\u26036, \u26033, \u260317, n);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178200_h] = this.getAoBrightness(\u26035, \u26033, \u260315, n);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178201_i] = this.getAoBrightness(\u26035, \u26034, \u260318, n);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178198_j] = this.getAoBrightness(\u26036, \u26034, \u260319, n);
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178191_g] = f;
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178200_h] = \u2603;
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178201_i] = \u2603;
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178198_j] = \u2603;
            } else {
                float f;
                \u2603 = (\u260310 + \u26037 + f + \u260320) * 0.25f;
                \u2603 = (\u26039 + \u26037 + f + \u260320) * 0.25f;
                \u2603 = (\u26039 + \u26038 + \u2603 + \u260320) * 0.25f;
                \u2603 = (\u260310 + \u26038 + \u2603 + \u260320) * 0.25f;
                \u2603 = fArray[\u26032.field_178286_j[0].field_178229_m] * fArray[\u26032.field_178286_j[1].field_178229_m];
                \u2603 = fArray[\u26032.field_178286_j[2].field_178229_m] * fArray[\u26032.field_178286_j[3].field_178229_m];
                \u2603 = fArray[\u26032.field_178286_j[4].field_178229_m] * fArray[\u26032.field_178286_j[5].field_178229_m];
                \u2603 = fArray[\u26032.field_178286_j[6].field_178229_m] * fArray[\u26032.field_178286_j[7].field_178229_m];
                \u2603 = fArray[\u26032.field_178287_k[0].field_178229_m] * fArray[\u26032.field_178287_k[1].field_178229_m];
                \u2603 = fArray[\u26032.field_178287_k[2].field_178229_m] * fArray[\u26032.field_178287_k[3].field_178229_m];
                \u2603 = fArray[\u26032.field_178287_k[4].field_178229_m] * fArray[\u26032.field_178287_k[5].field_178229_m];
                \u2603 = fArray[\u26032.field_178287_k[6].field_178229_m] * fArray[\u26032.field_178287_k[7].field_178229_m];
                \u2603 = fArray[\u26032.field_178284_l[0].field_178229_m] * fArray[\u26032.field_178284_l[1].field_178229_m];
                \u2603 = fArray[\u26032.field_178284_l[2].field_178229_m] * fArray[\u26032.field_178284_l[3].field_178229_m];
                \u2603 = fArray[\u26032.field_178284_l[4].field_178229_m] * fArray[\u26032.field_178284_l[5].field_178229_m];
                \u2603 = fArray[\u26032.field_178284_l[6].field_178229_m] * fArray[\u26032.field_178284_l[7].field_178229_m];
                \u2603 = fArray[\u26032.field_178285_m[0].field_178229_m] * fArray[\u26032.field_178285_m[1].field_178229_m];
                \u2603 = fArray[\u26032.field_178285_m[2].field_178229_m] * fArray[\u26032.field_178285_m[3].field_178229_m];
                \u2603 = fArray[\u26032.field_178285_m[4].field_178229_m] * fArray[\u26032.field_178285_m[5].field_178229_m];
                \u2603 = fArray[\u26032.field_178285_m[6].field_178229_m] * fArray[\u26032.field_178285_m[7].field_178229_m];
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178191_g] = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178200_h] = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178201_i] = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
                this.vertexColorMultiplier[((VertexTranslations)\u260321).field_178198_j] = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
                int \u260322 = this.getAoBrightness(\u26036, \u26033, \u260317, n);
                int \u260323 = this.getAoBrightness(\u26035, \u26033, \u260315, n);
                int \u260324 = this.getAoBrightness(\u26035, \u26034, \u260318, n);
                int \u260325 = this.getAoBrightness(\u26036, \u26034, \u260319, n);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178191_g] = this.getVertexBrightness(\u260322, \u260323, \u260324, \u260325, \u2603, \u2603, \u2603, \u2603);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178200_h] = this.getVertexBrightness(\u260322, \u260323, \u260324, \u260325, \u2603, \u2603, \u2603, \u2603);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178201_i] = this.getVertexBrightness(\u260322, \u260323, \u260324, \u260325, \u2603, \u2603, \u2603, \u2603);
                this.vertexBrightness[((VertexTranslations)\u260321).field_178198_j] = this.getVertexBrightness(\u260322, \u260323, \u260324, \u260325, \u2603, \u2603, \u2603, \u2603);
            }
        }

        private int getAoBrightness(int n, int n2, int n3, int n4) {
            if (n == 0) {
                n = n4;
            }
            if (n2 == 0) {
                n2 = n4;
            }
            if (n3 == 0) {
                n3 = n4;
            }
            return n + n2 + n3 + n4 >> 2 & 0xFF00FF;
        }

        private int getVertexBrightness(int n, int n2, int n3, int n4, float f, float f2, float f3, float f4) {
            int n5 = (int)((float)(n >> 16 & 0xFF) * f + (float)(n2 >> 16 & 0xFF) * f2 + (float)(n3 >> 16 & 0xFF) * f3 + (float)(n4 >> 16 & 0xFF) * f4) & 0xFF;
            \u2603 = (int)((float)(n & 0xFF) * f + (float)(n2 & 0xFF) * f2 + (float)(n3 & 0xFF) * f3 + (float)(n4 & 0xFF) * f4) & 0xFF;
            return n5 << 16 | \u2603;
        }
    }

    static enum VertexTranslations {
        DOWN(0, 1, 2, 3),
        UP(2, 3, 0, 1),
        NORTH(3, 0, 1, 2),
        SOUTH(0, 1, 2, 3),
        WEST(3, 0, 1, 2),
        EAST(1, 2, 3, 0);

        private final int field_178191_g;
        private final int field_178200_h;
        private final int field_178201_i;
        private final int field_178198_j;
        private static final VertexTranslations[] VALUES;

        private VertexTranslations(int n2, int n3, int n4, int n5) {
            this.field_178191_g = n2;
            this.field_178200_h = n3;
            this.field_178201_i = n4;
            this.field_178198_j = n5;
        }

        public static VertexTranslations getVertexTranslations(EnumFacing enumFacing) {
            return VALUES[enumFacing.getIndex()];
        }

        static {
            VALUES = new VertexTranslations[6];
            VertexTranslations.VALUES[EnumFacing.DOWN.getIndex()] = DOWN;
            VertexTranslations.VALUES[EnumFacing.UP.getIndex()] = UP;
            VertexTranslations.VALUES[EnumFacing.NORTH.getIndex()] = NORTH;
            VertexTranslations.VALUES[EnumFacing.SOUTH.getIndex()] = SOUTH;
            VertexTranslations.VALUES[EnumFacing.WEST.getIndex()] = WEST;
            VertexTranslations.VALUES[EnumFacing.EAST.getIndex()] = EAST;
        }
    }
}

