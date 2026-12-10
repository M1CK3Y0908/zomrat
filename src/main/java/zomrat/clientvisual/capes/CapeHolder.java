package zomrat.clientvisual.capes;

import zomrat.clientvisual.capes.sim.StickSimulation;
import zomrat.clientvisual.capes.sim.StickSimulation.Point;
import zomrat.clientvisual.capes.sim.StickSimulation.Stick;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public interface CapeHolder {
    StickSimulation getSimulation();

    default void updateSimulation(EntityPlayer abstractClientPlayer, int partCount) {
        StickSimulation simulation = getSimulation();
        if (simulation == null) return;
        if (simulation.points == null) {
            simulation.points = new java.util.ArrayList<>();
        }
        if (simulation.sticks == null) {
            simulation.sticks = new java.util.ArrayList<>();
        }
        boolean dirty = false;
        if (simulation.points.size() != partCount) {
            simulation.points.clear();
            simulation.sticks.clear();
            for (int i = 0; i < partCount; i++) {
                Point point = new Point();
                point.position.y = -i;
                point.locked = i == 0;
                simulation.points.add(point);
                if (i > 0) {
                    simulation.sticks.add(new Stick(simulation.points.get(i - 1), point, 1f));
                }
            }
            dirty = true;
        }
        if (dirty) {
            for (int i = 0; i < 10; i++) {
                simulate(abstractClientPlayer);
            }
        }
    }

    default void simulate(EntityPlayer abstractClientPlayer) {
        StickSimulation simulation = getSimulation();
        if (simulation == null || simulation.points.isEmpty()) {
            return;
        }
        simulation.points.get(0).prevPosition.copy(simulation.points.get(0).position);
        double d = abstractClientPlayer.chasingPosX - abstractClientPlayer.posX;
        double m = abstractClientPlayer.chasingPosZ - abstractClientPlayer.posZ;
        float n = abstractClientPlayer.prevRenderYawOffset + abstractClientPlayer.renderYawOffset - abstractClientPlayer.prevRenderYawOffset;
        double o = Math.sin(n * 0.017453292F);
        double p = -Math.cos(n * 0.017453292F);
        float heightMul = WaveyCapes.heightMultiplier;
        double fallHack = MathHelper.clamp_double((simulation.points.get(0).position.y - (abstractClientPlayer.posY * heightMul)), 0d, 1d);
        simulation.points.get(0).position.x += (d * o + m * p) + fallHack;
        simulation.points.get(0).position.y = (float) (abstractClientPlayer.posY * heightMul + (abstractClientPlayer.isSneaking() ? -4 : 0));
        simulation.simulate();
    }
}
