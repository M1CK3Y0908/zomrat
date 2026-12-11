/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

public class EntityDamageSourceIndirect
extends EntityDamageSource {
    private Entity indirectEntity;

    public EntityDamageSourceIndirect(String string, Entity entity, Entity entity2) {
        super(string, entity);
        this.indirectEntity = entity2;
    }

    @Override
    public Entity getSourceOfDamage() {
        return this.damageSourceEntity;
    }

    @Override
    public Entity getEntity() {
        return this.indirectEntity;
    }

    @Override
    public IChatComponent getDeathMessage(EntityLivingBase entityLivingBase) {
        IChatComponent iChatComponent = this.indirectEntity == null ? this.damageSourceEntity.getDisplayName() : this.indirectEntity.getDisplayName();
        ItemStack \u26032 = this.indirectEntity instanceof EntityLivingBase ? ((EntityLivingBase)this.indirectEntity).getHeldItem() : null;
        String \u26033 = "death.attack." + this.damageType;
        String \u26034 = \u26033 + ".item";
        if (\u26032 != null && \u26032.hasDisplayName() && StatCollector.canTranslate(\u26034)) {
            return new ChatComponentTranslation(\u26034, entityLivingBase.getDisplayName(), iChatComponent, \u26032.getChatComponent());
        }
        return new ChatComponentTranslation(\u26033, entityLivingBase.getDisplayName(), iChatComponent);
    }
}

