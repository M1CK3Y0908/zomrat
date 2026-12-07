package zomrat.clientother.module.modules;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientvisual.ui.nlmenu.RagePresets;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientmisc.event.impl.MoveInputEvent;
import zomrat.clientmisc.event.impl.UpdateEvent;
import zomrat.clientother.management.RotationState;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.FloatProperty;
import zomrat.clientother.util.KeyBindUtil;
import zomrat.clientother.util.MoveUtil;
import zomrat.clientother.util.RotationUtil;
import zomrat.clientother.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Rage extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    
    public final BooleanProperty silentAim = new BooleanProperty("SilentAim", true);
    public final BooleanProperty autoFire = new BooleanProperty("AutoFire", true);
    public final BooleanProperty forceFire = new BooleanProperty("ForceFire", false);
    public final FloatProperty fireDelay = new FloatProperty("FireDelay(ms)", 100.0f, 0.0f, 1000.0f);
    public final BooleanProperty swap = new BooleanProperty("Swap", false);
    public final BooleanProperty predict = new BooleanProperty("Prediction", true);
    public final FloatProperty predictDelay = new FloatProperty("PredictDelay(ms)", 100.0f, 0.0f, 500.0f);
    public final BooleanProperty saveOne = new BooleanProperty("SaveOne", false);
    public final BooleanProperty wallCheck = new BooleanProperty("WallCheck", true);
    public final BooleanProperty movementFix = new BooleanProperty("MovementFix", true);
    public final BooleanProperty quadraticRandom = new BooleanProperty("QuadraticRandom", true);
    public final FloatProperty fov = new FloatProperty("FOV", 180.0f, 1.0f, 180.0f);
    
    // Priority and Jitter
    public final zomrat.clientother.property.properties.ModeProperty priorityMode = new zomrat.clientother.property.properties.ModeProperty("Priority", 0, new String[]{"Health", "Distance", "Crosshair"});
    public final FloatProperty aimJitter = new FloatProperty("AimJitter", 0.1f, 0.0f, 1.0f);

    // Humanized Mode
    public final BooleanProperty humanized = new BooleanProperty("Humanized", false);
    public final FloatProperty swapSpeed = new FloatProperty("SwapDelay(ms)", 80.0f, 20.0f, 500.0f);

    // Weapon Profiles
        public final FloatProperty defaultRange = new FloatProperty("globalRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty defaultSmooth = new FloatProperty("globalSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty defaultDelay = new FloatProperty("globalDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty defaultAimPos = new zomrat.clientother.property.properties.ModeProperty("globalHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty defaultPredict = new BooleanProperty("globalPrediction", true);

    public final FloatProperty pistolRange = new FloatProperty("pistolRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty pistolSmooth = new FloatProperty("pistolSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty pistolDelay = new FloatProperty("pistolDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty pistolAimPos = new zomrat.clientother.property.properties.ModeProperty("pistolHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty pistolPredict = new BooleanProperty("pistolPrediction", true);

    public final FloatProperty rifleRange = new FloatProperty("rifleRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty rifleSmooth = new FloatProperty("rifleSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty rifleDelay = new FloatProperty("rifleDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty rifleAimPos = new zomrat.clientother.property.properties.ModeProperty("rifleHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty riflePredict = new BooleanProperty("riflePrediction", true);

    public final FloatProperty shotgunRange = new FloatProperty("shotgunRange", 5.0f, 1.0f, 15.0f);
    public final FloatProperty shotgunSmooth = new FloatProperty("shotgunSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty shotgunDelay = new FloatProperty("shotgunDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty shotgunAimPos = new zomrat.clientother.property.properties.ModeProperty("shotgunHitbox", 1, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty shotgunPredict = new BooleanProperty("shotgunPrediction", true);

    public final FloatProperty flameRange = new FloatProperty("flameRange", 15.0f, 1.0f, 30.0f);
    public final FloatProperty flameSmooth = new FloatProperty("flameSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty flameDelay = new FloatProperty("flameDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty flameAimPos = new zomrat.clientother.property.properties.ModeProperty("flameHitbox", 1, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty flamePredict = new BooleanProperty("flamePrediction", true);

    public final FloatProperty soakerRange = new FloatProperty("soakerRange", 15.0f, 1.0f, 30.0f);
    public final FloatProperty soakerSmooth = new FloatProperty("soakerSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty soakerDelay = new FloatProperty("soakerDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty soakerAimPos = new zomrat.clientother.property.properties.ModeProperty("soakerHitbox", 1, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty soakerPredict = new BooleanProperty("soakerPrediction", true);

    public final FloatProperty sniperRange = new FloatProperty("sniperRange", 50.0f, 1.0f, 100.0f);
    public final FloatProperty sniperSmooth = new FloatProperty("sniperSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty sniperDelay = new FloatProperty("sniperDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty sniperAimPos = new zomrat.clientother.property.properties.ModeProperty("sniperHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty sniperPredict = new BooleanProperty("sniperPrediction", true);

    public final FloatProperty rocketRange = new FloatProperty("rocketRange", 30.0f, 1.0f, 100.0f);
    public final FloatProperty rocketSmooth = new FloatProperty("rocketSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty rocketDelay = new FloatProperty("rocketDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty rocketAimPos = new zomrat.clientother.property.properties.ModeProperty("rocketHitbox", 1, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty rocketPredict = new BooleanProperty("rocketPrediction", true);

    public final FloatProperty dartRange = new FloatProperty("dartRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty dartSmooth = new FloatProperty("dartSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty dartDelay = new FloatProperty("dartDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty dartAimPos = new zomrat.clientother.property.properties.ModeProperty("dartHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty dartPredict = new BooleanProperty("dartPrediction", true);

    public final FloatProperty rainbowRange = new FloatProperty("rainbowRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty rainbowSmooth = new FloatProperty("rainbowSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty rainbowDelay = new FloatProperty("rainbowDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty rainbowAimPos = new zomrat.clientother.property.properties.ModeProperty("rainbowHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty rainbowPredict = new BooleanProperty("rainbowPrediction", true);

    public final FloatProperty goldDiggerRange = new FloatProperty("goldDiggerRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty goldDiggerSmooth = new FloatProperty("goldDiggerSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty goldDiggerDelay = new FloatProperty("goldDiggerDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty goldDiggerAimPos = new zomrat.clientother.property.properties.ModeProperty("goldDiggerHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty goldDiggerPredict = new BooleanProperty("goldDiggerPrediction", true);

    public final FloatProperty zapperRange = new FloatProperty("zapperRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty zapperSmooth = new FloatProperty("zapperSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty zapperDelay = new FloatProperty("zapperDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty zapperAimPos = new zomrat.clientother.property.properties.ModeProperty("zapperHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty zapperPredict = new BooleanProperty("zapperPrediction", true);

    public final FloatProperty elderRange = new FloatProperty("elderRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty elderSmooth = new FloatProperty("elderSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty elderDelay = new FloatProperty("elderDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty elderAimPos = new zomrat.clientother.property.properties.ModeProperty("elderHitbox", 0, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty elderPredict = new BooleanProperty("elderPrediction", true);

    public final FloatProperty dbarrelRange = new FloatProperty("dbarrelRange", 8.0f, 1.0f, 20.0f);
    public final FloatProperty dbarrelSmooth = new FloatProperty("dbarrelSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty dbarrelDelay = new FloatProperty("dbarrelDelay", 0.0f, 0.0f, 1000.0f);
    public final zomrat.clientother.property.properties.ModeProperty dbarrelAimPos = new zomrat.clientother.property.properties.ModeProperty("dbarrelHitbox", 1, new String[]{"Head", "Body", "Legs"});
    public final BooleanProperty dbarrelPredict = new BooleanProperty("dbarrelPrediction", true);

    private EntityLivingBase target = null;
    private EntityLivingBase lastTarget = null;
    private final TimerUtil clickTimer = new TimerUtil();
    private final TimerUtil switchTimer = new TimerUtil();
    private float lastSentYaw = Float.NaN;
    private float lastSentPitch = Float.NaN;
    private net.minecraft.util.AxisAlignedBB predictedBB = null;
    private int pendingSwapSlot = -1;
    private final TimerUtil swapDelayTimer = new TimerUtil();
    private int consecutiveMisses = 0;
    private final TimerUtil missCheckTimer = new TimerUtil();

    // Velocity history for smoothed prediction (stores last 3 ticks of motion per entity)
    private final java.util.Map<Integer, double[][]> velocityHistory = new java.util.HashMap<>();
    private int lastTrackedTargetId = -1;

    public Rage() {
        super("Rage", false);
    }

    public void onDisabled() {
        RagePresets.get().invalidate();
        this.target = null;
        this.lastTarget = null;
        this.lastSentYaw = Float.NaN;
        this.lastSentPitch = Float.NaN;
        this.predictedBB = null;
        this.pendingSwapSlot = -1;
        this.consecutiveMisses = 0;
        this.velocityHistory.clear();
        this.lastTrackedTargetId = -1;
    }

    public EntityLivingBase getTarget() {
        return this.target;
    }

    /** Weapon key of the held item, used by the preset system. */
    public String getHeldWeaponKey() {
        if (mc.thePlayer == null || mc.thePlayer.getHeldItem() == null) return "global";
        return RagePresets.weaponKeyFor(mc.thePlayer.getHeldItem().getItem());
    }

    /** False when this weapon has no preset: the Global preset values are used instead. */
    private boolean hasPresetForItem(net.minecraft.item.Item item) {
        String key = RagePresets.weaponKeyFor(item);
        return !"global".equals(key) && RagePresets.get().hasPresetFor(key);
    }
        private float getActiveRange() {
        if (mc.thePlayer == null) return defaultRange.getValue();
        net.minecraft.item.ItemStack stack = mc.thePlayer.getHeldItem();
        if (stack == null) return defaultRange.getValue();
        net.minecraft.item.Item item = stack.getItem();
        if (!hasPresetForItem(item)) return defaultRange.getValue();

        if (item == net.minecraft.init.Items.wooden_hoe) return pistolRange.getValue();
        if (item == net.minecraft.init.Items.stone_hoe) return rifleRange.getValue();
        if (item == net.minecraft.init.Items.iron_hoe) return shotgunRange.getValue();
        if (item == net.minecraft.init.Items.golden_hoe) return flameRange.getValue();
        if (item == net.minecraft.init.Items.diamond_hoe) return soakerRange.getValue();
        if (item == net.minecraft.init.Items.wooden_shovel) return sniperRange.getValue();
        if (item == net.minecraft.init.Items.stone_shovel) return rocketRange.getValue();
        if (item == net.minecraft.init.Items.iron_shovel) return dartRange.getValue();
        if (item == net.minecraft.init.Items.golden_shovel) return rainbowRange.getValue();
        if (item == net.minecraft.init.Items.golden_pickaxe) return goldDiggerRange.getValue();
        if (item == net.minecraft.init.Items.diamond_pickaxe) return zapperRange.getValue();
        if (item == net.minecraft.init.Items.shears) return elderRange.getValue();
        if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelRange.getValue();
        return defaultRange.getValue();
    }
        private float getActiveSmooth() {
        if (!this.humanized.getValue()) return 0.0f;
        if (mc.thePlayer == null) return defaultSmooth.getValue();
        net.minecraft.item.ItemStack stack = mc.thePlayer.getHeldItem();
        if (stack == null) return defaultSmooth.getValue();
        net.minecraft.item.Item item = stack.getItem();
        if (!hasPresetForItem(item)) return defaultSmooth.getValue();

        if (item == net.minecraft.init.Items.wooden_hoe) return pistolSmooth.getValue();
        if (item == net.minecraft.init.Items.stone_hoe) return rifleSmooth.getValue();
        if (item == net.minecraft.init.Items.iron_hoe) return shotgunSmooth.getValue();
        if (item == net.minecraft.init.Items.golden_hoe) return flameSmooth.getValue();
        if (item == net.minecraft.init.Items.diamond_hoe) return soakerSmooth.getValue();
        if (item == net.minecraft.init.Items.wooden_shovel) return sniperSmooth.getValue();
        if (item == net.minecraft.init.Items.stone_shovel) return rocketSmooth.getValue();
        if (item == net.minecraft.init.Items.iron_shovel) return dartSmooth.getValue();
        if (item == net.minecraft.init.Items.golden_shovel) return rainbowSmooth.getValue();
        if (item == net.minecraft.init.Items.golden_pickaxe) return goldDiggerSmooth.getValue();
        if (item == net.minecraft.init.Items.diamond_pickaxe) return zapperSmooth.getValue();
        if (item == net.minecraft.init.Items.shears) return elderSmooth.getValue();
        if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelSmooth.getValue();
        return defaultSmooth.getValue();
    }
        private float getActiveDelay() {
        if (mc.thePlayer == null) return defaultDelay.getValue();
        net.minecraft.item.ItemStack stack = mc.thePlayer.getHeldItem();
        if (stack == null) return defaultDelay.getValue();
        net.minecraft.item.Item item = stack.getItem();
        if (!hasPresetForItem(item)) return defaultDelay.getValue();

        if (item == net.minecraft.init.Items.wooden_hoe) return pistolDelay.getValue();
        if (item == net.minecraft.init.Items.stone_hoe) return rifleDelay.getValue();
        if (item == net.minecraft.init.Items.iron_hoe) return shotgunDelay.getValue();
        if (item == net.minecraft.init.Items.golden_hoe) return flameDelay.getValue();
        if (item == net.minecraft.init.Items.diamond_hoe) return soakerDelay.getValue();
        if (item == net.minecraft.init.Items.wooden_shovel) return sniperDelay.getValue();
        if (item == net.minecraft.init.Items.stone_shovel) return rocketDelay.getValue();
        if (item == net.minecraft.init.Items.iron_shovel) return dartDelay.getValue();
        if (item == net.minecraft.init.Items.golden_shovel) return rainbowDelay.getValue();
        if (item == net.minecraft.init.Items.golden_pickaxe) return goldDiggerDelay.getValue();
        if (item == net.minecraft.init.Items.diamond_pickaxe) return zapperDelay.getValue();
        if (item == net.minecraft.init.Items.shears) return elderDelay.getValue();
        if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelDelay.getValue();
        return defaultDelay.getValue();
    }
    private double getActiveAimHeight() {
        String aimPos = getActiveAimPosString();
        if (aimPos.equalsIgnoreCase("Head")) return 0.85;
        if (aimPos.equalsIgnoreCase("Legs")) return 0.2;
        return 0.5; // Body
    }

    private String getActiveAimPosString() {
        if (mc.thePlayer == null) return defaultAimPos.getModeString();
        net.minecraft.item.ItemStack stack = mc.thePlayer.getHeldItem();
        if (stack == null) return defaultAimPos.getModeString();
        net.minecraft.item.Item item = stack.getItem();
        if (!hasPresetForItem(item)) return defaultAimPos.getModeString();

        if (item == net.minecraft.init.Items.wooden_hoe) return pistolAimPos.getModeString();
        if (item == net.minecraft.init.Items.stone_hoe) return rifleAimPos.getModeString();
        if (item == net.minecraft.init.Items.iron_hoe) return shotgunAimPos.getModeString();
        if (item == net.minecraft.init.Items.golden_hoe) return flameAimPos.getModeString();
        if (item == net.minecraft.init.Items.diamond_hoe) return soakerAimPos.getModeString();
        if (item == net.minecraft.init.Items.wooden_shovel) return sniperAimPos.getModeString();
        if (item == net.minecraft.init.Items.stone_shovel) return rocketAimPos.getModeString();
        if (item == net.minecraft.init.Items.iron_shovel) return dartAimPos.getModeString();
        if (item == net.minecraft.init.Items.golden_shovel) return rainbowAimPos.getModeString();
        if (item == net.minecraft.init.Items.golden_pickaxe) return goldDiggerAimPos.getModeString();
        if (item == net.minecraft.init.Items.diamond_pickaxe) return zapperAimPos.getModeString();
        if (item == net.minecraft.init.Items.shears) return elderAimPos.getModeString();
        if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelAimPos.getModeString();
        return defaultAimPos.getModeString();
    }

        private boolean getActivePredict() {
        if (mc.thePlayer == null) return defaultPredict.getValue();
        net.minecraft.item.ItemStack stack = mc.thePlayer.getHeldItem();
        if (stack == null) return defaultPredict.getValue();
        net.minecraft.item.Item item = stack.getItem();
        if (!hasPresetForItem(item)) return defaultPredict.getValue();

        if (item == net.minecraft.init.Items.wooden_hoe) return pistolPredict.getValue();
        if (item == net.minecraft.init.Items.stone_hoe) return riflePredict.getValue();
        if (item == net.minecraft.init.Items.iron_hoe) return shotgunPredict.getValue();
        if (item == net.minecraft.init.Items.golden_hoe) return flamePredict.getValue();
        if (item == net.minecraft.init.Items.diamond_hoe) return soakerPredict.getValue();
        if (item == net.minecraft.init.Items.wooden_shovel) return sniperPredict.getValue();
        if (item == net.minecraft.init.Items.stone_shovel) return rocketPredict.getValue();
        if (item == net.minecraft.init.Items.iron_shovel) return dartPredict.getValue();
        if (item == net.minecraft.init.Items.golden_shovel) return rainbowPredict.getValue();
        if (item == net.minecraft.init.Items.golden_pickaxe) return goldDiggerPredict.getValue();
        if (item == net.minecraft.init.Items.diamond_pickaxe) return zapperPredict.getValue();
        if (item == net.minecraft.init.Items.shears) return elderPredict.getValue();
        if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelPredict.getValue();
        return defaultPredict.getValue();
    }
    private float getMaxAvailableRange() {
        if (!this.swap.getValue()) return getActiveRange();
        
        float maxRange = getActiveRange();
        int[] targetSlots = {1, 2, 3};
        for (int slot : targetSlots) {
            net.minecraft.item.ItemStack stack = mc.thePlayer.inventory.mainInventory[slot];
            if (isGun(stack)) {
                float r = getRangeForSlot(slot);
                if (r > maxRange) {
                    maxRange = r;
                }
            }
        }
        return maxRange;
    }

    private boolean isValidTarget(EntityLivingBase entity) {
        if (entity.deathTime > 0 || entity.isDead || entity.getHealth() <= 0) return false;
        if (mc.thePlayer.getDistanceToEntity(entity) > getMaxAvailableRange()) return false;
        
        // Filter invisible Wither entities
        if (entity instanceof EntityWither && entity.isInvisible()) {
            return false;
        }

        // Entity checks for valid mob types
        if (!(entity instanceof EntityZombie || entity instanceof EntitySkeleton || entity instanceof EntityIronGolem || 
              entity instanceof EntitySlime || entity instanceof EntityMagmaCube || entity instanceof EntityGiantZombie || 
              entity instanceof EntityWolf || entity instanceof EntityPigZombie || entity instanceof EntitySpider || 
              entity instanceof EntityCaveSpider || entity instanceof EntityEnderman || entity instanceof EntitySilverfish || 
              entity instanceof EntityEndermite || entity instanceof EntityBlaze || entity instanceof EntityWither || 
              entity instanceof EntityGhast || entity instanceof EntityWitch || entity instanceof EntityCreeper || 
              entity instanceof EntityGuardian || entity instanceof EntitySquid)) {
            return false;
        }

        // FOV Check
        if (RotationUtil.angleToEntity(entity) > Math.min(180.0f, Math.max(1.0f, this.fov.getValue()))) {
            return false;
        }

        return isVisible(entity);
    }

    private boolean isVisible(EntityLivingBase entity) {
        if (!this.wallCheck.getValue()) return true;
        
        // Quick vanilla check first (eye-to-eye)
        if (mc.thePlayer.canEntityBeSeen(entity)) return true;
        
        // 8-point bounding box corner check + center + top
        net.minecraft.util.AxisAlignedBB bb = entity.getEntityBoundingBox();
        net.minecraft.util.Vec3 playerEyes = mc.thePlayer.getPositionEyes(1.0f);
        
        // Shrink BB slightly inward (0.05) to avoid edge-case false positives on adjacent blocks
        double shrink = 0.05;
        double x1 = bb.minX + shrink, x2 = bb.maxX - shrink;
        double y1 = bb.minY + shrink, y2 = bb.maxY - shrink;
        double z1 = bb.minZ + shrink, z2 = bb.maxZ - shrink;
        double cx = (x1 + x2) / 2.0, cy = (y1 + y2) / 2.0, cz = (z1 + z2) / 2.0;
        
        // Test 10 points: center, top-center, and 8 corners
        net.minecraft.util.Vec3[] testPoints = {
            new net.minecraft.util.Vec3(cx, cy, cz),       // Center mass
            new net.minecraft.util.Vec3(cx, y2, cz),       // Top center (head)
            new net.minecraft.util.Vec3(x1, y1, z1),       // Bottom corners
            new net.minecraft.util.Vec3(x1, y1, z2),
            new net.minecraft.util.Vec3(x2, y1, z1),
            new net.minecraft.util.Vec3(x2, y1, z2),
            new net.minecraft.util.Vec3(x1, y2, z1),       // Top corners
            new net.minecraft.util.Vec3(x1, y2, z2),
            new net.minecraft.util.Vec3(x2, y2, z1),
            new net.minecraft.util.Vec3(x2, y2, z2),
        };
        
        for (net.minecraft.util.Vec3 point : testPoints) {
            if (canTraceReach(playerEyes, point)) return true;
        }
        
        return false;
    }

    private boolean canTraceReach(net.minecraft.util.Vec3 start, net.minecraft.util.Vec3 end) {
        // We need fresh Vec3 objects each call because rayTraceBlocks mutates them internally
        net.minecraft.util.Vec3 s = new net.minecraft.util.Vec3(start.xCoord, start.yCoord, start.zCoord);
        net.minecraft.util.Vec3 e = new net.minecraft.util.Vec3(end.xCoord, end.yCoord, end.zCoord);
        MovingObjectPosition mop = mc.theWorld.rayTraceBlocks(s, e, false, true, false);
        if (mop == null) return true; // Clear line of sight
        
        if (mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            net.minecraft.block.Block block = mc.theWorld.getBlockState(mop.getBlockPos()).getBlock();
            if (isPenetrableBlock(block)) {
                // Continue the raytrace from the hit point to the target
                // This handles shooting through multiple thin blocks (e.g., double glass panes)
                double dx = end.xCoord - mop.hitVec.xCoord;
                double dy = end.yCoord - mop.hitVec.yCoord;
                double dz = end.zCoord - mop.hitVec.zCoord;
                double remainDist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (remainDist < 0.1) return true; // Close enough
                // Nudge past the block by 0.1 blocks
                double nudge = 0.1 / remainDist;
                net.minecraft.util.Vec3 nextStart = new net.minecraft.util.Vec3(
                    mop.hitVec.xCoord + dx * nudge,
                    mop.hitVec.yCoord + dy * nudge,
                    mop.hitVec.zCoord + dz * nudge
                );
                return canTraceReach(nextStart, end);
            }
        }
        return false;
    }

    private boolean isPenetrableBlock(net.minecraft.block.Block block) {
        return block instanceof net.minecraft.block.BlockGlass ||
               block instanceof net.minecraft.block.BlockStainedGlass ||
               block instanceof net.minecraft.block.BlockPane ||
               block instanceof net.minecraft.block.BlockFence ||
               block instanceof net.minecraft.block.BlockWall ||
               block instanceof net.minecraft.block.BlockWeb ||
               block instanceof net.minecraft.block.BlockTallGrass ||
               block instanceof net.minecraft.block.BlockBush ||
               block instanceof net.minecraft.block.BlockLeaves ||
               block instanceof net.minecraft.block.BlockVine ||
               block instanceof net.minecraft.block.BlockLadder ||
               block instanceof net.minecraft.block.BlockTorch ||
               block instanceof net.minecraft.block.BlockSign ||
               block instanceof net.minecraft.block.BlockSlab ||
               block instanceof net.minecraft.block.BlockStairs ||
               block instanceof net.minecraft.block.BlockCarpet;
    }

    private EntityLivingBase getBestTarget() {
        List<EntityLivingBase> validEntities = mc.theWorld.loadedEntityList.stream()
                .filter(e -> e instanceof EntityLivingBase)
                .map(e -> (EntityLivingBase) e)
                .filter(this::isValidTarget)
                .sorted(Comparator.comparingDouble(this::getTargetScore).reversed()) // Highest score first
                .collect(Collectors.toList());

        if (validEntities.isEmpty()) return null;

        if (this.saveOne.getValue()) {
            if (zomrat.clientother.zombies.features.LastMobTracker.getInstance().getLastLivingMob() != null) {
                validEntities.removeIf(e -> zomrat.clientother.zombies.features.LastMobTracker.getInstance().isLastMob(e));
                if (validEntities.isEmpty()) return null;
            } else {
                long zombieCount = validEntities.stream().filter(e -> e instanceof EntityZombie).count();
                if (zombieCount == 1 && validEntities.size() == 1) {
                    return null; // Save the last one
                }
            }
        }

        return validEntities.get(0);
    }

    private double getTargetScore(EntityLivingBase entity) {
        double score = 0.0;
        
        String mode = this.priorityMode.getModeString();
        
        if (mode.equalsIgnoreCase("Health")) {
            // Priority: Health -> Distance -> Threat
            double health = entity.getHealth();
            score += Math.max(0, 100.0 - health * 2.0); // Max 100 pts for 0 health
            double distance = mc.thePlayer.getDistanceToEntity(entity);
            score += Math.max(0, 50.0 - distance);
        } else if (mode.equalsIgnoreCase("Crosshair")) {
            // Priority: Angle to Crosshair -> Distance
            float angle = RotationUtil.angleToEntity(entity);
            // Smaller angle = higher score (Max 200 pts for 0 angle)
            score += Math.max(0, 200.0 - angle);
            double distance = mc.thePlayer.getDistanceToEntity(entity);
            score += Math.max(0, 50.0 - distance);
        } else {
            // Default/Distance
            double distance = mc.thePlayer.getDistanceToEntity(entity);
            score += Math.max(0, 100.0 - distance * 2.0);
        }
        
        // High Threat (Baby Zombies, Bosses) get massive priority in ALL modes
        if (entity instanceof EntityZombie && entity.isChild()) {
            score += 300.0; // Baby zombies are fast and hard to hit, kill them ASAP
        } else if (entity instanceof EntityWolf || entity instanceof EntitySilverfish || entity instanceof EntityEndermite) {
            score += 150.0; // Fast small enemies
        } else if (entity instanceof EntityWither || entity instanceof EntityGiantZombie || entity instanceof EntityIronGolem) {
            score += 500.0; // Bosses/Mini-bosses have maximum priority
        }
        
        return score;
    }

    private double getManualPredictionFactor() {
        double pingMs = 0;
        if (mc.getNetHandler() != null && mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()) != null) {
            pingMs = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()).getResponseTime();
        }
        // Total prediction delay = Network Ping + Manual Predict Delay
        double totalDelayMs = pingMs + this.predictDelay.getValue();
        // Convert total delay (ms) to tick count: ms / 50.0 = ticks
        return Math.max(0, totalDelayMs / 50.0);
    }

    private double predictedX, predictedY, predictedZ;

    private boolean isHoldingWeapon() {
        net.minecraft.item.ItemStack heldItem = mc.thePlayer.getHeldItem();
        if (heldItem == null) return false;
        net.minecraft.item.Item item = heldItem.getItem();
        return item == net.minecraft.init.Items.wooden_hoe ||
               item == net.minecraft.init.Items.stone_hoe ||
               item == net.minecraft.init.Items.iron_hoe ||
               item == net.minecraft.init.Items.golden_hoe ||
               item == net.minecraft.init.Items.diamond_hoe ||
               item == net.minecraft.init.Items.wooden_shovel ||
               item == net.minecraft.init.Items.stone_shovel ||
               item == net.minecraft.init.Items.iron_shovel ||
               item == net.minecraft.init.Items.golden_shovel ||
               item == net.minecraft.init.Items.golden_pickaxe ||
               item == net.minecraft.init.Items.diamond_pickaxe ||
               item == net.minecraft.init.Items.shears ||
               item == net.minecraft.init.Items.flint_and_steel;
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || !isHoldingWeapon()) return;

        if (event.getType() == EventType.PRE) {
            if (this.pendingSwapSlot != -1) {
                if (this.swapDelayTimer.hasTimeElapsed(this.swapSpeed.getValue().longValue())) {
                    int keyCode = mc.gameSettings.keyBindsHotbar[this.pendingSwapSlot].getKeyCode();
                    zomrat.clientother.util.KeyBindUtil.pressKeyOnce(keyCode);
                    mc.thePlayer.inventory.currentItem = this.pendingSwapSlot;
                    this.pendingSwapSlot = -1;
                }
            }

            EntityLivingBase newTarget = getBestTarget();
            
            if (newTarget != this.lastTarget) {
                // If there's a new target, keep target null while we wait for switch delay to finish.
                // This lets the crosshair smoothly transition to the new target.
                if (this.lastTarget == null || switchTimer.hasTimeElapsed((long) getActiveDelay())) {
                    this.target = newTarget;
                    this.lastTarget = newTarget;
                    switchTimer.reset();
                } else {
                    this.target = null; // Don't snap back to dead/old target during delay
                }
            } else {
                this.target = newTarget;
            }

            if (this.swap.getValue()) {
                doSwapLogic(false);
            }

            if (this.target != null) {
                net.minecraft.util.AxisAlignedBB bb = this.target.getEntityBoundingBox();
                double width = bb.maxX - bb.minX;
                double height = bb.maxY - bb.minY;
                double depth = bb.maxZ - bb.minZ;

                // === Advanced Prediction ===
                boolean isBaby = (this.target instanceof EntityZombie && this.target.isChild()) || height < 1.0;
                double predX = 0, predZ = 0, predY = 0;
                if (getActivePredict()) {
                    double predFactor = getManualPredictionFactor();
                    double rawMX = this.target.posX - this.target.lastTickPosX;
                    double rawMZ = this.target.posZ - this.target.lastTickPosZ;
                    double rawMY = this.target.posY - this.target.lastTickPosY;
                    double rawSpeed = Math.sqrt(rawMX * rawMX + rawMZ * rawMZ);

                    // Teleport / lag spike protection
                    if (rawSpeed > 1.0) { rawMX = 0; rawMZ = 0; rawMY = 0; rawSpeed = 0; }

                    // 3-tick velocity smoothing
                    int eid = this.target.getEntityId();
                    if (eid != lastTrackedTargetId) {
                        velocityHistory.clear();
                        lastTrackedTargetId = eid;
                    }
                    double[][] hist = velocityHistory.computeIfAbsent(eid, k -> new double[3][3]);
                    // Shift history: [2] = oldest, [0] = newest
                    System.arraycopy(hist[1], 0, hist[2], 0, 3);
                    System.arraycopy(hist[0], 0, hist[1], 0, 3);
                    hist[0][0] = rawMX; hist[0][1] = rawMZ; hist[0][2] = rawMY;

                    // Weighted average: newest tick gets most weight (50%, 30%, 20%)
                    double avgMX = hist[0][0] * 0.5 + hist[1][0] * 0.3 + hist[2][0] * 0.2;
                    double avgMZ = hist[0][1] * 0.5 + hist[1][1] * 0.3 + hist[2][1] * 0.2;
                    double avgMY = hist[0][2] * 0.5 + hist[1][2] * 0.3 + hist[2][2] * 0.2;

                    // Speed-adaptive boost for fast movers
                    double avgSpeed = Math.sqrt(avgMX * avgMX + avgMZ * avgMZ);
                    double speedBoost = avgSpeed > 0.15 ? 1.0 + (avgSpeed - 0.15) * 1.5 : 1.0;

                    predX = avgMX * predFactor * speedBoost;
                    predZ = avgMZ * predFactor * speedBoost;
                    // Gravity compensation: if entity is falling, predict Y drop
                    // MC gravity = -0.08 per tick, drag = 0.98
                    if (!this.target.onGround) {
                        predY = avgMY * predFactor - 0.08 * predFactor * predFactor * 0.5;
                    }

                    // Collision-aware prediction: clamp predicted position to valid space
                    double futureX = this.target.posX + predX;
                    double futureZ = this.target.posZ + predZ;
                    double futureY = this.target.posY + predY;
                    // Raytrace from entity current pos to predicted pos
                    net.minecraft.util.Vec3 from = new net.minecraft.util.Vec3(this.target.posX, this.target.posY + height * 0.5, this.target.posZ);
                    net.minecraft.util.Vec3 to = new net.minecraft.util.Vec3(futureX, futureY + height * 0.5, futureZ);
                    MovingObjectPosition wallHit = mc.theWorld.rayTraceBlocks(from, to, false, true, false);
                    if (wallHit != null && wallHit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        // Clamp prediction to just before the wall
                        predX = wallHit.hitVec.xCoord - this.target.posX;
                        predZ = wallHit.hitVec.zCoord - this.target.posZ;
                        // Pull back slightly from the wall (0.3 blocks)
                        double hitDist = Math.sqrt(predX * predX + predZ * predZ);
                        if (hitDist > 0.3) {
                            double scale = (hitDist - 0.3) / hitDist;
                            predX *= scale;
                            predZ *= scale;
                        } else {
                            predX = 0;
                            predZ = 0;
                        }
                    }
                }

                // === High-Speed Targeting ===
                // Calculate entity speed for dynamic aim adjustments
                double entitySpeed = Math.sqrt(
                    Math.pow(this.target.posX - this.target.lastTickPosX, 2) +
                    Math.pow(this.target.posZ - this.target.lastTickPosZ, 2)
                );
                boolean isHighSpeed = entitySpeed > 0.15;

                double targetX, targetY, targetZ;

                // === Predicted Bounding Box ===
                double pbMinX = bb.minX + predX;
                double pbMaxX = bb.maxX + predX;
                double pbMinZ = bb.minZ + predZ;
                double pbMaxZ = bb.maxZ + predZ;
                double pbMinY = bb.minY + predY;
                double pbMaxY = bb.maxY + predY;
                this.predictedBB = new net.minecraft.util.AxisAlignedBB(pbMinX, pbMinY, pbMinZ, pbMaxX, pbMaxY, pbMaxZ);

                if (isHighSpeed) {
                    // Nearest-Point-on-Bounding-Box aiming for fast entities:
                    // Instead of aiming at center, aim at the point on the hitbox
                    // closest to the current aim direction. This minimizes rotation distance.
                    double playerEyeX = mc.thePlayer.posX;
                    double playerEyeY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
                    double playerEyeZ = mc.thePlayer.posZ;

                    // Clamp player eye position to the predicted BB to find nearest point
                    targetX = Math.max(pbMinX, Math.min(playerEyeX, pbMaxX));
                    targetZ = Math.max(pbMinZ, Math.min(playerEyeZ, pbMaxZ));

                    // Dynamic aim height — baby entities need much lower aim point
                    if (isBaby) {
                        // Aim at 35% of height (body center) for small entities
                        targetY = pbMinY + height * 0.35;
                    } else {
                        targetY = pbMinY + height * 0.8;
                    }

                    // For extremely fast entities, expand the aim zone slightly toward center
                    // This creates a "magnetic" effect that improves hit rate
                    if (entitySpeed > 0.25) {
                        double centerX = (pbMinX + pbMaxX) / 2.0;
                        double centerZ = (pbMinZ + pbMaxZ) / 2.0;
                        double magnetStrength = Math.min(0.4, (entitySpeed - 0.25) * 2.0);
                        targetX = targetX + (centerX - targetX) * magnetStrength;
                        targetZ = targetZ + (centerZ - targetZ) * magnetStrength;
                    }
                } else {
                    // Normal targeting: use per-weapon aim position
                    targetX = bb.minX + width / 2.0 + predX;
                    if (isBaby) {
                        // Aim at 35% of height (body center) for baby zombies
                        // Their hitbox is very short so we need a low multiplier
                        targetY = bb.minY + height * 0.35 + predY;
                    } else {
                        targetY = bb.minY + height * getActiveAimHeight() + predY;
                    }
                    targetZ = bb.minZ + depth / 2.0 + predZ;
                }

                if (this.quadraticRandom.getValue()) {
                    int id = this.target.getEntityId();
                    double randX = Math.sin(id * 31.4159) * 0.8;
                    double randY = Math.cos(id * 27.1828) * 0.8;
                    double randZ = Math.sin(id * 16.1803) * 0.8;
                    double spreadScale = 0.25;
                    double spreadScaleY = 0.06;
                    targetX += randX * (width * spreadScale);
                    targetY += randY * (height * spreadScaleY);
                    targetZ += randZ * (width * spreadScale);
                }

                // Dynamic Aim Jitter (Human-like noise)
                float jitter = this.aimJitter.getValue();
                if (jitter > 0) {
                    long time = System.currentTimeMillis();
                    // Generate smooth noise based on time and entity ID
                    double noiseX = Math.sin(time / 150.0 + this.target.getEntityId()) * 
                                    Math.cos(time / 200.0);
                    double noiseY = Math.cos(time / 170.0 - this.target.getEntityId()) * 
                                    Math.sin(time / 230.0);
                    double noiseZ = Math.sin(time / 160.0 + this.target.getEntityId() * 2) * 
                                    Math.cos(time / 210.0);
                    
                    // Scale noise by hitbox size and jitter setting (max 20% of width)
                    targetX += noiseX * (width * 0.2 * jitter);
                    targetY += noiseY * (height * 0.1 * jitter);
                    targetZ += noiseZ * (width * 0.2 * jitter);
                    
                    // Clamp back to bounding box to prevent missing due to jitter
                    targetX = Math.max(bb.minX, Math.min(bb.maxX, targetX));
                    targetY = Math.max(bb.minY, Math.min(bb.maxY, targetY));
                    targetZ = Math.max(bb.minZ, Math.min(bb.maxZ, targetZ));
                }

                this.predictedX = targetX;
                this.predictedY = targetY;
                this.predictedZ = targetZ;

                float currentYaw = mc.thePlayer.rotationYaw;
                float currentPitch = mc.thePlayer.rotationPitch;
                if (this.silentAim.getValue() && zomrat.clientother.management.RotationState.isActived()) {
                    currentYaw = zomrat.clientother.management.RotationState.getRotationYawHead();
                    currentPitch = zomrat.clientother.management.RotationState.getRotationPitch();
                }

                // After consecutive misses, force instant snap (override smooth to 0)
                float effectiveSmooth = getActiveSmooth();
                if (this.consecutiveMisses >= 2) {
                    effectiveSmooth = 0.0f;
                }

                float[] rotations = RotationUtil.getRotationsTo(targetX, targetY, targetZ, currentYaw, currentPitch, 180.0f, effectiveSmooth);
                float yaw = rotations[0];
                float pitch = rotations[1];

                if (this.silentAim.getValue()) {
                    // Initialize lastSentYaw and lastSentPitch on first use
                    if (Float.isNaN(this.lastSentYaw)) {
                        this.lastSentYaw = mc.thePlayer.rotationYaw;
                    }
                    if (Float.isNaN(this.lastSentPitch)) {
                        this.lastSentPitch = mc.thePlayer.rotationPitch;
                    }

                    // Sync body rotation on large yaw changes for natural appearance
                    float yawDelta = net.minecraft.util.MathHelper.wrapAngleTo180_float(yaw - this.lastSentYaw);
                    if (Math.abs(yawDelta) > 45.0f) {
                        mc.thePlayer.renderYawOffset = yaw;
                        mc.thePlayer.prevRenderYawOffset = this.lastSentYaw;
                    }

                    this.lastSentYaw = yaw;
                    this.lastSentPitch = pitch;
                    event.setRotation(yaw, pitch, 1);
                    if (this.movementFix.getValue()) {
                        event.setPervRotation(yaw, 1);
                    }
                } else {
                    mc.thePlayer.rotationYaw = yaw;
                    mc.thePlayer.rotationPitch = pitch;
                    this.lastSentYaw = yaw;
                    this.lastSentPitch = pitch;
                }
            } else {
                // No target - track real camera yaw for smooth transition when target appears
                this.lastSentYaw = mc.thePlayer.rotationYaw;
                this.lastSentPitch = mc.thePlayer.rotationPitch;
                this.predictedBB = null;
            }
        } else if (event.getType() == EventType.POST) {
            if (this.target != null && this.autoFire.getValue() && this.predictedBB != null) {
                // Use the rotations we just calculated/sent
                float currentYaw = this.lastSentYaw;
                float currentPitch = this.lastSentPitch;

                if (Float.isNaN(currentYaw) || Float.isNaN(currentPitch)) return;

                // Wall check: verify line of sight to target center regardless of mode
                net.minecraft.util.Vec3 eyePos = mc.thePlayer.getPositionEyes(1.0f);
                double targetCenterX = (this.predictedBB.minX + this.predictedBB.maxX) / 2.0;
                double targetCenterY = (this.predictedBB.minY + this.predictedBB.maxY) / 2.0;
                double targetCenterZ = (this.predictedBB.minZ + this.predictedBB.maxZ) / 2.0;
                net.minecraft.util.Vec3 targetCenter = new net.minecraft.util.Vec3(targetCenterX, targetCenterY, targetCenterZ);
                
                if (this.wallCheck.getValue() && !canTraceReach(eyePos, targetCenter)) {
                    return; // Wall blocks the shot, don't fire in any mode
                }

                boolean shouldFire = false;
                if (this.forceFire.getValue()) {
                    // ForceFire: ignore hit-rate (rayTrace on BB), just fire if walls are clear
                    shouldFire = true;
                } else {
                    // Normal mode: require crosshair to actually intersect the predicted bounding box
                    MovingObjectPosition hit = zomrat.clientother.util.RotationUtil.rayTrace(this.predictedBB, currentYaw, currentPitch, getActiveRange());
                    if (hit != null) {
                        shouldFire = true;
                    }
                }

                if (shouldFire) {
                    if (clickTimer.hasTimeElapsed(this.fireDelay.getValue().longValue())) {
                        
                        ((zomrat.clientmain.mixin.IAccessorMinecraft) mc).callRightClickMouse();
                        
                        clickTimer.reset();
                        this.consecutiveMisses = 0; // Reset miss counter on successful fire
                        
                        if (this.swap.getValue()) {
                            doSwapLogic(true);
                        }
                    }
                } else {
                    // Miss detection: crosshair not on target, increment miss counter
                    if (missCheckTimer.hasTimeElapsed(200L)) {
                        this.consecutiveMisses++;
                        missCheckTimer.reset();
                    }
                }
            }
        }
    }

    @EventTarget
    public void onMove(MoveInputEvent event) {
        if (!this.isEnabled() || !this.movementFix.getValue() || !this.silentAim.getValue() || this.target == null) return;
        if (Float.isNaN(this.lastSentYaw)) return;
        if (zomrat.clientother.management.RotationState.isActived()) {
            MoveUtil.fixStrafe(this.lastSentYaw);
        }
    }

    private boolean isGun(ItemStack stack) {
        if (stack == null) return false;
        net.minecraft.item.Item item = stack.getItem();
        return item instanceof net.minecraft.item.ItemHoe || 
               item instanceof net.minecraft.item.ItemPickaxe || 
               item instanceof net.minecraft.item.ItemSpade ||
               item == net.minecraft.init.Items.shears ||
               item == net.minecraft.init.Items.flint_and_steel;
    }
    
    private float getRangeForSlot(int slot) {
        if (mc.thePlayer == null) return defaultRange.getValue();
        net.minecraft.item.ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
        if (stack == null) return defaultRange.getValue();
        net.minecraft.item.Item item = stack.getItem();
        if (!hasPresetForItem(item)) return defaultRange.getValue();

        if (item == net.minecraft.init.Items.wooden_hoe) return pistolRange.getValue();
        if (item == net.minecraft.init.Items.stone_hoe) return rifleRange.getValue();
        if (item == net.minecraft.init.Items.iron_hoe) return shotgunRange.getValue();
        if (item == net.minecraft.init.Items.golden_hoe) return flameRange.getValue();
        if (item == net.minecraft.init.Items.diamond_hoe) return soakerRange.getValue();
        if (item == net.minecraft.init.Items.wooden_shovel) return sniperRange.getValue();
        if (item == net.minecraft.init.Items.stone_shovel) return rocketRange.getValue();
        if (item == net.minecraft.init.Items.iron_shovel) return dartRange.getValue();
        if (item == net.minecraft.init.Items.golden_shovel) return rainbowRange.getValue();
        if (item == net.minecraft.init.Items.golden_pickaxe) return goldDiggerRange.getValue();
        if (item == net.minecraft.init.Items.diamond_pickaxe) return zapperRange.getValue();
        if (item == net.minecraft.init.Items.shears) return elderRange.getValue();
        if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelRange.getValue();
        return defaultRange.getValue();
    }

    private void doSwapLogic(boolean isAfterFire) {
        if (this.target == null) return;

        double targetDist = mc.thePlayer.getDistanceToEntity(this.target);
        int currentSlot = mc.thePlayer.inventory.currentItem;

        boolean outOfAmmo = (mc.thePlayer.experienceLevel <= 0);
        float currentRange = getRangeForSlot(currentSlot);
        boolean outOfRange = (targetDist > currentRange);

        // If not after fire, only swap if forced by ammo or out of range
        if (!isAfterFire && !outOfAmmo && !outOfRange) {
            return;
        }

        int[] targetSlots = {1, 2, 3}; // slots 2, 3, 4 (0-indexed 1, 2, 3)
        int currentIndex = -1;
        for (int i = 0; i < targetSlots.length; i++) {
            if (targetSlots[i] == currentSlot) {
                currentIndex = i;
                break;
            }
        }

        int bestSlot = -1;
        
        // Cycle through next weapons in the hotbar (DPS Cycle)
        for (int i = 1; i <= targetSlots.length; i++) {
            int nextIndex = (currentIndex == -1) ? 0 : (currentIndex + i) % targetSlots.length;
            int checkSlot = targetSlots[nextIndex];

            if (checkSlot == currentSlot) continue;

            ItemStack stack = mc.thePlayer.inventory.mainInventory[checkSlot];
            if (!isGun(stack)) continue;

            float slotRange = getRangeForSlot(checkSlot);
            if (slotRange >= targetDist) {
                bestSlot = checkSlot;
                break;
            }
        }

        // If out of ammo and no other gun covers the distance, fallback to ANY gun just to switch
        if (outOfAmmo && bestSlot == -1) {
            for (int i = 1; i <= targetSlots.length; i++) {
                int nextIndex = (currentIndex == -1) ? 0 : (currentIndex + i) % targetSlots.length;
                int checkSlot = targetSlots[nextIndex];
                if (checkSlot == currentSlot) continue;
                ItemStack stack = mc.thePlayer.inventory.mainInventory[checkSlot];
                if (isGun(stack)) {
                    bestSlot = checkSlot;
                    break;
                }
            }
        }

        if (bestSlot != -1 && this.pendingSwapSlot == -1) {
            this.pendingSwapSlot = bestSlot;
            this.swapDelayTimer.reset();
        }
    }
}
