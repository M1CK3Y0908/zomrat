/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockFluidRenderer;
import net.minecraft.client.renderer.BlockModelRenderer;
import net.minecraft.client.renderer.BlockModelShapes;
import net.minecraft.client.renderer.ChestRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.WeightedBakedModel;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.WorldType;

public class BlockRendererDispatcher
implements IResourceManagerReloadListener {
    private BlockModelShapes blockModelShapes;
    private final GameSettings gameSettings;
    private final BlockModelRenderer blockModelRenderer = new BlockModelRenderer();
    private final ChestRenderer chestRenderer = new ChestRenderer();
    private final BlockFluidRenderer fluidRenderer = new BlockFluidRenderer();

    public BlockRendererDispatcher(BlockModelShapes blockModelShapes, GameSettings gameSettings) {
        this.blockModelShapes = blockModelShapes;
        this.gameSettings = gameSettings;
    }

    public BlockModelShapes getBlockModelShapes() {
        return this.blockModelShapes;
    }

    public void renderBlockDamage(IBlockState \u260332, BlockPos blockPos, TextureAtlasSprite textureAtlasSprite, IBlockAccess iBlockAccess) {
        Block block = \u260332.getBlock();
        int \u26032 = block.getRenderType();
        if (\u26032 != 3) {
            return;
        }
        IBlockState \u260332 = block.getActualState(\u260332, iBlockAccess, blockPos);
        IBakedModel iBakedModel = this.blockModelShapes.getModelForState(\u260332);
        \u2603 = new SimpleBakedModel.Builder(iBakedModel, textureAtlasSprite).makeBakedModel();
        this.blockModelRenderer.renderModel(iBlockAccess, \u2603, \u260332, blockPos, Tessellator.getInstance().getWorldRenderer());
    }

    public boolean renderBlock(IBlockState iBlockState, BlockPos blockPos, IBlockAccess iBlockAccess2, WorldRenderer worldRenderer) {
        try {
            int n = iBlockState.getBlock().getRenderType();
            if (n == -1) {
                return false;
            }
            switch (n) {
                case 3: {
                    IBakedModel iBakedModel = this.getModelFromBlockState(iBlockState, iBlockAccess2, blockPos);
                    return this.blockModelRenderer.renderModel(iBlockAccess2, iBakedModel, iBlockState, blockPos, worldRenderer);
                }
                case 2: {
                    return false;
                }
                case 1: {
                    IBlockAccess iBlockAccess2;
                    return this.fluidRenderer.renderFluid(iBlockAccess2, iBlockState, blockPos, worldRenderer);
                }
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Tesselating block in world");
            CrashReportCategory \u26032 = crashReport.makeCategory("Block being tesselated");
            CrashReportCategory.addBlockInfo(\u26032, blockPos, iBlockState.getBlock(), iBlockState.getBlock().getMetaFromState(iBlockState));
            throw new ReportedException(crashReport);
        }
        return false;
    }

    public BlockModelRenderer getBlockModelRenderer() {
        return this.blockModelRenderer;
    }

    private IBakedModel getBakedModel(IBlockState iBlockState, BlockPos blockPos) {
        IBakedModel iBakedModel = this.blockModelShapes.getModelForState(iBlockState);
        if (blockPos != null && this.gameSettings.allowBlockAlternatives && iBakedModel instanceof WeightedBakedModel) {
            iBakedModel = ((WeightedBakedModel)iBakedModel).getAlternativeModel(MathHelper.getPositionRandom(blockPos));
        }
        return iBakedModel;
    }

    public IBakedModel getModelFromBlockState(IBlockState iBlockState2, IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState2;
        Block block = iBlockState2.getBlock();
        if (iBlockAccess.getWorldType() != WorldType.DEBUG_WORLD) {
            try {
                iBlockState2 = block.getActualState(iBlockState2, iBlockAccess, blockPos);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        IBakedModel \u26032 = this.blockModelShapes.getModelForState(iBlockState2);
        if (blockPos != null && this.gameSettings.allowBlockAlternatives && \u26032 instanceof WeightedBakedModel) {
            \u26032 = ((WeightedBakedModel)\u26032).getAlternativeModel(MathHelper.getPositionRandom(blockPos));
        }
        return \u26032;
    }

    public void renderBlockBrightness(IBlockState iBlockState2, float f) {
        int n = iBlockState2.getBlock().getRenderType();
        if (n == -1) {
            return;
        }
        switch (n) {
            case 3: {
                IBakedModel iBakedModel = this.getBakedModel(iBlockState2, null);
                this.blockModelRenderer.renderModelBrightness(iBakedModel, iBlockState2, f, true);
                break;
            }
            case 2: {
                IBlockState iBlockState2;
                this.chestRenderer.renderChestBrightness(iBlockState2.getBlock(), f);
                break;
            }
        }
    }

    public boolean isRenderTypeChest(Block block, int n) {
        if (block == null) {
            return false;
        }
        \u2603 = block.getRenderType();
        if (\u2603 == 3) {
            return false;
        }
        return \u2603 == 2;
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        this.fluidRenderer.initAtlasSprites();
    }
}

