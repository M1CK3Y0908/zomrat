/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.init;

import com.mojang.authlib.GameProfile;
import java.io.PrintStream;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.LoggingPrintStream;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    private static final PrintStream SYSOUT = System.out;
    private static boolean alreadyRegistered = false;
    private static final Logger LOGGER = LogManager.getLogger();

    public static boolean isRegistered() {
        return alreadyRegistered;
    }

    static void registerDispenserBehaviors() {
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.arrow, new BehaviorProjectileDispense(){

            @Override
            protected IProjectile getProjectileEntity(World world, IPosition iPosition) {
                EntityArrow entityArrow = new EntityArrow(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                entityArrow.canBePickedUp = 1;
                return entityArrow;
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.egg, new BehaviorProjectileDispense(){

            @Override
            protected IProjectile getProjectileEntity(World world, IPosition iPosition) {
                return new EntityEgg(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.snowball, new BehaviorProjectileDispense(){

            @Override
            protected IProjectile getProjectileEntity(World world, IPosition iPosition) {
                return new EntitySnowball(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.experience_bottle, new BehaviorProjectileDispense(){

            @Override
            protected IProjectile getProjectileEntity(World world, IPosition iPosition) {
                return new EntityExpBottle(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            }

            @Override
            protected float func_82498_a() {
                return super.func_82498_a() * 0.5f;
            }

            @Override
            protected float func_82500_b() {
                return super.func_82500_b() * 1.25f;
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.potionitem, new IBehaviorDispenseItem(){
            private final BehaviorDefaultDispenseItem field_150843_b = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispense(IBlockSource iBlockSource, final ItemStack itemStack) {
                if (ItemPotion.isSplash(itemStack.getMetadata())) {
                    return new BehaviorProjectileDispense(){

                        @Override
                        protected IProjectile getProjectileEntity(World world, IPosition iPosition) {
                            return new EntityPotion(world, iPosition.getX(), iPosition.getY(), iPosition.getZ(), itemStack.copy());
                        }

                        @Override
                        protected float func_82498_a() {
                            return super.func_82498_a() * 0.5f;
                        }

                        @Override
                        protected float func_82500_b() {
                            return super.func_82500_b() * 1.25f;
                        }
                    }.dispense(iBlockSource, itemStack);
                }
                return this.field_150843_b.dispense(iBlockSource, itemStack);
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.spawn_egg, new BehaviorDefaultDispenseItem(){

            @Override
            public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
                double \u26032 = iBlockSource.getX() + (double)enumFacing.getFrontOffsetX();
                double \u26033 = (float)iBlockSource.getBlockPos().getY() + 0.2f;
                double \u26034 = iBlockSource.getZ() + (double)enumFacing.getFrontOffsetZ();
                Entity \u26035 = ItemMonsterPlacer.spawnCreature(iBlockSource.getWorld(), itemStack.getMetadata(), \u26032, \u26033, \u26034);
                if (\u26035 instanceof EntityLivingBase && itemStack.hasDisplayName()) {
                    ((EntityLiving)\u26035).setCustomNameTag(itemStack.getDisplayName());
                }
                itemStack.splitStack(1);
                return itemStack;
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.fireworks, new BehaviorDefaultDispenseItem(){

            @Override
            public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
                double \u26032 = iBlockSource.getX() + (double)enumFacing.getFrontOffsetX();
                double \u26033 = (float)iBlockSource.getBlockPos().getY() + 0.2f;
                double \u26034 = iBlockSource.getZ() + (double)enumFacing.getFrontOffsetZ();
                EntityFireworkRocket \u26035 = new EntityFireworkRocket(iBlockSource.getWorld(), \u26032, \u26033, \u26034, itemStack);
                iBlockSource.getWorld().spawnEntityInWorld(\u26035);
                itemStack.splitStack(1);
                return itemStack;
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().playAuxSFX(1002, iBlockSource.getBlockPos(), 0);
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.fire_charge, new BehaviorDefaultDispenseItem(){

            @Override
            public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
                IPosition \u26032 = BlockDispenser.getDispensePosition(iBlockSource);
                double \u26033 = \u26032.getX() + (double)((float)enumFacing.getFrontOffsetX() * 0.3f);
                double \u26034 = \u26032.getY() + (double)((float)enumFacing.getFrontOffsetY() * 0.3f);
                double \u26035 = \u26032.getZ() + (double)((float)enumFacing.getFrontOffsetZ() * 0.3f);
                World \u26036 = iBlockSource.getWorld();
                Random \u26037 = \u26036.rand;
                double \u26038 = \u26037.nextGaussian() * 0.05 + (double)enumFacing.getFrontOffsetX();
                double \u26039 = \u26037.nextGaussian() * 0.05 + (double)enumFacing.getFrontOffsetY();
                double \u260310 = \u26037.nextGaussian() * 0.05 + (double)enumFacing.getFrontOffsetZ();
                \u26036.spawnEntityInWorld(new EntitySmallFireball(\u26036, \u26033, \u26034, \u26035, \u26038, \u26039, \u260310));
                itemStack.splitStack(1);
                return itemStack;
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().playAuxSFX(1009, iBlockSource.getBlockPos(), 0);
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.boat, new BehaviorDefaultDispenseItem(){
            private final BehaviorDefaultDispenseItem field_150842_b = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispenseStack(IBlockSource iBlockSource2, ItemStack itemStack) {
                double d;
                EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource2.getBlockMetadata());
                World \u26032 = iBlockSource2.getWorld();
                double \u26033 = iBlockSource2.getX() + (double)((float)enumFacing.getFrontOffsetX() * 1.125f);
                double \u26034 = iBlockSource2.getY() + (double)((float)enumFacing.getFrontOffsetY() * 1.125f);
                double \u26035 = iBlockSource2.getZ() + (double)((float)enumFacing.getFrontOffsetZ() * 1.125f);
                BlockPos \u26036 = iBlockSource2.getBlockPos().offset(enumFacing);
                Material \u26037 = \u26032.getBlockState(\u26036).getBlock().getMaterial();
                if (Material.water.equals(\u26037)) {
                    d = 1.0;
                } else if (Material.air.equals(\u26037) && Material.water.equals(\u26032.getBlockState(\u26036.down()).getBlock().getMaterial())) {
                    d = 0.0;
                } else {
                    IBlockSource iBlockSource2;
                    return this.field_150842_b.dispense(iBlockSource2, itemStack);
                }
                EntityBoat \u26038 = new EntityBoat(\u26032, \u26033, \u26034 + d, \u26035);
                \u26032.spawnEntityInWorld(\u26038);
                itemStack.splitStack(1);
                return itemStack;
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
            }
        });
        BehaviorDefaultDispenseItem behaviorDefaultDispenseItem = new BehaviorDefaultDispenseItem(){
            private final BehaviorDefaultDispenseItem field_150841_b = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                ItemBucket itemBucket = (ItemBucket)itemStack.getItem();
                BlockPos \u26032 = iBlockSource.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource.getBlockMetadata()));
                if (itemBucket.tryPlaceContainedLiquid(iBlockSource.getWorld(), \u26032)) {
                    itemStack.setItem(Items.bucket);
                    itemStack.stackSize = 1;
                    return itemStack;
                }
                return this.field_150841_b.dispense(iBlockSource, itemStack);
            }
        };
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.lava_bucket, behaviorDefaultDispenseItem);
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.water_bucket, behaviorDefaultDispenseItem);
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.bucket, new BehaviorDefaultDispenseItem(){
            private final BehaviorDefaultDispenseItem field_150840_b = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispenseStack(IBlockSource iBlockSource2, ItemStack itemStack) {
                Item item;
                World world = iBlockSource2.getWorld();
                IBlockState \u26032 = world.getBlockState(\u2603 = iBlockSource2.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource2.getBlockMetadata())));
                Block \u26033 = \u26032.getBlock();
                Material \u26034 = \u26033.getMaterial();
                if (Material.water.equals(\u26034) && \u26033 instanceof BlockLiquid && \u26032.getValue(BlockLiquid.LEVEL) == 0) {
                    item = Items.water_bucket;
                } else if (Material.lava.equals(\u26034) && \u26033 instanceof BlockLiquid && \u26032.getValue(BlockLiquid.LEVEL) == 0) {
                    item = Items.lava_bucket;
                } else {
                    IBlockSource iBlockSource2;
                    return super.dispenseStack(iBlockSource2, itemStack);
                }
                world.setBlockToAir(\u2603);
                if (--itemStack.stackSize == 0) {
                    itemStack.setItem(item);
                    itemStack.stackSize = 1;
                } else if (((TileEntityDispenser)iBlockSource2.getBlockTileEntity()).addItemStack(new ItemStack(item)) < 0) {
                    this.field_150840_b.dispense(iBlockSource2, new ItemStack(item));
                }
                return itemStack;
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.flint_and_steel, new BehaviorDefaultDispenseItem(){
            private boolean field_150839_b = true;

            @Override
            protected ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                if (world.isAirBlock(\u2603 = iBlockSource.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource.getBlockMetadata())))) {
                    world.setBlockState(\u2603, Blocks.fire.getDefaultState());
                    if (itemStack.attemptDamageItem(1, world.rand)) {
                        itemStack.stackSize = 0;
                    }
                } else if (world.getBlockState(\u2603).getBlock() == Blocks.tnt) {
                    Blocks.tnt.onBlockDestroyedByPlayer(world, \u2603, Blocks.tnt.getDefaultState().withProperty(BlockTNT.EXPLODE, true));
                    world.setBlockToAir(\u2603);
                } else {
                    this.field_150839_b = false;
                }
                return itemStack;
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                if (this.field_150839_b) {
                    iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
                } else {
                    iBlockSource.getWorld().playAuxSFX(1001, iBlockSource.getBlockPos(), 0);
                }
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.dye, new BehaviorDefaultDispenseItem(){
            private boolean field_150838_b = true;

            @Override
            protected ItemStack dispenseStack(IBlockSource iBlockSource2, ItemStack itemStack) {
                IBlockSource iBlockSource2;
                if (EnumDyeColor.WHITE == EnumDyeColor.byDyeDamage(itemStack.getMetadata())) {
                    World world = iBlockSource2.getWorld();
                    if (ItemDye.applyBonemeal(itemStack, world, \u2603 = iBlockSource2.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource2.getBlockMetadata())))) {
                        if (!world.isRemote) {
                            world.playAuxSFX(2005, \u2603, 0);
                        }
                    } else {
                        this.field_150838_b = false;
                    }
                    return itemStack;
                }
                return super.dispenseStack(iBlockSource2, itemStack);
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                if (this.field_150838_b) {
                    iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
                } else {
                    iBlockSource.getWorld().playAuxSFX(1001, iBlockSource.getBlockPos(), 0);
                }
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Item.getItemFromBlock(Blocks.tnt), new BehaviorDefaultDispenseItem(){

            @Override
            protected ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos \u26032 = iBlockSource.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource.getBlockMetadata()));
                EntityTNTPrimed \u26033 = new EntityTNTPrimed(world, (double)\u26032.getX() + 0.5, \u26032.getY(), (double)\u26032.getZ() + 0.5, null);
                world.spawnEntityInWorld(\u26033);
                world.playSoundAtEntity(\u26033, "game.tnt.primed", 1.0f, 1.0f);
                --itemStack.stackSize;
                return itemStack;
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.skull, new BehaviorDefaultDispenseItem(){
            private boolean field_179240_b = true;

            @Override
            protected ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack2) {
                ItemStack itemStack2;
                World world = iBlockSource.getWorld();
                EnumFacing \u26032 = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
                BlockPos \u26033 = iBlockSource.getBlockPos().offset(\u26032);
                BlockSkull \u26034 = Blocks.skull;
                if (world.isAirBlock(\u26033) && \u26034.canDispenserPlace(world, \u26033, itemStack2)) {
                    if (!world.isRemote) {
                        world.setBlockState(\u26033, \u26034.getDefaultState().withProperty(BlockSkull.FACING, EnumFacing.UP), 3);
                        TileEntity tileEntity = world.getTileEntity(\u26033);
                        if (tileEntity instanceof TileEntitySkull) {
                            if (itemStack2.getMetadata() == 3) {
                                GameProfile gameProfile = null;
                                if (itemStack2.hasTagCompound()) {
                                    NBTTagCompound nBTTagCompound = itemStack2.getTagCompound();
                                    if (nBTTagCompound.hasKey("SkullOwner", 10)) {
                                        gameProfile = NBTUtil.readGameProfileFromNBT(nBTTagCompound.getCompoundTag("SkullOwner"));
                                    } else if (nBTTagCompound.hasKey("SkullOwner", 8) && !StringUtils.isNullOrEmpty(\u2603 = nBTTagCompound.getString("SkullOwner"))) {
                                        gameProfile = new GameProfile(null, \u2603);
                                    }
                                }
                                ((TileEntitySkull)tileEntity).setPlayerProfile(gameProfile);
                            } else {
                                ((TileEntitySkull)tileEntity).setType(itemStack2.getMetadata());
                            }
                            ((TileEntitySkull)tileEntity).setSkullRotation(\u26032.getOpposite().getHorizontalIndex() * 4);
                            Blocks.skull.checkWitherSpawn(world, \u26033, (TileEntitySkull)tileEntity);
                        }
                        --itemStack2.stackSize;
                    }
                } else {
                    this.field_179240_b = false;
                }
                return itemStack2;
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                if (this.field_179240_b) {
                    iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
                } else {
                    iBlockSource.getWorld().playAuxSFX(1001, iBlockSource.getBlockPos(), 0);
                }
            }
        });
        BlockDispenser.dispenseBehaviorRegistry.putObject(Item.getItemFromBlock(Blocks.pumpkin), new BehaviorDefaultDispenseItem(){
            private boolean field_179241_b = true;

            @Override
            protected ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos \u26032 = iBlockSource.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource.getBlockMetadata()));
                BlockPumpkin \u26033 = (BlockPumpkin)Blocks.pumpkin;
                if (world.isAirBlock(\u26032) && \u26033.canDispenserPlace(world, \u26032)) {
                    if (!world.isRemote) {
                        world.setBlockState(\u26032, \u26033.getDefaultState(), 3);
                    }
                    --itemStack.stackSize;
                } else {
                    this.field_179241_b = false;
                }
                return itemStack;
            }

            @Override
            protected void playDispenseSound(IBlockSource iBlockSource) {
                if (this.field_179241_b) {
                    iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
                } else {
                    iBlockSource.getWorld().playAuxSFX(1001, iBlockSource.getBlockPos(), 0);
                }
            }
        });
    }

    public static void register() {
        if (alreadyRegistered) {
            return;
        }
        alreadyRegistered = true;
        if (LOGGER.isDebugEnabled()) {
            Bootstrap.redirectOutputToLog();
        }
        Block.registerBlocks();
        BlockFire.init();
        Item.registerItems();
        StatList.init();
        Bootstrap.registerDispenserBehaviors();
    }

    private static void redirectOutputToLog() {
        System.setErr(new LoggingPrintStream("STDERR", System.err));
        System.setOut(new LoggingPrintStream("STDOUT", SYSOUT));
    }

    public static void printToSYSOUT(String string) {
        SYSOUT.println(string);
    }
}

