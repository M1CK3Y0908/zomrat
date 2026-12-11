/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.network.Packet;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTracker {
    private static final Logger logger = LogManager.getLogger();
    private final WorldServer theWorld;
    private Set<EntityTrackerEntry> trackedEntities = Sets.newHashSet();
    private IntHashMap<EntityTrackerEntry> trackedEntityHashTable = new IntHashMap();
    private int maxTrackingDistanceThreshold;

    public EntityTracker(WorldServer worldServer) {
        this.theWorld = worldServer;
        this.maxTrackingDistanceThreshold = worldServer.getMinecraftServer().getConfigurationManager().getEntityViewDistance();
    }

    public void trackEntity(Entity entity2) {
        Entity entity2;
        if (entity2 instanceof EntityPlayerMP) {
            this.trackEntity(entity2, 512, 2);
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entity2;
            for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
                if (entityTrackerEntry.trackedEntity == entityPlayerMP) continue;
                entityTrackerEntry.updatePlayerEntity(entityPlayerMP);
            }
        } else if (entity2 instanceof EntityFishHook) {
            this.addEntityToTracker(entity2, 64, 5, true);
        } else if (entity2 instanceof EntityArrow) {
            this.addEntityToTracker(entity2, 64, 20, false);
        } else if (entity2 instanceof EntitySmallFireball) {
            this.addEntityToTracker(entity2, 64, 10, false);
        } else if (entity2 instanceof EntityFireball) {
            this.addEntityToTracker(entity2, 64, 10, false);
        } else if (entity2 instanceof EntitySnowball) {
            this.addEntityToTracker(entity2, 64, 10, true);
        } else if (entity2 instanceof EntityEnderPearl) {
            this.addEntityToTracker(entity2, 64, 10, true);
        } else if (entity2 instanceof EntityEnderEye) {
            this.addEntityToTracker(entity2, 64, 4, true);
        } else if (entity2 instanceof EntityEgg) {
            this.addEntityToTracker(entity2, 64, 10, true);
        } else if (entity2 instanceof EntityPotion) {
            this.addEntityToTracker(entity2, 64, 10, true);
        } else if (entity2 instanceof EntityExpBottle) {
            this.addEntityToTracker(entity2, 64, 10, true);
        } else if (entity2 instanceof EntityFireworkRocket) {
            this.addEntityToTracker(entity2, 64, 10, true);
        } else if (entity2 instanceof EntityItem) {
            this.addEntityToTracker(entity2, 64, 20, true);
        } else if (entity2 instanceof EntityMinecart) {
            this.addEntityToTracker(entity2, 80, 3, true);
        } else if (entity2 instanceof EntityBoat) {
            this.addEntityToTracker(entity2, 80, 3, true);
        } else if (entity2 instanceof EntitySquid) {
            this.addEntityToTracker(entity2, 64, 3, true);
        } else if (entity2 instanceof EntityWither) {
            this.addEntityToTracker(entity2, 80, 3, false);
        } else if (entity2 instanceof EntityBat) {
            this.addEntityToTracker(entity2, 80, 3, false);
        } else if (entity2 instanceof EntityDragon) {
            this.addEntityToTracker(entity2, 160, 3, true);
        } else if (entity2 instanceof IAnimals) {
            this.addEntityToTracker(entity2, 80, 3, true);
        } else if (entity2 instanceof EntityTNTPrimed) {
            this.addEntityToTracker(entity2, 160, 10, true);
        } else if (entity2 instanceof EntityFallingBlock) {
            this.addEntityToTracker(entity2, 160, 20, true);
        } else if (entity2 instanceof EntityHanging) {
            this.addEntityToTracker(entity2, 160, Integer.MAX_VALUE, false);
        } else if (entity2 instanceof EntityArmorStand) {
            this.addEntityToTracker(entity2, 160, 3, true);
        } else if (entity2 instanceof EntityXPOrb) {
            this.addEntityToTracker(entity2, 160, 20, true);
        } else if (entity2 instanceof EntityEnderCrystal) {
            this.addEntityToTracker(entity2, 256, Integer.MAX_VALUE, false);
        }
    }

    public void trackEntity(Entity entity, int n, int n2) {
        this.addEntityToTracker(entity, n, n2, false);
    }

    public void addEntityToTracker(Entity entity2, int n3, final int n2, boolean bl) {
        if (n3 > this.maxTrackingDistanceThreshold) {
            int n3 = this.maxTrackingDistanceThreshold;
        }
        try {
            Entity entity2;
            if (this.trackedEntityHashTable.containsItem(entity2.getEntityId())) {
                throw new IllegalStateException("Entity is already tracked!");
            }
            EntityTrackerEntry \u26032 = new EntityTrackerEntry(entity2, n3, n2, bl);
            this.trackedEntities.add(\u26032);
            this.trackedEntityHashTable.addKey(entity2.getEntityId(), \u26032);
            \u26032.updatePlayerEntities(this.theWorld.playerEntities);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Adding entity to track");
            CrashReportCategory \u26033 = crashReport.makeCategory("Entity To Track");
            \u26033.addCrashSection("Tracking range", n3 + " blocks");
            \u26033.addCrashSectionCallable("Update interval", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    String string = "Once per " + n2 + " ticks";
                    if (n2 == Integer.MAX_VALUE) {
                        string = "Maximum (" + string + ")";
                    }
                    return string;
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            entity2.addEntityCrashInfo(\u26033);
            CrashReportCategory \u26034 = crashReport.makeCategory("Entity That Is Already Tracked");
            this.trackedEntityHashTable.lookup((int)entity2.getEntityId()).trackedEntity.addEntityCrashInfo(\u26034);
            try {
                throw new ReportedException(crashReport);
            }
            catch (ReportedException \u26035) {
                logger.error("\"Silently\" catching entity tracking error.", (Throwable)\u26035);
            }
        }
    }

    public void untrackEntity(Entity entity) {
        Object object;
        if (entity instanceof EntityPlayerMP) {
            object = (EntityPlayerMP)entity;
            for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
                entityTrackerEntry.removeFromTrackedPlayers((EntityPlayerMP)object);
            }
        }
        if ((object = this.trackedEntityHashTable.removeObject(entity.getEntityId())) != null) {
            this.trackedEntities.remove(object);
            ((EntityTrackerEntry)object).sendDestroyEntityPacketToTrackedPlayers();
        }
    }

    public void updateTrackedEntities() {
        ArrayList arrayList = Lists.newArrayList();
        for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
            entityTrackerEntry.updatePlayerList(this.theWorld.playerEntities);
            if (!entityTrackerEntry.playerEntitiesUpdated || !(entityTrackerEntry.trackedEntity instanceof EntityPlayerMP)) continue;
            arrayList.add((EntityPlayerMP)entityTrackerEntry.trackedEntity);
        }
        for (int i = 0; i < arrayList.size(); ++i) {
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)arrayList.get(i);
            for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
                if (entityTrackerEntry.trackedEntity == entityPlayerMP) continue;
                entityTrackerEntry.updatePlayerEntity(entityPlayerMP);
            }
        }
    }

    public void func_180245_a(EntityPlayerMP entityPlayerMP) {
        for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
            if (entityTrackerEntry.trackedEntity == entityPlayerMP) {
                entityTrackerEntry.updatePlayerEntities(this.theWorld.playerEntities);
                continue;
            }
            entityTrackerEntry.updatePlayerEntity(entityPlayerMP);
        }
    }

    public void sendToAllTrackingEntity(Entity entity, Packet packet) {
        EntityTrackerEntry entityTrackerEntry = this.trackedEntityHashTable.lookup(entity.getEntityId());
        if (entityTrackerEntry != null) {
            entityTrackerEntry.sendPacketToTrackedPlayers(packet);
        }
    }

    public void func_151248_b(Entity entity, Packet packet) {
        EntityTrackerEntry entityTrackerEntry = this.trackedEntityHashTable.lookup(entity.getEntityId());
        if (entityTrackerEntry != null) {
            entityTrackerEntry.func_151261_b(packet);
        }
    }

    public void removePlayerFromTrackers(EntityPlayerMP entityPlayerMP) {
        for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
            entityTrackerEntry.removeTrackedPlayerSymmetric(entityPlayerMP);
        }
    }

    public void func_85172_a(EntityPlayerMP entityPlayerMP, Chunk chunk) {
        for (EntityTrackerEntry entityTrackerEntry : this.trackedEntities) {
            if (entityTrackerEntry.trackedEntity == entityPlayerMP || entityTrackerEntry.trackedEntity.chunkCoordX != chunk.xPosition || entityTrackerEntry.trackedEntity.chunkCoordZ != chunk.zPosition) continue;
            entityTrackerEntry.updatePlayerEntity(entityPlayerMP);
        }
    }
}

