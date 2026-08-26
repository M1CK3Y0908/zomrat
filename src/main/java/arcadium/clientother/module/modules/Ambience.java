package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.IntProperty;
import arcadium.clientother.property.properties.ModeProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S2BPacketChangeGameState;

public class Ambience extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final ModeProperty timeMode = new ModeProperty("Time", 1, new String[]{"Default", "Day", "Sunset", "Night", "Midnight", "Custom"});
    public final IntProperty customTime = new IntProperty("CustomTime", 18000, 0, 24000);
    public final ModeProperty weather = new ModeProperty("Weather", 1, new String[]{"Default", "Clear", "Rain", "Thunder"});

    public Ambience() {
        super("Ambience", false);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!isEnabled()) return;
        if (event.getPacket() instanceof S03PacketTimeUpdate && !timeMode.getModeString().equalsIgnoreCase("Default")) {
            event.setCancelled(true);
        } else if (event.getPacket() instanceof S2BPacketChangeGameState && !weather.getModeString().equalsIgnoreCase("Default")) {
            S2BPacketChangeGameState packet = (S2BPacketChangeGameState) event.getPacket();
            if (packet.getGameState() == 1 || packet.getGameState() == 2) {
                event.setCancelled(true);
            }
        }
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!isEnabled() || mc.theWorld == null) return;
        if (event.getType() != EventType.PRE) return;

        String w = weather.getModeString();
        if (w.equalsIgnoreCase("Clear")) {
            mc.theWorld.setRainStrength(0.0F);
            mc.theWorld.setThunderStrength(0.0F);
            mc.theWorld.getWorldInfo().setRaining(false);
            mc.theWorld.getWorldInfo().setThundering(false);
            mc.theWorld.getWorldInfo().setCleanWeatherTime(Integer.MAX_VALUE);
            mc.theWorld.getWorldInfo().setRainTime(0);
        } else if (w.equalsIgnoreCase("Rain")) {
            mc.theWorld.setRainStrength(1.0F);
            mc.theWorld.setThunderStrength(0.0F);
            mc.theWorld.getWorldInfo().setRaining(true);
            mc.theWorld.getWorldInfo().setThundering(false);
            mc.theWorld.getWorldInfo().setRainTime(Integer.MAX_VALUE);
        } else if (w.equalsIgnoreCase("Thunder")) {
            mc.theWorld.setRainStrength(1.0F);
            mc.theWorld.setThunderStrength(1.0F);
            mc.theWorld.getWorldInfo().setRaining(true);
            mc.theWorld.getWorldInfo().setThundering(true);
            mc.theWorld.getWorldInfo().setRainTime(Integer.MAX_VALUE);
            mc.theWorld.getWorldInfo().setThunderTime(Integer.MAX_VALUE);
        }
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.theWorld == null) return;

        String mode = timeMode.getModeString();
        if (mode.equalsIgnoreCase("Day")) {
            mc.theWorld.setWorldTime(6000L);
        } else if (mode.equalsIgnoreCase("Sunset")) {
            mc.theWorld.setWorldTime(12000L);
        } else if (mode.equalsIgnoreCase("Night")) {
            mc.theWorld.setWorldTime(18000L);
        } else if (mode.equalsIgnoreCase("Midnight")) {
            mc.theWorld.setWorldTime(20000L);
        } else if (mode.equalsIgnoreCase("Custom")) {
            mc.theWorld.setWorldTime((long) customTime.getValue());
        }
    }

    @Override
    public void onDisabled() {
        if (mc.theWorld != null) {
            mc.theWorld.setRainStrength(0.0F);
            mc.theWorld.setThunderStrength(0.0F);
            mc.theWorld.getWorldInfo().setRaining(false);
            mc.theWorld.getWorldInfo().setThundering(false);
        }
    }
}
