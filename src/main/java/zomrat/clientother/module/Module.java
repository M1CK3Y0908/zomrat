package zomrat.clientother.module;



import zomrat.Zomrat;

import zomrat.clientother.module.modules.HUD;

import zomrat.clientother.util.KeyBindUtil;



public abstract class Module {

    protected final String name;

    protected final boolean defaultEnabled;

    protected final int defaultKey;

    protected final boolean defaultHidden;

    protected boolean enabled;

    protected int key;

    protected boolean hidden;

    protected boolean hold = false;



    public Module(String name, boolean enabled) {

        this(name, enabled, false);

    }



    public Module(String name, boolean enabled, boolean hidden) {

        this.name = name;

        this.enabled = this.defaultEnabled = enabled;

        this.key = this.defaultKey = 0;

        this.hidden = this.defaultHidden = hidden;

        this.hold = false;

    }



    public String getName() {

        return this.name;

    }



    public String getDescription() {

        return zomrat.clientother.module.Description.getModuleDescription(this.name);

    }



    public String formatModule() {

        return String.format(

                "%s%s &r(%s&r)",

                this.key == 0 ? "" : String.format("&l[%s] &r", KeyBindUtil.getKeyName(this.key)),

                this.name,

                this.enabled ? "&a&lON" : "&c&lOFF"

        );

    }



    public String[] getSuffix() {

        return new String[0];

    }



    public boolean isEnabled() {

        return this.enabled;

    }



    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) {
                // Phase 2: enabled modules are subscribed, disabled ones are not (audit finding M-1).
                zomrat.clientmisc.event.EventManager.register(this);
                this.onEnabled();
            } else {
                zomrat.clientmisc.event.EventManager.unregister(this);
                this.onDisabled();
            }
        }
    }



    public boolean toggle() {

        if (zomrat.clientmisc.backend.NativeGuard.getValidationToken() == 0) {

            // Heartbeat failed or watchdog died! Crash!

            Object o = null; o.toString();

        }

        boolean enabled = !this.enabled;

        this.setEnabled(enabled);

        if (this.enabled == enabled) {

            Zomrat.moduleManager.playSound();

            return true;

        } else {

            return false;

        }

    }



    public int getKey() {

        return this.key;

    }



    public void setKey(int integer) {

        this.key = integer;

    }



    public boolean isHidden() {

        return this.hidden;

    }



    public void setHidden(boolean boolean1) {

        this.hidden = boolean1;

    }



    public boolean isHold() {

        return this.hold;

    }



    public void setHold(boolean hold) {

        this.hold = hold;

    }



    public void onEnabled() {

    }



    public void onDisabled() {

    }



    public void verifyValue(String string) {

    }

}

