/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public class BlockDoublePlant
extends BlockBush
implements IGrowable {
    public static final PropertyEnum<EnumPlantType> VARIANT = PropertyEnum.create("variant", EnumPlantType.class);
    public static final PropertyEnum<EnumBlockHalf> HALF = PropertyEnum.create("half", EnumBlockHalf.class);
    public static final PropertyEnum<EnumFacing> FACING = BlockDirectional.FACING;

    public BlockDoublePlant() {
        super(Material.vine);
        this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, EnumPlantType.SUNFLOWER).withProperty(HALF, EnumBlockHalf.LOWER).withProperty(FACING, EnumFacing.NORTH));
        this.setHardness(0.0f);
        this.setStepSound(soundTypeGrass);
        this.setUnlocalizedName("doublePlant");
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

    public EnumPlantType getVariant(IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        if (iBlockState.getBlock() == this) {
            iBlockState = this.getActualState(iBlockState, iBlockAccess, blockPos);
            return iBlockState.getValue(VARIANT);
        }
        return EnumPlantType.FERN;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return super.canPlaceBlockAt(world, blockPos) && world.isAirBlock(blockPos.up());
    }

    @Override
    public boolean isReplaceable(World world, BlockPos blockPos) {
        IBlockState iBlockState = world.getBlockState(blockPos);
        if (iBlockState.getBlock() == this) {
            EnumPlantType enumPlantType = this.getActualState(iBlockState, world, blockPos).getValue(VARIANT);
            return enumPlantType == EnumPlantType.FERN || enumPlantType == EnumPlantType.GRASS;
        }
        return true;
    }

    @Override
    protected void checkAndDropBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.canBlockStay(world, blockPos, iBlockState)) {
            return;
        }
        boolean bl = iBlockState.getValue(HALF) == EnumBlockHalf.UPPER;
        BlockPos \u26032 = bl ? blockPos : blockPos.up();
        BlockPos \u26033 = bl ? blockPos.down() : blockPos;
        BlockDoublePlant \u26034 = bl ? this : world.getBlockState(\u26032).getBlock();
        Block block = \u2603 = bl ? world.getBlockState(\u26033).getBlock() : this;
        if (\u26034 == this) {
            world.setBlockState(\u26032, Blocks.air.getDefaultState(), 2);
        }
        if (\u2603 == this) {
            world.setBlockState(\u26033, Blocks.air.getDefaultState(), 3);
            if (!bl) {
                this.dropBlockAsItem(world, \u26033, iBlockState, 0);
            }
        }
    }

    @Override
    public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (iBlockState.getValue(HALF) == EnumBlockHalf.UPPER) {
            return world.getBlockState(blockPos.down()).getBlock() == this;
        }
        \u2603 = world.getBlockState(blockPos.up());
        return \u2603.getBlock() == this && super.canBlockStay(world, blockPos, \u2603);
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        if (iBlockState.getValue(HALF) == EnumBlockHalf.UPPER) {
            return null;
        }
        EnumPlantType enumPlantType = iBlockState.getValue(VARIANT);
        if (enumPlantType == EnumPlantType.FERN) {
            return null;
        }
        if (enumPlantType == EnumPlantType.GRASS) {
            if (random.nextInt(8) == 0) {
                return Items.wheat_seeds;
            }
            return null;
        }
        return Item.getItemFromBlock(this);
    }

    @Override
    public int damageDropped(IBlockState iBlockState) {
        if (iBlockState.getValue(HALF) == EnumBlockHalf.UPPER || iBlockState.getValue(VARIANT) == EnumPlantType.GRASS) {
            return 0;
        }
        return iBlockState.getValue(VARIANT).getMeta();
    }

    @Override
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        EnumPlantType enumPlantType = this.getVariant(iBlockAccess, blockPos);
        if (enumPlantType == EnumPlantType.GRASS || enumPlantType == EnumPlantType.FERN) {
            return BiomeColorHelper.getGrassColorAtPos(iBlockAccess, blockPos);
        }
        return 0xFFFFFF;
    }

    public void placeAt(World world, BlockPos blockPos, EnumPlantType enumPlantType, int n) {
        world.setBlockState(blockPos, this.getDefaultState().withProperty(HALF, EnumBlockHalf.LOWER).withProperty(VARIANT, enumPlantType), n);
        world.setBlockState(blockPos.up(), this.getDefaultState().withProperty(HALF, EnumBlockHalf.UPPER), n);
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        world.setBlockState(blockPos.up(), this.getDefaultState().withProperty(HALF, EnumBlockHalf.UPPER), 2);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
        if (!world.isRemote && entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() == Items.shears && iBlockState.getValue(HALF) == EnumBlockHalf.LOWER && this.onHarvest(world, blockPos, iBlockState, entityPlayer)) {
            return;
        }
        super.harvestBlock(world, entityPlayer, blockPos, iBlockState, tileEntity);
    }

    @Override
    public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
        if (iBlockState.getValue(HALF) == EnumBlockHalf.UPPER) {
            if (world.getBlockState(blockPos.down()).getBlock() == this) {
                if (!entityPlayer.capabilities.isCreativeMode) {
                    IBlockState iBlockState2 = world.getBlockState(blockPos.down());
                    EnumPlantType \u26032 = iBlockState2.getValue(VARIANT);
                    if (\u26032 == EnumPlantType.FERN || \u26032 == EnumPlantType.GRASS) {
                        if (!world.isRemote) {
                            if (entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() == Items.shears) {
                                this.onHarvest(world, blockPos, iBlockState2, entityPlayer);
                                world.setBlockToAir(blockPos.down());
                            } else {
                                world.destroyBlock(blockPos.down(), true);
                            }
                        } else {
                            world.setBlockToAir(blockPos.down());
                        }
                    } else {
                        world.destroyBlock(blockPos.down(), true);
                    }
                } else {
                    world.setBlockToAir(blockPos.down());
                }
            }
        } else if (entityPlayer.capabilities.isCreativeMode && world.getBlockState(blockPos.up()).getBlock() == this) {
            world.setBlockState(blockPos.up(), Blocks.air.getDefaultState(), 2);
        }
        super.onBlockHarvested(world, blockPos, iBlockState, entityPlayer);
    }

    private boolean onHarvest(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
        EnumPlantType enumPlantType = iBlockState.getValue(VARIANT);
        if (enumPlantType == EnumPlantType.FERN || enumPlantType == EnumPlantType.GRASS) {
            entityPlayer.triggerAchievement(StatList.mineBlockStatArray[Block.getIdFromBlock(this)]);
            int n = (enumPlantType == EnumPlantType.GRASS ? BlockTallGrass.EnumType.GRASS : BlockTallGrass.EnumType.FERN).getMeta();
            BlockDoublePlant.spawnAsEntity(world, blockPos, new ItemStack(Blocks.tallgrass, 2, n));
            return true;
        }
        return false;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        for (EnumPlantType enumPlantType : EnumPlantType.values()) {
            list.add(new ItemStack(item, 1, enumPlantType.getMeta()));
        }
    }

    @Override
    public int getDamageValue(World world, BlockPos blockPos) {
        return this.getVariant(world, blockPos).getMeta();
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl) {
        EnumPlantType enumPlantType = this.getVariant(world, blockPos);
        return enumPlantType != EnumPlantType.GRASS && enumPlantType != EnumPlantType.FERN;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        BlockDoublePlant.spawnAsEntity(world, blockPos, new ItemStack(this, 1, this.getVariant(world, blockPos).getMeta()));
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        if ((n & 8) > 0) {
            return this.getDefaultState().withProperty(HALF, EnumBlockHalf.UPPER);
        }
        return this.getDefaultState().withProperty(HALF, EnumBlockHalf.LOWER).withProperty(VARIANT, EnumPlantType.byMetadata(n & 7));
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState2, IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState2;
        if (iBlockState2.getValue(HALF) == EnumBlockHalf.UPPER && (\u2603 = iBlockAccess.getBlockState(blockPos.down())).getBlock() == this) {
            iBlockState2 = iBlockState2.withProperty(VARIANT, \u2603.getValue(VARIANT));
        }
        return iBlockState2;
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        if (iBlockState.getValue(HALF) == EnumBlockHalf.UPPER) {
            return 8 | iBlockState.getValue(FACING).getHorizontalIndex();
        }
        return iBlockState.getValue(VARIANT).getMeta();
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, HALF, VARIANT, FACING);
    }

    @Override
    public Block.EnumOffsetType getOffsetType() {
        return Block.EnumOffsetType.XZ;
    }

    public static enum EnumBlockHalf implements IStringSerializable
    {
        UPPER,
        LOWER;


        public String toString() {
            return this.getName();
        }

        @Override
        public String getName() {
            return this == UPPER ? "upper" : "lower";
        }
    }

    public static enum EnumPlantType implements IStringSerializable
    {
        SUNFLOWER(0, "sunflower"),
        SYRINGA(1, "syringa"),
        GRASS(2, "double_grass", "grass"),
        FERN(3, "double_fern", "fern"),
        ROSE(4, "double_rose", "rose"),
        PAEONIA(5, "paeonia");

        private static final EnumPlantType[] META_LOOKUP;
        private final int meta;
        private final String name;
        private final String unlocalizedName;

        private EnumPlantType(int n2, String string2) {
            this(n2, string2, string2);
        }

        private EnumPlantType(int n2, String string2, String string3) {
            this.meta = n2;
            this.name = string2;
            this.unlocalizedName = string3;
        }

        public int getMeta() {
            return this.meta;
        }

        public String toString() {
            return this.name;
        }

        public static EnumPlantType byMetadata(int n) {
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
            META_LOOKUP = new EnumPlantType[EnumPlantType.values().length];
            EnumPlantType[] enumPlantTypeArray = EnumPlantType.values();
            int \u26032 = enumPlantTypeArray.length;
            for (int i = 0; i < \u26032; ++i) {
                EnumPlantType.META_LOOKUP[\u2603.getMeta()] = \u2603 = enumPlantTypeArray[i];
            }
        }
    }
}

