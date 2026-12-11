/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSavedData;

public class VillageCollection
extends WorldSavedData {
    private World worldObj;
    private final List<BlockPos> villagerPositionsList = Lists.newArrayList();
    private final List<VillageDoorInfo> newDoors = Lists.newArrayList();
    private final List<Village> villageList = Lists.newArrayList();
    private int tickCounter;

    public VillageCollection(String string) {
        super(string);
    }

    public VillageCollection(World world) {
        super(VillageCollection.fileNameForProvider(world.provider));
        this.worldObj = world;
        this.markDirty();
    }

    public void setWorldsForAll(World world) {
        this.worldObj = world;
        for (Village village : this.villageList) {
            village.setWorld(world);
        }
    }

    public void addToVillagerPositionList(BlockPos blockPos) {
        if (this.villagerPositionsList.size() > 64) {
            return;
        }
        if (!this.positionInList(blockPos)) {
            this.villagerPositionsList.add(blockPos);
        }
    }

    public void tick() {
        ++this.tickCounter;
        for (Village village : this.villageList) {
            village.tick(this.tickCounter);
        }
        this.removeAnnihilatedVillages();
        this.dropOldestVillagerPosition();
        this.addNewDoorsToVillageOrCreateVillage();
        if (this.tickCounter % 400 == 0) {
            this.markDirty();
        }
    }

    private void removeAnnihilatedVillages() {
        Iterator<Village> iterator = this.villageList.iterator();
        while (iterator.hasNext()) {
            Village village = iterator.next();
            if (!village.isAnnihilated()) continue;
            iterator.remove();
            this.markDirty();
        }
    }

    public List<Village> getVillageList() {
        return this.villageList;
    }

    public Village getNearestVillage(BlockPos blockPos, int n) {
        Village \u26033 = null;
        double \u26032 = 3.4028234663852886E38;
        for (Village village : this.villageList) {
            double d = village.getCenter().distanceSq(blockPos);
            if (d >= \u26032 || d > (double)((\u2603 = (float)(n + village.getVillageRadius())) * \u2603)) continue;
            \u26033 = village;
            \u26032 = d;
        }
        return \u26033;
    }

    private void dropOldestVillagerPosition() {
        if (this.villagerPositionsList.isEmpty()) {
            return;
        }
        this.addDoorsAround(this.villagerPositionsList.remove(0));
    }

    private void addNewDoorsToVillageOrCreateVillage() {
        for (int i = 0; i < this.newDoors.size(); ++i) {
            VillageDoorInfo villageDoorInfo = this.newDoors.get(i);
            Village \u26032 = this.getNearestVillage(villageDoorInfo.getDoorBlockPos(), 32);
            if (\u26032 == null) {
                \u26032 = new Village(this.worldObj);
                this.villageList.add(\u26032);
                this.markDirty();
            }
            \u26032.addVillageDoorInfo(villageDoorInfo);
        }
        this.newDoors.clear();
    }

    private void addDoorsAround(BlockPos blockPos) {
        int n = 16;
        \u2603 = 4;
        \u2603 = 16;
        for (\u2603 = -n; \u2603 < n; ++\u2603) {
            for (\u2603 = -\u2603; \u2603 < \u2603; ++\u2603) {
                for (\u2603 = -\u2603; \u2603 < \u2603; ++\u2603) {
                    BlockPos blockPos2 = blockPos.add(\u2603, \u2603, \u2603);
                    if (!this.isWoodDoor(blockPos2)) continue;
                    VillageDoorInfo \u26032 = this.checkDoorExistence(blockPos2);
                    if (\u26032 == null) {
                        this.addToNewDoorsList(blockPos2);
                        continue;
                    }
                    \u26032.func_179849_a(this.tickCounter);
                }
            }
        }
    }

    private VillageDoorInfo checkDoorExistence(BlockPos blockPos) {
        for (VillageDoorInfo villageDoorInfo : this.newDoors) {
            if (villageDoorInfo.getDoorBlockPos().getX() != blockPos.getX() || villageDoorInfo.getDoorBlockPos().getZ() != blockPos.getZ() || Math.abs(villageDoorInfo.getDoorBlockPos().getY() - blockPos.getY()) > 1) continue;
            return villageDoorInfo;
        }
        for (Village village : this.villageList) {
            VillageDoorInfo villageDoorInfo = village.getExistedDoor(blockPos);
            if (villageDoorInfo == null) continue;
            return villageDoorInfo;
        }
        return null;
    }

    private void addToNewDoorsList(BlockPos blockPos) {
        EnumFacing enumFacing = BlockDoor.getFacing(this.worldObj, blockPos);
        \u2603 = enumFacing.getOpposite();
        int \u26032 = this.countBlocksCanSeeSky(blockPos, enumFacing, 5);
        if (\u26032 != (\u2603 = this.countBlocksCanSeeSky(blockPos, \u2603, \u26032 + 1))) {
            this.newDoors.add(new VillageDoorInfo(blockPos, \u26032 < \u2603 ? enumFacing : \u2603, this.tickCounter));
        }
    }

    private int countBlocksCanSeeSky(BlockPos blockPos, EnumFacing enumFacing, int n) {
        \u2603 = 0;
        for (\u2603 = 1; \u2603 <= 5; ++\u2603) {
            if (!this.worldObj.canSeeSky(blockPos.offset(enumFacing, \u2603)) || ++\u2603 < n) continue;
            return \u2603;
        }
        return \u2603;
    }

    private boolean positionInList(BlockPos blockPos) {
        for (BlockPos blockPos2 : this.villagerPositionsList) {
            if (!blockPos2.equals(blockPos)) continue;
            return true;
        }
        return false;
    }

    private boolean isWoodDoor(BlockPos blockPos) {
        Block block = this.worldObj.getBlockState(blockPos).getBlock();
        if (block instanceof BlockDoor) {
            return block.getMaterial() == Material.wood;
        }
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        this.tickCounter = nBTTagCompound.getInteger("Tick");
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Villages", 10);
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound2 = nBTTagList.getCompoundTagAt(i);
            Village \u26032 = new Village();
            \u26032.readVillageDataFromNBT(nBTTagCompound2);
            this.villageList.add(\u26032);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        nBTTagCompound2.setInteger("Tick", this.tickCounter);
        NBTTagList nBTTagList = new NBTTagList();
        for (Village village : this.villageList) {
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            village.writeVillageDataToNBT(nBTTagCompound3);
            nBTTagList.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Villages", nBTTagList);
    }

    public static String fileNameForProvider(WorldProvider worldProvider) {
        return "villages" + worldProvider.getInternalNameSuffix();
    }
}

