/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldServer;

public class Teleporter {
    private final WorldServer worldServerInstance;
    private final Random random;
    private final LongHashMap<PortalPosition> destinationCoordinateCache = new LongHashMap();
    private final List<Long> destinationCoordinateKeys = Lists.newArrayList();

    public Teleporter(WorldServer worldServer) {
        this.worldServerInstance = worldServer;
        this.random = new Random(worldServer.getSeed());
    }

    public void placeInPortal(Entity entity2, float f) {
        Entity entity2;
        if (this.worldServerInstance.provider.getDimensionId() == 1) {
            int n = MathHelper.floor_double(entity2.posX);
            \u2603 = MathHelper.floor_double(entity2.posY) - 1;
            \u2603 = MathHelper.floor_double(entity2.posZ);
            \u2603 = 1;
            \u2603 = 0;
            for (\u2603 = -2; \u2603 <= 2; ++\u2603) {
                for (\u2603 = -2; \u2603 <= 2; ++\u2603) {
                    for (\u2603 = -1; \u2603 < 3; ++\u2603) {
                        \u2603 = n + \u2603 * \u2603 + \u2603 * \u2603;
                        \u2603 = \u2603 + \u2603;
                        \u2603 = \u2603 + \u2603 * \u2603 - \u2603 * \u2603;
                        boolean bl = \u2603 < 0;
                        this.worldServerInstance.setBlockState(new BlockPos(\u2603, \u2603, \u2603), bl ? Blocks.obsidian.getDefaultState() : Blocks.air.getDefaultState());
                    }
                }
            }
            entity2.setLocationAndAngles(n, \u2603, \u2603, entity2.rotationYaw, 0.0f);
            entity2.motionZ = 0.0;
            entity2.motionY = 0.0;
            entity2.motionX = 0.0;
            return;
        }
        if (this.placeInExistingPortal(entity2, f)) {
            return;
        }
        this.makePortal(entity2);
        this.placeInExistingPortal(entity2, f);
    }

    public boolean placeInExistingPortal(Entity entity2, float f) {
        BlockPos \u26036;
        int n = 128;
        double \u26032 = -1.0;
        \u2603 = MathHelper.floor_double(entity2.posX);
        \u2603 = MathHelper.floor_double(entity2.posZ);
        boolean \u26033 = true;
        BlockPos \u26034 = BlockPos.ORIGIN;
        long \u26035 = ChunkCoordIntPair.chunkXZ2Int(\u2603, \u2603);
        if (this.destinationCoordinateCache.containsItem(\u26035)) {
            \u26036 = this.destinationCoordinateCache.getValueByKey(\u26035);
            \u26032 = 0.0;
            \u26034 = \u26036;
            ((PortalPosition)\u26036).lastUpdateTime = this.worldServerInstance.getTotalWorldTime();
            \u26033 = false;
        } else {
            Entity entity2;
            \u26036 = new BlockPos(entity2);
            for (int i = -128; i <= 128; ++i) {
                for (\u2603 = -128; \u2603 <= 128; ++\u2603) {
                    BlockPos blockPos = \u26036.add(i, this.worldServerInstance.getActualHeight() - 1 - \u26036.getY(), \u2603);
                    while (blockPos.getY() >= 0) {
                        BlockPos blockPos2;
                        blockPos2 = blockPos.down();
                        if (this.worldServerInstance.getBlockState(blockPos).getBlock() == Blocks.portal) {
                            while (this.worldServerInstance.getBlockState(blockPos2 = blockPos.down()).getBlock() == Blocks.portal) {
                                blockPos = blockPos2;
                            }
                            double d = blockPos.distanceSq(\u26036);
                            if (\u26032 < 0.0 || d < \u26032) {
                                \u26032 = d;
                                \u26034 = blockPos;
                            }
                        }
                        blockPos = blockPos2;
                    }
                }
            }
        }
        if (\u26032 >= 0.0) {
            if (\u26033) {
                this.destinationCoordinateCache.add(\u26035, new PortalPosition(\u26034, this.worldServerInstance.getTotalWorldTime()));
                this.destinationCoordinateKeys.add(\u26035);
            }
            double d = (double)\u26034.getX() + 0.5;
            \u2603 = (double)\u26034.getY() + 0.5;
            \u2603 = (double)\u26034.getZ() + 0.5;
            BlockPattern.PatternHelper \u26037 = Blocks.portal.func_181089_f(this.worldServerInstance, \u26034);
            boolean \u26038 = \u26037.getFinger().rotateY().getAxisDirection() == EnumFacing.AxisDirection.NEGATIVE;
            \u2603 = \u26037.getFinger().getAxis() == EnumFacing.Axis.X ? (double)\u26037.getPos().getZ() : (double)\u26037.getPos().getX();
            \u2603 = (double)(\u26037.getPos().getY() + 1) - entity2.func_181014_aG().yCoord * (double)\u26037.func_181119_e();
            if (\u26038) {
                \u2603 += 1.0;
            }
            if (\u26037.getFinger().getAxis() == EnumFacing.Axis.X) {
                \u2603 = \u2603 + (1.0 - entity2.func_181014_aG().xCoord) * (double)\u26037.func_181118_d() * (double)\u26037.getFinger().rotateY().getAxisDirection().getOffset();
            } else {
                d = \u2603 + (1.0 - entity2.func_181014_aG().xCoord) * (double)\u26037.func_181118_d() * (double)\u26037.getFinger().rotateY().getAxisDirection().getOffset();
            }
            float \u26039 = 0.0f;
            float \u260310 = 0.0f;
            float \u260311 = 0.0f;
            float \u260312 = 0.0f;
            if (\u26037.getFinger().getOpposite() == entity2.getTeleportDirection()) {
                \u26039 = 1.0f;
                \u260310 = 1.0f;
            } else if (\u26037.getFinger().getOpposite() == entity2.getTeleportDirection().getOpposite()) {
                \u26039 = -1.0f;
                \u260310 = -1.0f;
            } else if (\u26037.getFinger().getOpposite() == entity2.getTeleportDirection().rotateY()) {
                \u260311 = 1.0f;
                \u260312 = -1.0f;
            } else {
                \u260311 = -1.0f;
                \u260312 = 1.0f;
            }
            \u2603 = entity2.motionX;
            \u2603 = entity2.motionZ;
            entity2.motionX = \u2603 * (double)\u26039 + \u2603 * (double)\u260312;
            entity2.motionZ = \u2603 * (double)\u260311 + \u2603 * (double)\u260310;
            entity2.rotationYaw = f - (float)(entity2.getTeleportDirection().getOpposite().getHorizontalIndex() * 90) + (float)(\u26037.getFinger().getHorizontalIndex() * 90);
            entity2.setLocationAndAngles(d, \u2603, \u2603, entity2.rotationYaw, entity2.rotationPitch);
            return true;
        }
        return false;
    }

