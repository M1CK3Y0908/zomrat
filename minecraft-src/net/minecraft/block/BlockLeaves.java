/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public abstract class BlockLeaves
extends BlockLeavesBase {
    public static final PropertyBool DECAYABLE = PropertyBool.create("decayable");
    public static final PropertyBool CHECK_DECAY = PropertyBool.create("check_decay");
    int[] surroundings;
    protected int iconIndex;
    protected boolean isTransparent;

    public BlockLeaves() {
        super(Material.leaves, false);
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setHardness(0.2f);
        this.setLightOpacity(1);
        this.setStepSound(soundTypeGrass);
    }

    @Override
    public int getBlockColor() {
        return ColorizerFoliage.getFoliageColor(0.5, 1.0);
    }

    @Override
    public int getRenderColor(IBlockState iBlockState) {
        return ColorizerFoliage.getFoliageColorBasic();
    }

    @Override
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        return BiomeColorHelper.getFoliageColorAtPos(iBlockAccess, blockPos);
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        int n = 1;
        \u2603 = n + 1;
        \u2603 = blockPos.getX();
        if (world.isAreaLoaded(new BlockPos(\u2603 - \u2603, (\u2603 = blockPos.getY()) - \u2603, (\u2603 = blockPos.getZ()) - \u2603), new BlockPos(\u2603 + \u2603, \u2603 + \u2603, \u2603 + \u2603))) {
            for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                    for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                        BlockPos blockPos2 = blockPos.add(\u2603, \u2603, \u2603);
                        IBlockState \u26032 = world.getBlockState(blockPos2);
                        if (\u26032.getBlock().getMaterial() != Material.leaves || \u26032.getValue(CHECK_DECAY).booleanValue()) continue;
                        world.setBlockState(blockPos2, \u26032.withProperty(CHECK_DECAY, true), 4);
                    }
                }
            }
        }
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (world.isRemote) {
            return;
        }
        if (iBlockState.getValue(CHECK_DECAY).booleanValue() && iBlockState.getValue(DECAYABLE).booleanValue()) {
            int n;
            int n2 = 4;
            \u2603 = n2 + 1;
            \u2603 = blockPos.getX();
            \u2603 = blockPos.getY();
            \u2603 = blockPos.getZ();
            \u2603 = 32;
            \u2603 = \u2603 * \u2603;
            \u2603 = \u2603 / 2;
            if (this.surroundings == null) {
                this.surroundings = new int[\u2603 * \u2603 * \u2603];
            }
            if (world.isAreaLoaded(new BlockPos(\u2603 - \u2603, \u2603 - \u2603, \u2603 - \u2603), new BlockPos(\u2603 + \u2603, \u2603 + \u2603, \u2603 + \u2603))) {
                int n3;
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                for (n3 = -n2; n3 <= n2; ++n3) {
                    for (\u2603 = -n2; \u2603 <= n2; ++\u2603) {
                        for (\u2603 = -n2; \u2603 <= n2; ++\u2603) {
                            Block block = world.getBlockState(mutableBlockPos.set(\u2603 + n3, \u2603 + \u2603, \u2603 + \u2603)).getBlock();
                            this.surroundings[(n3 + \u2603) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603)] = block == Blocks.log || block == Blocks.log2 ? 0 : (block.getMaterial() == Material.leaves ? -2 : -1);
                        }
                    }
                }
                for (n3 = 1; n3 <= 4; ++n3) {
                    for (\u2603 = -n2; \u2603 <= n2; ++\u2603) {
                        for (\u2603 = -n2; \u2603 <= n2; ++\u2603) {
                            for (\u2603 = -n2; \u2603 <= n2; ++\u2603) {
                                if (this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603)] != n3 - 1) continue;
                                if (this.surroundings[(\u2603 + \u2603 - 1) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603)] == -2) {
                                    this.surroundings[(\u2603 + \u2603 - 1) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603)] = n3;
                                }
                                if (this.surroundings[(\u2603 + \u2603 + 1) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603)] == -2) {
                                    this.surroundings[(\u2603 + \u2603 + 1) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603)] = n3;
                                }
                                if (this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 - 1) * \u2603 + (\u2603 + \u2603)] == -2) {
                                    this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 - 1) * \u2603 + (\u2603 + \u2603)] = n3;
                                }
                                if (this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 + 1) * \u2603 + (\u2603 + \u2603)] == -2) {
                                    this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 + 1) * \u2603 + (\u2603 + \u2603)] = n3;
                                }
                                if (this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 - 1)] == -2) {
                                    this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 - 1)] = n3;
                                }
                                if (this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 + 1)] != -2) continue;
                                this.surroundings[(\u2603 + \u2603) * \u2603 + (\u2603 + \u2603) * \u2603 + (\u2603 + \u2603 + 1)] = n3;
                            }
                        }
                    }
                }
            }
            if ((n = this.surroundings[\u2603 * \u2603 + \u2603 * \u2603 + \u2603]) >= 0) {
                world.setBlockState(blockPos, iBlockState.withProperty(CHECK_DECAY, false), 4);
            } else {
                this.destroy(world, blockPos);
            }
        }
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (world.isRainingAt(blockPos.up()) && !World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && random.nextInt(15) == 1) {
            double d = (float)blockPos.getX() + random.nextFloat();
            \u2603 = (double)blockPos.getY() - 0.05;
            \u2603 = (float)blockPos.getZ() + random.nextFloat();
            world.spawnParticle(EnumParticleTypes.DRIP_WATER, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
        }
    }

    private void destroy(World world, BlockPos blockPos) {
        this.dropBlockAsItem(world, blockPos, world.getBlockState(blockPos), 0);
        world.setBlockToAir(blockPos);
    }

    @Override
    public int quantityDropped(Random random) {
        return random.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Item.getItemFromBlock(Blocks.sapling);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        if (!world.isRemote) {
            n2 = this.getSaplingDropChance(iBlockState);
            if (n > 0 && (n2 -= 2 << n) < 10) {
                n2 = 10;
            }
            if (world.rand.nextInt(n2) == 0) {
                Item item = this.getItemDropped(iBlockState, world.rand, n);
                BlockLeaves.spawnAsEntity(world, blockPos, new ItemStack(item, 1, this.damageDropped(iBlockState)));
            }
            int n2 = 200;
            if (n > 0 && (n2 -= 10 << n) < 40) {
                n2 = 40;
            }
            this.dropApple(world, blockPos, iBlockState, n2);
        }
    }

    protected void dropApple(World world, BlockPos blockPos, IBlockState iBlockState, int n) {
    }

    protected int getSaplingDropChance(IBlockState iBlockState) {
        return 20;
    }

    @Override
    public boolean isOpaqueCube() {
        return !this.fancyGraphics;
    }

    public void setGraphicsLevel(boolean bl) {
        this.isTransparent = bl;
        this.fancyGraphics = bl;
        this.iconIndex = bl ? 0 : 1;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return this.isTransparent ? EnumWorldBlockLayer.CUTOUT_MIPPED : EnumWorldBlockLayer.SOLID;
    }

    @Override
    public boolean isVisuallyOpaque() {
        return false;
    }

    public abstract BlockPlanks.EnumType getWoodType(int var1);
}

