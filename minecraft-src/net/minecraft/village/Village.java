/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.village;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.village.VillageDoorInfo;
import net.minecraft.world.World;

public class Village {
    private World worldObj;
    private final List<VillageDoorInfo> villageDoorInfoList = Lists.newArrayList();
    private BlockPos centerHelper = BlockPos.ORIGIN;
    private BlockPos center = BlockPos.ORIGIN;
    private int villageRadius;
    private int lastAddDoorTimestamp;
    private int tickCounter;
    private int numVillagers;
    private int noBreedTicks;
    private TreeMap<String, Integer> playerReputation = new TreeMap();
    private List<VillageAggressor> villageAgressors = Lists.newArrayList();
    private int numIronGolems;

    public Village() {
    }

    public Village(World world) {
        this.worldObj = world;
    }

    public void setWorld(World world) {
        this.worldObj = world;
    }

    public void tick(int n) {
        this.tickCounter = n;
        this.removeDeadAndOutOfRangeDoors();
        this.removeDeadAndOldAgressors();
        if (n % 20 == 0) {
            this.updateNumVillagers();
        }
        if (n % 30 == 0) {
            this.updateNumIronGolems();
        }
        if (this.numIronGolems < (\u2603 = this.numVillagers / 10) && this.villageDoorInfoList.size() > 20 && this.worldObj.rand.nextInt(7000) == 0 && (\u2603 = this.func_179862_a(this.center, 2, 4, 2)) != null) {
            EntityIronGolem entityIronGolem = new EntityIronGolem(this.worldObj);
            entityIronGolem.setPosition(\u2603.xCoord, \u2603.yCoord, \u2603.zCoord);
            this.worldObj.spawnEntityInWorld(entityIronGolem);
            ++this.numIronGolems;
        }
    }

