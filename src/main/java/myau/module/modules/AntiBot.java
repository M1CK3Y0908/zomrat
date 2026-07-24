package myau.module.modules;

import myau.module.Module;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.Minecraft;

public class AntiBot extends Module {
    public AntiBot() {
        super("AntiBot", false);
    }

    public static boolean isBot(EntityLivingBase entity) {
        if (entity instanceof net.minecraft.entity.monster.EntityZombie || 
            entity instanceof net.minecraft.entity.monster.EntitySkeleton ||
            entity instanceof net.minecraft.entity.monster.EntityPigZombie ||
            entity instanceof net.minecraft.entity.monster.EntitySlime ||
            entity instanceof net.minecraft.entity.monster.EntityMagmaCube ||
            entity instanceof net.minecraft.entity.monster.EntityGiantZombie ||
            entity instanceof net.minecraft.entity.monster.EntitySpider ||
            entity instanceof net.minecraft.entity.monster.EntityCaveSpider ||
            entity instanceof net.minecraft.entity.monster.EntityIronGolem ||
            entity instanceof net.minecraft.entity.monster.EntityEnderman ||
            entity instanceof net.minecraft.entity.monster.EntityBlaze ||
            entity instanceof net.minecraft.entity.monster.EntityGhast ||
            entity instanceof net.minecraft.entity.monster.EntityWitch ||
            entity instanceof net.minecraft.entity.monster.EntityCreeper ||
            entity instanceof net.minecraft.entity.monster.EntitySilverfish ||
            entity instanceof net.minecraft.entity.passive.EntityWolf ||
            entity instanceof net.minecraft.entity.passive.EntitySquid ||
            entity instanceof net.minecraft.entity.monster.EntityGuardian) {
            return false; // PvE mobs are never Watchdog bots
        }

        // Basic checks for Hypixel placeholders (only applies to players)
        if (entity instanceof net.minecraft.client.entity.EntityOtherPlayerMP) {
            if (entity.ticksExisted < 20) return true;
            if (entity.posY > Minecraft.getMinecraft().thePlayer.posY + 8.0) return true;
        }
        
        return false;
    }
}
