package zomrat.clientother.property.properties;

import com.google.gson.JsonObject;
import zomrat.clientother.property.Property;

import java.util.function.BooleanSupplier;

public class ModeProperty extends Property<Integer> {
    private final String[] modes;
    /** Optional legacy names accepted when loading configs (same index as {@link #modes}). */
    private final String[] aliases;

    public ModeProperty(String name, Integer value, String[] modes) {
        this(name, value, modes, null);
    }

    public ModeProperty(String name, Integer value, String[] modes, BooleanSupplier check) {
        this(name, value, modes, check, null);
    }

    public ModeProperty(String name, Integer value, String[] modes, BooleanSupplier check, String[] aliases) {
        super(name, value, check);
        this.modes = modes;
        this.aliases = aliases;
    }

    @Override
    public String getValuePrompt() {
        return String.join(", ", this.modes);
    }

    public String getModeString() {
        int index = this.getValue();
        return index >= 0 && index < this.modes.length ? this.modes[index] : "";
    }

    public String[] getModes() {
        return this.modes;
    }

    @Override
    public String formatValue() {
        String index = this.getModeString();
        return index.isEmpty() ? "&4?" : String.format("&9%s", index);
    }

    @Override
    public boolean parseString(String string) {
        String valueStr = string.replace("_", "");
        for (int i = 0; i < this.modes.length; i++) {
            if (valueStr.equalsIgnoreCase(this.modes[i].replace("_", ""))) {
                return this.setValue(i);
            }
        }
        if (this.aliases != null) {
            for (int i = 0; i < this.aliases.length; i++) {
                String alias = this.aliases[i];
                if (alias == null) continue;
                // One mode can accept several legacy names separated by '|'.
                for (String candidate : alias.split("\\|")) {
                    if (valueStr.equalsIgnoreCase(candidate.trim().replace("_", ""))) {
                        return this.setValue(i);
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean read(JsonObject jsonObject) {
        return this.parseString(jsonObject.get(this.getName()).getAsString());
    }

    @Override
    public void write(JsonObject jsonObject) {
        jsonObject.addProperty(this.getName(), this.getModeString());
    }

    public void nextMode() {
        int current = this.getValue();
        int next = current + 1;
        if (next >= this.modes.length) {
            next = 0;
        }
        this.setValue(next);
    }

    public void previousMode() {
        int current = this.getValue();
        int prev = current - 1;
        if (prev < 0) {
            prev = this.modes.length - 1;
        }
        this.setValue(prev);
    }
}
