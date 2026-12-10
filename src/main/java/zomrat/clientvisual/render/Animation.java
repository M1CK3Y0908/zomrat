package zomrat.clientvisual.render;
import zomrat.clientvisual.render.RenderUtil;

public class Animation {
    private float value;
    private float target;
    private float speed;

    public Animation(float value, float target, float speed) {
        this.value = value;
        this.target = target;
        this.speed = speed;
    }

    public void update() {
        value = RenderUtil.lerpFloat(target, value, speed);
        if (Math.abs(target - value) < 0.01f) {
            value = target;
        }
    }

    public float getValue() {
        return value;
    }

    public void setTarget(float target) {
        this.target = target;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }
    
    public void setValue(float value) {
        this.value = value;
    }
}
