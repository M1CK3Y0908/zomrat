package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import arcadium.clientvisual.skins.accessor.IPlayerSkinLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class SkinLayers3D extends Module {
    private static SkinLayers3D instance;

    public final BooleanProperty enableHat = new BooleanProperty("Hat", true);
    public final BooleanProperty enableJacket = new BooleanProperty("Jacket", true);
    public final BooleanProperty enableLeftSleeve = new BooleanProperty("Left Sleeve", true);
    public final BooleanProperty enableRightSleeve = new BooleanProperty("Right Sleeve", true);
    public final BooleanProperty enableLeftPants = new BooleanProperty("Left Pants", true);
    public final BooleanProperty enableRightPants = new BooleanProperty("Right Pants", true);
    public final FloatProperty baseVoxelSize = new FloatProperty("Voxel Size", 1.06f, 1.001f, 1.25f);
    public final FloatProperty headVoxelSize = new FloatProperty("Head Voxel", 1.08f, 1.001f, 1.25f);
    public final FloatProperty bodyVoxelWidth = new FloatProperty("Body Width", 1.04f, 1.001f, 1.25f);
    public final FloatProperty renderDistanceLOD = new FloatProperty("LOD Distance", 36.0f, 8.0f, 64.0f);

    public SkinLayers3D() {
        super("SkinLayers3D", true);
        instance = this;
    }

    public static SkinLayers3D getInstance() {
        return instance;
    }

    public void refreshPlayerLayers(EntityPlayer player) {
        if (player instanceof IPlayerSkinLayers) {
            IPlayerSkinLayers settings = (IPlayerSkinLayers) player;
            settings.setupSkinLayers(null);
            settings.setupHeadLayers(null);
        }
    }

    public void refreshAll() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != null) {
            for (EntityPlayer player : mc.theWorld.playerEntities) {
                refreshPlayerLayers(player);
            }
        }
    }

    @Override
    public void onEnabled() {
        refreshAll();
    }

    @Override
    public void onDisabled() {
        refreshAll();
    }
}
