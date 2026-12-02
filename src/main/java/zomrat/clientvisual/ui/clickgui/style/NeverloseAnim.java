package zomrat.clientvisual.ui.clickgui.style;

/**
 * Duration-based tween with cubic ease-out — the shape of neverlose's fades.
 *
 * <p>The reference menu animates with time-based fades (its widget state carries explicit
 * {@code *_fade} slots such as {@code header_tab_fade}, {@code menu_fade}, {@code media_fade},
 * {@code tab_hover}, {@code row_hover}, {@code glyph_hover}). Exponential smoothing (the old
 * {@code Animation} class) never actually reaches the target and has no notion of duration, so
 * this tween is used for every transition of the Neverlose style: open, tab switch, row hover,
 * toggle knob and slider fill.</p>
 */
public final class NeverloseAnim {

    private float value;
    private float from;
    private float to;
    private long startMs;
    private int durationMs;
    private boolean finished;

    public NeverloseAnim(float initial) {
        this.value = initial;
        this.from = initial;
        this.to = initial;
        this.durationMs = 0;
        this.startMs = System.currentTimeMillis();
        this.finished = true;
    }

    /** Snaps to a value without animating. */
    public void snap(float v) {
        this.value = v;
        this.from = v;
        this.to = v;
        this.finished = true;
    }

    /** Starts (or retargets) a tween to {@code target} over {@code durationMs}. */
    public void set(float target, int durationMs) {
        if (Math.abs(target - this.to) < 0.0001F && !finished) return;
        if (Math.abs(target - this.value) < 0.0001F) {
            snap(target);
            return;
        }
        this.from = this.value;
        this.to = target;
        this.startMs = System.currentTimeMillis();
        this.durationMs = Math.max(0, durationMs);
        this.finished = false;
    }

    /** Advances the tween; must be called once per frame. */
    public void update() {
        if (finished) {
            value = to;
            return;
        }
        if (durationMs <= 0) {
            value = to;
            finished = true;
            return;
        }
        float t = (System.currentTimeMillis() - startMs) / (float) durationMs;
        if (t >= 1.0F) {
            value = to;
            finished = true;
            return;
        }
        if (t < 0.0F) t = 0.0F;
        float eased = easeOutCubic(t);
        value = from + (to - from) * eased;
    }

    public float get() {
        return value;
    }

    public float target() {
        return to;
    }

    public boolean isFinished() {
        return finished;
    }

    public static float easeOutCubic(float t) {
        float inv = 1.0F - t;
        return 1.0F - inv * inv * inv;
    }

    public static float easeInOutCubic(float t) {
        return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 3.0) / 2.0F;
    }

    /** Clamped 0..1 helper. */
    public static float saturate(float v) {
        return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
    }
}