    private Vec3 func_179862_a(BlockPos blockPos, int n, int n2, int n3) {
        for (\u2603 = 0; \u2603 < 10; ++\u2603) {
            BlockPos blockPos2 = blockPos.add(this.worldObj.rand.nextInt(16) - 8, this.worldObj.rand.nextInt(6) - 3, this.worldObj.rand.nextInt(16) - 8);
            if (!this.func_179866_a(blockPos2) || !this.func_179861_a(new BlockPos(n, n2, n3), blockPos2)) continue;
            return new Vec3(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
        }
        return null;
    }

    private boolean func_179861_a(BlockPos blockPos, BlockPos blockPos2) {
        if (!World.doesBlockHaveSolidTopSurface(this.worldObj, blockPos2.down())) {
            return false;
        }
        int n = blockPos2.getX() - blockPos.getX() / 2;
        \u2603 = blockPos2.getZ() - blockPos.getZ() / 2;
        for (\u2603 = n; \u2603 < n + blockPos.getX(); ++\u2603) {
            for (\u2603 = blockPos2.getY(); \u2603 < blockPos2.getY() + blockPos.getY(); ++\u2603) {
                for (\u2603 = \u2603; \u2603 < \u2603 + blockPos.getZ(); ++\u2603) {
                    if (!this.worldObj.getBlockState(new BlockPos(\u2603, \u2603, \u2603)).getBlock().isNormalCube()) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private void updateNumIronGolems() {
        List<EntityIronGolem> list = this.worldObj.getEntitiesWithinAABB(EntityIronGolem.class, new AxisAlignedBB(this.center.getX() - this.villageRadius, this.center.getY() - 4, this.center.getZ() - this.villageRadius, this.center.getX() + this.villageRadius, this.center.getY() + 4, this.center.getZ() + this.villageRadius));
        this.numIronGolems = list.size();
    }

    private void updateNumVillagers() {
        List<EntityVillager> list = this.worldObj.getEntitiesWithinAABB(EntityVillager.class, new AxisAlignedBB(this.center.getX() - this.villageRadius, this.center.getY() - 4, this.center.getZ() - this.villageRadius, this.center.getX() + this.villageRadius, this.center.getY() + 4, this.center.getZ() + this.villageRadius));
        this.numVillagers = list.size();
        if (this.numVillagers == 0) {
            this.playerReputation.clear();
        }
    }

    public BlockPos getCenter() {
        return this.center;
    }

    public int getVillageRadius() {
        return this.villageRadius;
    }

    public int getNumVillageDoors() {
        return this.villageDoorInfoList.size();
    }

    public int getTicksSinceLastDoorAdding() {
        return this.tickCounter - this.lastAddDoorTimestamp;
    }

    public int getNumVillagers() {
        return this.numVillagers;
    }

    public boolean func_179866_a(BlockPos blockPos) {
        return this.center.distanceSq(blockPos) < (double)(this.villageRadius * this.villageRadius);
    }

    public List<VillageDoorInfo> getVillageDoorInfoList() {
        return this.villageDoorInfoList;
    }

    public VillageDoorInfo getNearestDoor(BlockPos blockPos) {
        VillageDoorInfo \u26033 = null;
        int \u26032 = Integer.MAX_VALUE;
        for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            int n = villageDoorInfo.getDistanceToDoorBlockSq(blockPos);
            if (n >= \u26032) continue;
            \u26033 = villageDoorInfo;
            \u26032 = n;
        }
        return \u26033;
    }

    public VillageDoorInfo getDoorInfo(BlockPos blockPos) {
        VillageDoorInfo \u26033 = null;
        int \u26032 = Integer.MAX_VALUE;
        for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            int n = villageDoorInfo.getDistanceToDoorBlockSq(blockPos);
            n = n > 256 ? (n *= 1000) : villageDoorInfo.getDoorOpeningRestrictionCounter();
            if (n >= \u26032) continue;
            \u26033 = villageDoorInfo;
            \u26032 = n;
        }
        return \u26033;
    }

    public VillageDoorInfo getExistedDoor(BlockPos blockPos) {
        if (this.center.distanceSq(blockPos) > (double)(this.villageRadius * this.villageRadius)) {
            return null;
        }
        for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            if (villageDoorInfo.getDoorBlockPos().getX() != blockPos.getX() || villageDoorInfo.getDoorBlockPos().getZ() != blockPos.getZ() || Math.abs(villageDoorInfo.getDoorBlockPos().getY() - blockPos.getY()) > 1) continue;
            return villageDoorInfo;
        }
        return null;
    }

    public void addVillageDoorInfo(VillageDoorInfo villageDoorInfo) {
        this.villageDoorInfoList.add(villageDoorInfo);
        this.centerHelper = this.centerHelper.add(villageDoorInfo.getDoorBlockPos());
        this.updateVillageRadiusAndCenter();
        this.lastAddDoorTimestamp = villageDoorInfo.getInsidePosY();
    }

    public boolean isAnnihilated() {
        return this.villageDoorInfoList.isEmpty();
    }

    public void addOrRenewAgressor(EntityLivingBase entityLivingBase2) {
        EntityLivingBase entityLivingBase2;
        for (VillageAggressor villageAggressor : this.villageAgressors) {
            if (villageAggressor.agressor != entityLivingBase2) continue;
            villageAggressor.agressionTime = this.tickCounter;
            return;
        }
        this.villageAgressors.add(new VillageAggressor(entityLivingBase2, this.tickCounter));
    }

    public EntityLivingBase findNearestVillageAggressor(EntityLivingBase entityLivingBase) {
        double \u26034 = Double.MAX_VALUE;
        VillageAggressor \u26032 = null;
        for (int i = 0; i < this.villageAgressors.size(); ++i) {
            VillageAggressor villageAggressor = this.villageAgressors.get(i);
            double \u26033 = villageAggressor.agressor.getDistanceSqToEntity(entityLivingBase);
            if (\u26033 > \u26034) continue;
            \u26032 = villageAggressor;
            \u26034 = \u26033;
        }
        return \u26032 != null ? \u26032.agressor : null;
    }

    public EntityPlayer getNearestTargetPlayer(EntityLivingBase entityLivingBase) {
        double d = Double.MAX_VALUE;
        EntityPlayer \u26032 = null;
        for (String string : this.playerReputation.keySet()) {
            if (!this.isPlayerReputationTooLow(string) || (\u2603 = this.worldObj.getPlayerEntityByName(string)) == null || (\u2603 = \u2603.getDistanceSqToEntity(entityLivingBase)) > d) continue;
            \u26032 = \u2603;
            d = \u2603;
        }
        return \u26032;
    }

    private void removeDeadAndOldAgressors() {
        Iterator<VillageAggressor> iterator = this.villageAgressors.iterator();
        while (iterator.hasNext()) {
            VillageAggressor villageAggressor = iterator.next();
            if (villageAggressor.agressor.isEntityAlive() && Math.abs(this.tickCounter - villageAggressor.agressionTime) <= 300) continue;
            iterator.remove();
        }
    }

    private void removeDeadAndOutOfRangeDoors() {
        boolean \u26033 = false;
        \u2603 = this.worldObj.rand.nextInt(50) == 0;
        Iterator<VillageDoorInfo> \u26032 = this.villageDoorInfoList.iterator();
        while (\u26032.hasNext()) {
            VillageDoorInfo villageDoorInfo = \u26032.next();
            if (\u2603) {
                villageDoorInfo.resetDoorOpeningRestrictionCounter();
            }
            if (this.isWoodDoor(villageDoorInfo.getDoorBlockPos()) && Math.abs(this.tickCounter - villageDoorInfo.getInsidePosY()) <= 1200) continue;
            this.centerHelper = this.centerHelper.subtract(villageDoorInfo.getDoorBlockPos());
            \u26033 = true;
            villageDoorInfo.setIsDetachedFromVillageFlag(true);
            \u26032.remove();
        }
        if (\u26033) {
            this.updateVillageRadiusAndCenter();
        }
    }

    private boolean isWoodDoor(BlockPos blockPos) {
        Block block = this.worldObj.getBlockState(blockPos).getBlock();
        if (block instanceof BlockDoor) {
            return block.getMaterial() == Material.wood;
        }
        return false;
    }

    private void updateVillageRadiusAndCenter() {
        int n;
        int n2 = this.villageDoorInfoList.size();
        if (n2 == 0) {
            this.center = new BlockPos(0, 0, 0);
            this.villageRadius = 0;
            return;
        }
        this.center = new BlockPos(this.centerHelper.getX() / n2, this.centerHelper.getY() / n2, this.centerHelper.getZ() / n2);
        n = 0;
        for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            n = Math.max(villageDoorInfo.getDistanceToDoorBlockSq(this.center), n);
        }
        this.villageRadius = Math.max(32, (int)Math.sqrt(n) + 1);
    }

    public int getReputationForPlayer(String string) {
        Integer n = this.playerReputation.get(string);
        if (n != null) {
            return n;
        }
        return 0;
    }

    public int setReputationForPlayer(String string, int n) {
        \u2603 = this.getReputationForPlayer(string);
        \u2603 = MathHelper.clamp_int(\u2603 + n, -30, 10);
        this.playerReputation.put(string, \u2603);
        return \u2603;
    }

    public boolean isPlayerReputationTooLow(String string) {
        return this.getReputationForPlayer(string) <= -15;
    }

    public void readVillageDataFromNBT(NBTTagCompound nBTTagCompound) {
        Object \u26032;
        this.numVillagers = nBTTagCompound.getInteger("PopSize");
        this.villageRadius = nBTTagCompound.getInteger("Radius");
        this.numIronGolems = nBTTagCompound.getInteger("Golems");
        this.lastAddDoorTimestamp = nBTTagCompound.getInteger("Stable");
        this.tickCounter = nBTTagCompound.getInteger("Tick");
        this.noBreedTicks = nBTTagCompound.getInteger("MTick");
        this.center = new BlockPos(nBTTagCompound.getInteger("CX"), nBTTagCompound.getInteger("CY"), nBTTagCompound.getInteger("CZ"));
        this.centerHelper = new BlockPos(nBTTagCompound.getInteger("ACX"), nBTTagCompound.getInteger("ACY"), nBTTagCompound.getInteger("ACZ"));
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Doors", 10);
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound2 = nBTTagList.getCompoundTagAt(i);
            \u26032 = new VillageDoorInfo(new BlockPos(nBTTagCompound2.getInteger("X"), nBTTagCompound2.getInteger("Y"), nBTTagCompound2.getInteger("Z")), nBTTagCompound2.getInteger("IDX"), nBTTagCompound2.getInteger("IDZ"), nBTTagCompound2.getInteger("TS"));
            this.villageDoorInfoList.add((VillageDoorInfo)\u26032);
        }
        NBTTagList nBTTagList2 = nBTTagCompound.getTagList("Players", 10);
        for (int i = 0; i < nBTTagList2.tagCount(); ++i) {
            \u26032 = nBTTagList2.getCompoundTagAt(i);
            if (((NBTTagCompound)\u26032).hasKey("UUID")) {
                PlayerProfileCache playerProfileCache = MinecraftServer.getServer().getPlayerProfileCache();
                GameProfile \u26033 = playerProfileCache.getProfileByUUID(UUID.fromString(((NBTTagCompound)\u26032).getString("UUID")));
                if (\u26033 == null) continue;
                this.playerReputation.put(\u26033.getName(), ((NBTTagCompound)\u26032).getInteger("S"));
                continue;
            }
            this.playerReputation.put(((NBTTagCompound)\u26032).getString("Name"), ((NBTTagCompound)\u26032).getInteger("S"));
        }
    }