    public boolean makePortal(Entity entity) {
        int n;
        int \u26037;
        int \u26036;
        int \u26035;
        int \u26034;
        int n2;
        double d;
        int n3;
        double d2;
        int n4 = 16;
        double \u26032 = -1.0;
        \u2603 = MathHelper.floor_double(entity.posX);
        \u2603 = MathHelper.floor_double(entity.posY);
        \u2603 = MathHelper.floor_double(entity.posZ);
        \u26034 = \u2603;
        \u26035 = \u2603;
        \u26036 = \u2603;
        \u26037 = 0;
        \u2603 = this.random.nextInt(4);
        BlockPos.MutableBlockPos \u26033 = new BlockPos.MutableBlockPos();
        for (n = \u2603 - n4; n <= \u2603 + n4; ++n) {
            d2 = (double)n + 0.5 - entity.posX;
            for (n3 = \u2603 - n4; n3 <= \u2603 + n4; ++n3) {
                d = (double)n3 + 0.5 - entity.posZ;
                block2: for (n2 = this.worldServerInstance.getActualHeight() - 1; n2 >= 0; --n2) {
                    if (!this.worldServerInstance.isAirBlock(\u26033.set(n, n2, n3))) continue;
                    while (n2 > 0 && this.worldServerInstance.isAirBlock(\u26033.set(n, n2 - 1, n3))) {
                        --n2;
                    }
                    for (\u2603 = \u2603; \u2603 < \u2603 + 4; ++\u2603) {
                        i = \u2603 % 2;
                        \u2603 = 1 - i;
                        if (\u2603 % 4 >= 2) {
                            i = -i;
                            \u2603 = -\u2603;
                        }
                        for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                            for (\u2603 = 0; \u2603 < 4; ++\u2603) {
                                for (\u2603 = -1; \u2603 < 4; ++\u2603) {
                                    \u2603 = n + (\u2603 - 1) * i + \u2603 * \u2603;
                                    \u2603 = n2 + \u2603;
                                    \u2603 = n3 + (\u2603 - 1) * \u2603 - \u2603 * i;
                                    \u26033.set(\u2603, \u2603, \u2603);
                                    if (\u2603 < 0 && !this.worldServerInstance.getBlockState(\u26033).getBlock().getMaterial().isSolid() || \u2603 >= 0 && !this.worldServerInstance.isAirBlock(\u26033)) continue block2;
                                }
                            }
                        }
                        double d3 = (double)n2 + 0.5 - entity.posY;
                        \u2603 = d2 * d2 + d3 * d3 + d * d;
                        if (!(\u26032 < 0.0) && !(\u2603 < \u26032)) continue;
                        \u26032 = \u2603;
                        \u26034 = n;
                        \u26035 = n2;
                        \u26036 = n3;
                        \u26037 = \u2603 % 4;
                    }
                }
            }
        }
        if (\u26032 < 0.0) {
            for (n = \u2603 - n4; n <= \u2603 + n4; ++n) {
                d2 = (double)n + 0.5 - entity.posX;
                for (n3 = \u2603 - n4; n3 <= \u2603 + n4; ++n3) {
                    d = (double)n3 + 0.5 - entity.posZ;
                    block10: for (n2 = this.worldServerInstance.getActualHeight() - 1; n2 >= 0; --n2) {
                        if (!this.worldServerInstance.isAirBlock(\u26033.set(n, n2, n3))) continue;
                        while (n2 > 0 && this.worldServerInstance.isAirBlock(\u26033.set(n, n2 - 1, n3))) {
                            --n2;
                        }
                        for (\u2603 = \u2603; \u2603 < \u2603 + 2; ++\u2603) {
                            i = \u2603 % 2;
                            \u2603 = 1 - i;
                            for (\u2603 = 0; \u2603 < 4; ++\u2603) {
                                for (\u2603 = -1; \u2603 < 4; ++\u2603) {
                                    \u2603 = n + (\u2603 - 1) * i;
                                    \u2603 = n2 + \u2603;
                                    \u2603 = n3 + (\u2603 - 1) * \u2603;
                                    \u26033.set(\u2603, \u2603, \u2603);
                                    if (\u2603 < 0 && !this.worldServerInstance.getBlockState(\u26033).getBlock().getMaterial().isSolid() || \u2603 >= 0 && !this.worldServerInstance.isAirBlock(\u26033)) continue block10;
                                }
                            }
                            double d4 = (double)n2 + 0.5 - entity.posY;
                            \u2603 = d2 * d2 + d4 * d4 + d * d;
                            if (!(\u26032 < 0.0) && !(\u2603 < \u26032)) continue;
                            \u26032 = \u2603;
                            \u26034 = n;
                            \u26035 = n2;
                            \u26036 = n3;
                            \u26037 = \u2603 % 2;
                        }
                    }
                }
            }
        }
        n = \u26037;
        \u2603 = \u26034;
        \u2603 = \u26035;
        n3 = \u26036;
        \u2603 = n % 2;
        \u2603 = 1 - \u2603;
        if (n % 4 >= 2) {
            \u2603 = -\u2603;
            \u2603 = -\u2603;
        }
        if (\u26032 < 0.0) {
            \u2603 = \u26035 = MathHelper.clamp_int(\u26035, 70, this.worldServerInstance.getActualHeight() - 10);
            for (n2 = -1; n2 <= 1; ++n2) {
                for (\u2603 = 1; \u2603 < 3; ++\u2603) {
                    for (i = -1; i < 3; ++i) {
                        \u2603 = \u2603 + (\u2603 - 1) * \u2603 + n2 * \u2603;
                        \u2603 = \u2603 + i;
                        \u2603 = n3 + (\u2603 - 1) * \u2603 - n2 * \u2603;
                        \u2603 = i < 0 ? 1 : 0;
                        this.worldServerInstance.setBlockState(new BlockPos(\u2603, \u2603, \u2603), \u2603 != 0 ? Blocks.obsidian.getDefaultState() : Blocks.air.getDefaultState());
                    }
                }
            }
        }
        IBlockState \u26038 = Blocks.portal.getDefaultState().withProperty(BlockPortal.AXIS, \u2603 != 0 ? EnumFacing.Axis.X : EnumFacing.Axis.Z);
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            for (i = 0; i < 4; ++i) {
                for (\u2603 = -1; \u2603 < 4; ++\u2603) {
                    \u2603 = \u2603 + (i - 1) * \u2603;
                    \u2603 = \u2603 + \u2603;
                    \u2603 = n3 + (i - 1) * \u2603;
                    boolean bl = i == 0 || i == 3 || \u2603 == -1 || \u2603 == 3;
                    this.worldServerInstance.setBlockState(new BlockPos(\u2603, \u2603, \u2603), bl ? Blocks.obsidian.getDefaultState() : \u26038, 2);
                }
            }
            for (int i = 0; i < 4; ++i) {
                for (\u2603 = -1; \u2603 < 4; ++\u2603) {
                    \u2603 = \u2603 + (i - 1) * \u2603;
                    \u2603 = \u2603 + \u2603;
                    \u2603 = n3 + (i - 1) * \u2603;
                    BlockPos blockPos = new BlockPos(\u2603, \u2603, \u2603);
                    this.worldServerInstance.notifyNeighborsOfStateChange(blockPos, this.worldServerInstance.getBlockState(blockPos).getBlock());
                }
            }
        }
        return true;
    }

    public void removeStalePortalLocations(long l) {
        if (l % 100L == 0L) {
            Iterator<Long> iterator = this.destinationCoordinateKeys.iterator();
            long \u26032 = l - 300L;
            while (iterator.hasNext()) {
                Long l2 = iterator.next();
                PortalPosition \u26033 = this.destinationCoordinateCache.getValueByKey(l2);
                if (\u26033 != null && \u26033.lastUpdateTime >= \u26032) continue;
                iterator.remove();
                this.destinationCoordinateCache.remove(l2);
            }
        }
    }

    public class PortalPosition
    extends BlockPos {
        public long lastUpdateTime;

        public PortalPosition(BlockPos blockPos, long l) {
            super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.lastUpdateTime = l;
        }
    }
}

