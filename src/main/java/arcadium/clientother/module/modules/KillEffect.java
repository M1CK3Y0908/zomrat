package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.AttackEvent;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.util.SoundUtil;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;

public class KillEffect extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final BooleanProperty lightning = new BooleanProperty("Lightning", true);
    public final BooleanProperty explosion = new BooleanProperty("Explosion", true);
    public final BooleanProperty blood = new BooleanProperty("Blood", true);
    public final BooleanProperty sound = new BooleanProperty("Sound", true);

    private EntityLivingBase lastTarget = null;

    public KillEffect() {
        super("KillEffect", false);
    }

    @EventTarget
    public void onAttack(AttackEvent event) {
        if (!isEnabled()) return;
        if (event.getTarget() instanceof EntityLivingBase) {
            lastTarget = (EntityLivingBase) event.getTarget();
        }
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!isEnabled() || mc.theWorld == null || lastTarget == null) return;
        if (event.getType() != EventType.PRE) return;

        boolean isDead = lastTarget.isDead || lastTarget.getHealth() <= 0 || !mc.theWorld.loadedEntityList.contains(lastTarget);

        if (isDead) {
            double x = lastTarget.posX;
            double y = lastTarget.posY;
            double z = lastTarget.posZ;

            if (lightning.getValue()) {
                EntityLightningBolt bolt = new EntityLightningBolt(mc.theWorld, x, y, z);
                mc.theWorld.addEntityToWorld((int) (-Math.random() * 100000.0), bolt);
                if (sound.getValue()) {
                    SoundUtil.playSound("ambient.weather.thunder");
                }
            }

            if (explosion.getValue()) {
                for (int i = 0; i < 15; i++) {
                    mc.theWorld.spawnParticle(EnumParticleTypes.FLAME, x + (Math.random() - 0.5) * 0.8, y + Math.random() * 1.5, z + (Math.random() - 0.5) * 0.8, (Math.random() - 0.5) * 0.2, Math.random() * 0.2, (Math.random() - 0.5) * 0.2);
                    mc.theWorld.spawnParticle(EnumParticleTypes.SMOKE_LARGE, x + (Math.random() - 0.5) * 0.8, y + Math.random() * 1.5, z + (Math.random() - 0.5) * 0.8, 0, 0.1, 0);
                }
                mc.theWorld.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, x, y + 1.0, z, 0, 0, 0);
                if (sound.getValue()) {
                    SoundUtil.playSound("random.explode");
                }
            }

            if (blood.getValue()) {
                int redstoneState = Block.getStateId(Blocks.redstone_block.getDefaultState());
                for (int i = 0; i < 40; i++) {
                    mc.theWorld.spawnParticle(EnumParticleTypes.BLOCK_CRACK, x + (Math.random() - 0.5) * 0.6, y + Math.random() * 1.6, z + (Math.random() - 0.5) * 0.6, (Math.random() - 0.5) * 0.3, Math.random() * 0.3, (Math.random() - 0.5) * 0.3, redstoneState);
                }
            }

            lastTarget = null;
        }
    }
}
