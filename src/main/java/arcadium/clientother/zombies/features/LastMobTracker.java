package arcadium.clientother.zombies.features;

import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.engine.ZombiesDetectionEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.List;

public class LastMobTracker {
    private static final LastMobTracker INSTANCE = new LastMobTracker();
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LastMobTracker getInstance() {
        return INSTANCE;
    }

    public EntityLivingBase getLastLivingMob() {
        if (mc.theWorld == null || mc.thePlayer == null) return null;

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        if (!data.inZombiesGame) return null;

        List<EntityLivingBase> hostileMobs = new ArrayList<>();
        for (Entity ent : mc.theWorld.loadedEntityList) {
            if (ent instanceof EntityLivingBase && !(ent instanceof EntityPlayer) && !(ent instanceof EntityArmorStand)) {
                EntityLivingBase living = (EntityLivingBase) ent;
                if (!living.isDead && living.getHealth() > 0 && isValidHostileMob(living)) {
                    hostileMobs.add(living);
                }
            }
        }

        if (hostileMobs.size() == 1 || data.zombiesLeft == 1 && hostileMobs.size() <= 2) {
            return hostileMobs.get(0);
        }

        return null;
    }

    public boolean isLastMob(Entity entity) {
        if (entity == null) return false;
        EntityLivingBase last = getLastLivingMob();
        return last != null && last.getEntityId() == entity.getEntityId();
    }

    private boolean isValidHostileMob(EntityLivingBase entity) {
        return entity instanceof EntityZombie ||
                entity instanceof EntitySkeleton ||
                entity instanceof EntitySlime ||
                entity instanceof EntityMagmaCube ||
                entity instanceof EntityBlaze ||
                entity instanceof EntityGhast ||
                entity instanceof EntityIronGolem ||
                entity instanceof EntityGiantZombie ||
                entity instanceof EntityCaveSpider ||
                entity instanceof EntityCreeper ||
                entity instanceof EntityWitch ||
                entity instanceof EntityEndermite ||
                entity instanceof EntitySilverfish ||
                (entity instanceof EntityGuardian && entity.getMaxHealth() > 30) ||
                entity instanceof EntityWolf;
    }
}
