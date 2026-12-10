package zomrat.clientother.module;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientmisc.event.impl.KeyEvent;
import zomrat.clientmisc.event.impl.TickEvent;
import zomrat.clientother.module.modules.GuiModule;
import zomrat.clientother.module.modules.HUD;
import zomrat.clientother.util.text.ChatUtil;
import zomrat.clientother.util.SoundUtil;
import zomrat.clientother.util.KeyBindUtil;

import java.util.LinkedHashMap;

public class ModuleManager {
    private boolean sound = false;
    public final LinkedHashMap<Class<?>, Module> modules = new LinkedHashMap<>();

    public Module getModule(String string) {
        return this.modules.values().stream().filter(mD -> mD.getName().equalsIgnoreCase(string)).findFirst().orElse(null);
    }

    public Module getModule(Class<?> clazz){
        return this.modules.get(clazz);
    }

    public void playSound() {
        this.sound = true;
    }

    @EventTarget
    public void onKey(KeyEvent event) {
        for (Module module : this.modules.values()) {
            if (module.getKey() != event.getKey()) {
                continue;
            }
            if (module.isHold()) {
                if (!module.isEnabled()) {
                    module.setEnabled(true);
                    playSound();
                }
            } else {
                module.toggle();
            }
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (event.getType() == EventType.PRE) {
            if (this.sound) {
                this.sound = false;
                SoundUtil.playSound("random.click");
            }

            for (Module module : this.modules.values()) {
                if (module.isHold() && module.getKey() != 0 && module.isEnabled()) {
                    if (!KeyBindUtil.isKeyDown(module.getKey())) {
                        module.setEnabled(false);
                    }
                }
            }
        }
    }
}
