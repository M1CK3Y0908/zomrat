package arcadium.clientlua.module;

import arcadium.Arcadium;
import arcadium.clientlua.LuaScript;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.Property;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ScriptModule extends Module {
    private final LuaScript script;
    private final List<Property<?>> dynamicProperties = new CopyOnWriteArrayList<>();

    public ScriptModule(LuaScript script) {
        super(script.getName(), false);
        this.script = script;
    }

    public LuaScript getScript() {
        return script;
    }

    public List<Property<?>> getDynamicProperties() {
        return dynamicProperties;
    }

    public void addDynamicProperty(Property<?> property) {
        property.setOwner(this);
        dynamicProperties.add(property);
        if (Arcadium.propertyManager != null) {
            Arcadium.propertyManager.properties.computeIfAbsent(this.getClass(), k -> new ArrayList<>()).add(property);
        }
    }

    public void clearDynamicProperties() {
        if (Arcadium.propertyManager != null && Arcadium.propertyManager.properties.containsKey(this.getClass())) {
            List<Property<?>> list = Arcadium.propertyManager.properties.get(this.getClass());
            if (list != null) {
                list.removeAll(dynamicProperties);
            }
        }
        dynamicProperties.clear();
    }

    @Override
    public String getDescription() {
        return script.getDescription();
    }

    @Override
    public void onEnabled() {
        if (!script.isEnabled()) {
            script.setEnabled(true);
        }
    }

    @Override
    public void onDisabled() {
        if (script.isEnabled()) {
            script.setEnabled(false);
        }
    }
}