    public void writeVillageDataToNBT(NBTTagCompound nBTTagCompound2) {
        nBTTagCompound2.setInteger("PopSize", this.numVillagers);
        nBTTagCompound2.setInteger("Radius", this.villageRadius);
        nBTTagCompound2.setInteger("Golems", this.numIronGolems);
        nBTTagCompound2.setInteger("Stable", this.lastAddDoorTimestamp);
        nBTTagCompound2.setInteger("Tick", this.tickCounter);
        nBTTagCompound2.setInteger("MTick", this.noBreedTicks);
        nBTTagCompound2.setInteger("CX", this.center.getX());
        nBTTagCompound2.setInteger("CY", this.center.getY());
        nBTTagCompound2.setInteger("CZ", this.center.getZ());
        nBTTagCompound2.setInteger("ACX", this.centerHelper.getX());
        nBTTagCompound2.setInteger("ACY", this.centerHelper.getY());
        nBTTagCompound2.setInteger("ACZ", this.centerHelper.getZ());
        NBTTagList nBTTagList = new NBTTagList();
        for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setInteger("X", villageDoorInfo.getDoorBlockPos().getX());
            nBTTagCompound.setInteger("Y", villageDoorInfo.getDoorBlockPos().getY());
            nBTTagCompound.setInteger("Z", villageDoorInfo.getDoorBlockPos().getZ());
            nBTTagCompound.setInteger("IDX", villageDoorInfo.getInsideOffsetX());
            nBTTagCompound.setInteger("IDZ", villageDoorInfo.getInsideOffsetZ());
            nBTTagCompound.setInteger("TS", villageDoorInfo.getInsidePosY());
            nBTTagList.appendTag(nBTTagCompound);
        }
        nBTTagCompound2.setTag("Doors", nBTTagList);
        NBTTagList nBTTagList2 = new NBTTagList();
        for (String string : this.playerReputation.keySet()) {
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            PlayerProfileCache \u26033 = MinecraftServer.getServer().getPlayerProfileCache();
            GameProfile \u26034 = \u26033.getGameProfileForUsername(string);
            if (\u26034 == null) continue;
            nBTTagCompound3.setString("UUID", \u26034.getId().toString());
            nBTTagCompound3.setInteger("S", this.playerReputation.get(string));
            nBTTagList2.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Players", nBTTagList2);
    }

    public void endMatingSeason() {
        this.noBreedTicks = this.tickCounter;
    }

    public boolean isMatingSeason() {
        return this.noBreedTicks == 0 || this.tickCounter - this.noBreedTicks >= 3600;
    }

    public void setDefaultPlayerReputation(int n) {
        for (String string : this.playerReputation.keySet()) {
            this.setReputationForPlayer(string, n);
        }
    }

    class VillageAggressor {
        public EntityLivingBase agressor;
        public int agressionTime;

        VillageAggressor(EntityLivingBase entityLivingBase, int n) {
            this.agressor = entityLivingBase;
            this.agressionTime = n;
        }
    }
}

