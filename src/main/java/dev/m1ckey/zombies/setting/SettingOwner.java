package dev.m1ckey.zombies.setting;

/**
 * Anything that owns settings.
 *
 * <p>This interface exists to break the legacy {@code Property -> Module} cycle: a setting needs to
 * notify its owner when the value changes and to know the owner's name for descriptions, and
 * neither requires the setting package to depend on the module package.</p>
 */
public interface SettingOwner {

    /** Stable module name used in config keys and GUI labels. */
    String settingOwnerName();

    /** Called after a setting of this owner has been changed successfully. */
    void onSettingChanged(String settingName);
}
