package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

public enum EnemyFamily {
    ZOMBIE_WOLF("Zombie Wolf Family"),
    PIGMAN("Pigman Family"),
    SKELETON("Skeleton Family"),
    SLIME("Slime / Magma Family"),
    CREEPER("Creeper Family"),
    GIANT("Giant Family"),
    DROWNED("Drowned Family"),
    GUARDIAN("Guardian Laser Family"),
    BLAZE("Blaze Family"),
    ZOMBIE_BASE("Base Zombie Family");

    private final String description;

    EnemyFamily(String description) {
        this.description = description;
    }

    public String getDescription() {
        return I18n.get(this.name() + "_FAMILY");
    }
}
