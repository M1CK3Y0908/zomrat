package arcadium.clientother.zombies.features;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class DPSCounter {
    private static final DPSCounter INSTANCE = new DPSCounter();

    public static DPSCounter getInstance() {
        return INSTANCE;
    }

    private static class HitEntry {
        final long time;
        final double damage;

        HitEntry(long time, double damage) {
            this.time = time;
            this.damage = damage;
        }
    }

    private final List<HitEntry> hitHistory = new LinkedList<>();
    private float smoothedDPS = 0.0f;
    private long lastUpdate = System.currentTimeMillis();

    public synchronized void recordDamage(double dmg) {
        if (dmg <= 0) return;
        hitHistory.add(new HitEntry(System.currentTimeMillis(), dmg));
    }

    public synchronized float getLiveDPS() {
        long now = System.currentTimeMillis();
        long window = 1200L; // 1.2s 滑动统计窗口

        // 清除超出窗口的历史命中
        Iterator<HitEntry> it = hitHistory.iterator();
        double sumDamage = 0;
        while (it.hasNext()) {
            HitEntry entry = it.next();
            if (now - entry.time > window) {
                it.remove();
            } else {
                sumDamage += entry.damage;
            }
        }

        float instantDPS = (float) (sumDamage / (window / 1000.0));
        long delta = Math.max(1, now - lastUpdate);
        lastUpdate = now;

        // 平滑插值
        float factor = Math.min(1.0f, delta * 0.008f);
        smoothedDPS += (instantDPS - smoothedDPS) * factor;

        return smoothedDPS;
    }

    public synchronized void reset() {
        hitHistory.clear();
        smoothedDPS = 0.0f;
    }
}
