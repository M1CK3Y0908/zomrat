package zomrat.clientother.property.properties;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import zomrat.clientother.property.Property;

import java.util.function.BooleanSupplier;

public class BoundsProperty extends Property<float[]> {
    private final float minimum;
    private final float maximum;

    public BoundsProperty(String name, float defaultMin, float defaultMax, float minimum, float maximum) {
        this(name, defaultMin, defaultMax, minimum, maximum, null);
    }

    public BoundsProperty(String name, float defaultMin, float defaultMax, float minimum, float maximum, BooleanSupplier check) {
        super(name, new float[]{defaultMin, defaultMax}, check);
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public float getMin() {
        return getValue()[0];
    }

    public float getMax() {
        return getValue()[1];
    }

    public void setMin(float val) {
        float[] arr = getValue();
        arr[0] = Math.max(minimum, Math.min(val, arr[1]));
        setValue(arr);
    }

    public void setMax(float val) {
        float[] arr = getValue();
        arr[1] = Math.min(maximum, Math.max(val, arr[0]));
        setValue(arr);
    }

    public void setBounds(float minVal, float maxVal) {
        float lower = Math.max(minimum, Math.min(minVal, maxVal));
        float upper = Math.min(maximum, Math.max(minVal, maxVal));
        setValue(new float[]{lower, upper});
    }

    public float getMinimum() {
        return minimum;
    }

    public float getMaximum() {
        return maximum;
    }

    public float getRandomValue() {
        float min = getMin();
        float max = getMax();
        if (min >= max) return min;
        return (float) (min + Math.random() * (max - min));
    }

    @Override
    public String getValuePrompt() {
        return String.format("%.1f - %.1f", this.minimum, this.maximum);
    }

    @Override
    public String formatValue() {
        return String.format("&6%.1f - %.1f", this.getMin(), this.getMax());
    }

    @Override
    public boolean parseString(String string) {
        try {
            String[] parts = string.split("-");
            if (parts.length >= 2) {
                setBounds(Float.parseFloat(parts[0].trim()), Float.parseFloat(parts[1].trim()));
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Override
    public boolean read(JsonObject jsonObject) {
        if (jsonObject.has(this.getName())) {
            if (jsonObject.get(this.getName()).isJsonArray()) {
                JsonArray arr = jsonObject.getAsJsonArray(this.getName());
                if (arr.size() >= 2) {
                    setBounds(arr.get(0).getAsFloat(), arr.get(1).getAsFloat());
                    return true;
                }
            } else if (jsonObject.get(this.getName()).isJsonObject()) {
                JsonObject obj = jsonObject.getAsJsonObject(this.getName());
                float min = obj.get("min").getAsFloat();
                float max = obj.get("max").getAsFloat();
                setBounds(min, max);
                return true;
            }
        }
        return false;
    }

    @Override
    public void write(JsonObject jsonObject) {
        JsonArray arr = new JsonArray();
        arr.add(new JsonPrimitive(getMin()));
        arr.add(new JsonPrimitive(getMax()));
        jsonObject.add(this.getName(), arr);
    }
}
