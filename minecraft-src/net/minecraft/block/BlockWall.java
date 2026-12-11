/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockWall
extends Block {
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyEnum<EnumType> VARIANT = PropertyEnum.create("variant", EnumType.class);

    public BlockWall(Block block) {
        super(block.blockMaterial);
        this.setDefaultState(this.blockState.getBaseState().withProperty(UP, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false).withProperty(VARIANT, EnumType.NORMAL));
        this.setHardness(block.blockHardness);
        this.setResistance(block.blockResistance / 3.0f);
        this.setStepSound(block.stepSound);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public String getLocalizedName() {
        return StatCollector.translateToLocal(this.getUnlocalizedName() + "." + EnumType.NORMAL.getUnlocalizedName() + ".name");
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        boolean bl = this.canConnectTo(iBlockAccess, blockPos.north());
        \u2603 = this.canConnectTo(iBlockAccess, blockPos.south());
        \u2603 = this.canConnectTo(iBlockAccess, blockPos.west());
        \u2603 = this.canConnectTo(iBlockAccess, blockPos.east());
        float \u26032 = 0.25f;
        float \u26033 = 0.75f;
        float \u26034 = 0.25f;
        float \u26035 = 0.75f;
        float \u26036 = 1.0f;
        if (bl) {
            \u26034 = 0.0f;
        }
        if (\u2603) {
            \u26035 = 1.0f;
        }
        if (\u2603) {
            \u26032 = 0.0f;
        }
        if (\u2603) {
            \u26033 = 1.0f;
        }
        if (bl && \u2603 && !\u2603 && !\u2603) {
            \u26036 = 0.8125f;
            \u26032 = 0.3125f;
            \u26033 = 0.6875f;
        } else if (!bl && !\u2603 && \u2603 && \u2603) {
            \u26036 = 0.8125f;
            \u26034 = 0.3125f;
            \u26035 = 0.6875f;
        }
        this.setBlockBounds(\u26032, 0.0f, \u26034, \u26033, \u26036, \u26035);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        this.maxY = 1.5;
        return super.getCollisionBoundingBox(world, blockPos, iBlockState);
    }

    public boolean canConnectTo(IBlockAccess iBlockAccess, BlockPos blockPos) {
        Block block = iBlockAccess.getBlockState(blockPos).getBlock();
        if (block == Blocks.barrier) {
            return false;
        }
        if (block == this || block instanceof BlockFenceGate) {
            return true;
        }
        if (block.blockMaterial.isOpaque() && block.isFullCube()) {
            return block.blockMaterial != Material.gourd;
        }
        return false;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        for (EnumType enumType : EnumType.values()) {
            list.add(new ItemStack(item, 1, enumType.getMetadata()));
        }
    }

    @Override
    public int damageDropped(IBlockState iBlockState) {
        return iBlockState.getValue(VARIANT).getMetadata();
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        if (enumFacing == EnumFacing.DOWN) {
            return super.shouldSideBeRendered(iBlockAccess, blockPos, enumFacing);
        }
        return true;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(VARIANT, EnumType.byMetadata(n));
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(VARIANT).getMetadata();
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
        return iBlockState.withProperty(UP, !iBlockAccess.isAirBlock(blockPos.up())).withProperty(NORTH, this.canConnectTo(iBlockAccess, blockPos.north())).withProperty(EAST, this.canConnectTo(iBlockAccess, blockPos.east())).withProperty(SOUTH, this.canConnectTo(iBlockAccess, blockPos.south())).withProperty(WEST, this.canConnectTo(iBlockAccess, blockPos.west()));
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, UP, NORTH, EAST, WEST, SOUTH, VARIANT);
    }

    public static enum EnumType implements IStringSerializable
    {
        NORMAL(0, "cobblestone", "normal"),
        MOSSY(1, "mossy_cobblestone", "mossy");

        private static final EnumType[] META_LOOKUP;
        private final int meta;
        private final String name;
        private String unlocalizedName;

        private EnumType(int n2, String string2, String string3) {
            this.meta = n2;
            this.name = string2;
            this.unlocalizedName = string3;
        }

        public int getMetadata() {
            return this.meta;
        }

        public String toString() {
            return this.name;
        }

        public static EnumType byMetadata(int n) {
            if (n < 0 || n >= META_LOOKUP.length) {
                n = 0;
            }
            return META_LOOKUP[n];
        }

        @Override
        public String getName() {
            return this.name;
        }

        public String getUnlocalizedName() {
            return this.unlocalizedName;
        }

        static {
            META_LOOKUP = new EnumType[EnumType.values().length];
            EnumType[] enumTypeArray = EnumType.values();
            int \u26032 = enumTypeArray.length;
            for (int i = 0; i < \u26032; ++i) {
                EnumType.META_LOOKUP[\u2603.getMetadata()] = \u2603 = enumTypeArray[i];
            }
        }
    }
}

