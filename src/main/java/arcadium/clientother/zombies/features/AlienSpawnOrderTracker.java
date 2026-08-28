package arcadium.clientother.zombies.features;

import arcadium.clientother.util.text.I18n;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.util.LanguageUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AlienSpawnOrderTracker {
    private static final AlienSpawnOrderTracker INSTANCE = new AlienSpawnOrderTracker();

    public static AlienSpawnOrderTracker getInstance() {
        return INSTANCE;
    }

    public enum EliteMobType {
        GOLEM("傀儡", "Golem"),
        GHAST("恶魂", "Ghast"),
        BLAZE("烈焰人", "Blaze"),
        MAGMA_CUBE("岩浆怪", "Magma"),
        SLIME("史莱姆", "Slime"),
        GIANT("巨人", "Giant");

        private final String nameCn;
        private final String nameEn;

        EliteMobType(String nameCn, String nameEn) {
            this.nameCn = nameCn;
            this.nameEn = nameEn;
        }

        public String getDisplayName() {
            return I18n.isChinese() ? nameCn : nameEn;
        }
    }

    private final List<EliteMobType> currentOrder = Collections.synchronizedList(new ArrayList<>());
    private int trackedRound = 0;

    public void onRoundUpdate(int newRound) {
        if (newRound != this.trackedRound) {
            this.trackedRound = newRound;
            reset();
        }
    }

    public void reset() {
        currentOrder.clear();
    }

    public void onEntitySpawn(Entity entity, ZombiesMap map) {
        if (map != ZombiesMap.ALIEN_ARCADIUM) return;

        EliteMobType type = matchEliteMob(entity);
        if (type != null) {
            synchronized (currentOrder) {
                if (!currentOrder.contains(type)) {
                    currentOrder.add(type);
                }
            }
        }
    }

    public List<EliteMobType> getCurrentOrder() {
        synchronized (currentOrder) {
            return new ArrayList<>(currentOrder);
        }
    }

    private EliteMobType matchEliteMob(Entity entity) {
        if (entity instanceof EntityIronGolem) {
            return EliteMobType.GOLEM;
        } else if (entity instanceof EntityGhast) {
            return EliteMobType.GHAST;
        } else if (entity instanceof EntityBlaze) {
            return EliteMobType.BLAZE;
        } else if (entity instanceof EntityMagmaCube) {
            return EliteMobType.MAGMA_CUBE;
        } else if (entity instanceof EntitySlime) {
            return EliteMobType.SLIME;
        } else if (entity instanceof EntityGiantZombie) {
            return EliteMobType.GIANT;
        }
        return null;
    }
}
