/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 */
package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.block.state.pattern.FactoryBlockPattern;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class BlockPumpkin
extends BlockDirectional {
    private BlockPattern snowmanBasePattern;
    private BlockPattern snowmanPattern;
    private BlockPattern golemBasePattern;
    private BlockPattern golemPattern;
    private static final Predicate<IBlockState> field_181085_Q = new Predicate<IBlockState>(){

        public boolean apply(IBlockState iBlockState) {
            return iBlockState != null && (iBlockState.getBlock() == Blocks.pumpkin || iBlockState.getBlock() == Blocks.lit_pumpkin);
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((IBlockState)object);
        }
    };

    protected BlockPumpkin() {
        super(Material.gourd, MapColor.adobeColor);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        super.onBlockAdded(world, blockPos, iBlockState);
        this.trySpawnGolem(world, blockPos);
    }

    public boolean canDispenserPlace(World world, BlockPos blockPos) {
        return this.getSnowmanBasePattern().match(world, blockPos) != null || this.getGolemBasePattern().match(world, blockPos) != null;
    }

    private void trySpawnGolem(World world2, BlockPos blockPos) {
        block9: {
            int n;
            World world2;
            BlockPattern.PatternHelper \u26034;
            block8: {
                int n2;
                Object \u26033;
                \u26034 = this.getSnowmanPattern().match(world2, blockPos);
                if (\u26034 == null) break block8;
                for (int i = 0; i < this.getSnowmanPattern().getThumbLength(); ++i) {
                    \u26033 = \u26034.translateOffset(0, i, 0);
                    world2.setBlockState(((BlockWorldState)\u26033).getPos(), Blocks.air.getDefaultState(), 2);
                }
                EntitySnowman \u26032 = new EntitySnowman(world2);
                \u26033 = \u26034.translateOffset(0, 2, 0).getPos();
                \u26032.setLocationAndAngles((double)((Vec3i)\u26033).getX() + 0.5, (double)((Vec3i)\u26033).getY() + 0.05, (double)((Vec3i)\u26033).getZ() + 0.5, 0.0f, 0.0f);
                world2.spawnEntityInWorld(\u26032);
                for (n2 = 0; n2 < 120; ++n2) {
                    world2.spawnParticle(EnumParticleTypes.SNOW_SHOVEL, (double)((Vec3i)\u26033).getX() + world2.rand.nextDouble(), (double)((Vec3i)\u26033).getY() + world2.rand.nextDouble() * 2.5, (double)((Vec3i)\u26033).getZ() + world2.rand.nextDouble(), 0.0, 0.0, 0.0, new int[0]);
                }
                for (n2 = 0; n2 < this.getSnowmanPattern().getThumbLength(); ++n2) {
                    BlockWorldState blockWorldState = \u26034.translateOffset(0, n2, 0);
                    world2.notifyNeighborsRespectDebug(blockWorldState.getPos(), Blocks.air);
                }
                break block9;
            }
            \u26034 = this.getGolemPattern().match(world2, blockPos);
            if (\u26034 == null) break block9;
            for (int i = 0; i < this.getGolemPattern().getPalmLength(); ++i) {
                for (\u2603 = 0; \u2603 < this.getGolemPattern().getThumbLength(); ++\u2603) {
                    world2.setBlockState(\u26034.translateOffset(i, \u2603, 0).getPos(), Blocks.air.getDefaultState(), 2);
                }
            }
            BlockPos blockPos2 = \u26034.translateOffset(1, 2, 0).getPos();
            EntityIronGolem \u26035 = new EntityIronGolem(world2);
            \u26035.setPlayerCreated(true);
            \u26035.setLocationAndAngles((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.05, (double)blockPos2.getZ() + 0.5, 0.0f, 0.0f);
            world2.spawnEntityInWorld(\u26035);
            for (n = 0; n < 120; ++n) {
                world2.spawnParticle(EnumParticleTypes.SNOWBALL, (double)blockPos2.getX() + world2.rand.nextDouble(), (double)blockPos2.getY() + world2.rand.nextDouble() * 3.9, (double)blockPos2.getZ() + world2.rand.nextDouble(), 0.0, 0.0, 0.0, new int[0]);
            }
            for (n = 0; n < this.getGolemPattern().getPalmLength(); ++n) {
                for (\u2603 = 0; \u2603 < this.getGolemPattern().getThumbLength(); ++\u2603) {
                    BlockWorldState blockWorldState = \u26034.translateOffset(n, \u2603, 0);
                    world2.notifyNeighborsRespectDebug(blockWorldState.getPos(), Blocks.air);
                }
            }
        }
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return world.getBlockState((BlockPos)blockPos).getBlock().blockMaterial.isReplaceable() && World.doesBlockHaveSolidTopSurface(world, blockPos.down());
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        return this.getDefaultState().withProperty(FACING, entityLivingBase.getHorizontalFacing().getOpposite());
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(n));
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(FACING).getHorizontalIndex();
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING);
    }

    protected BlockPattern getSnowmanBasePattern() {
        if (this.snowmanBasePattern == null) {
            this.snowmanBasePattern = FactoryBlockPattern.start().aisle(" ", "#", "#").where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.snow))).build();
        }
        return this.snowmanBasePattern;
    }

    protected BlockPattern getSnowmanPattern() {
        if (this.snowmanPattern == null) {
            this.snowmanPattern = FactoryBlockPattern.start().aisle("^", "#", "#").where('^', BlockWorldState.hasState(field_181085_Q)).where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.snow))).build();
        }
        return this.snowmanPattern;
    }

    protected BlockPattern getGolemBasePattern() {
        if (this.golemBasePattern == null) {
            this.golemBasePattern = FactoryBlockPattern.start().aisle("~ ~", "###", "~#~").where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.iron_block))).where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air))).build();
        }
        return this.golemBasePattern;
    }

    protected BlockPattern getGolemPattern() {
        if (this.golemPattern == null) {
            this.golemPattern = FactoryBlockPattern.start().aisle("~^~", "###", "~#~").where('^', BlockWorldState.hasState(field_181085_Q)).where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.iron_block))).where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air))).build();
        }
        return this.golemPattern;
    }
}

