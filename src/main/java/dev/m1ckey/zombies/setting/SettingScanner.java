package dev.m1ckey.zombies.setting;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Collects the {@link Setting} fields declared by an owner.
 *
 * <p>Reflection runs once per owner at startup, never during dispatch or rendering. Fields are read
 * in declaration order; the JVM does not formally guarantee that order, so the GUI must not rely on
 * it for correctness (only for cosmetic row order).</p>
 */
public final class SettingScanner {

    private SettingScanner() {
    }

    /**
     * @return every non-null {@link Setting} field of {@code owner}, with the owner bound
     */
    public static List<Setting<?>> scan(Object owner) {
        if (!(owner instanceof SettingOwner)) {
            throw new IllegalArgumentException(owner + " does not implement SettingOwner");
        }
        SettingOwner settingOwner = (SettingOwner) owner;
        List<Setting<?>> settings = new ArrayList<Setting<?>>();
        for (Field field : owner.getClass().getDeclaredFields()) {
            if (!Setting.class.isAssignableFrom(field.getType())) {
                continue;
            }
            if (Modifier.isStatic(field.getModifiers())) {
                // Legacy clients kept a couple of settings static; tolerate but report it.
                System.err.println("[settings] " + owner.getClass().getName() + "." + field.getName()
                        + " is static; settings should be instance fields");
            }
            try {
                if (!field.isAccessible()) {
                    field.setAccessible(true);
                }
                Object value = field.get(owner);
                if (value instanceof Setting) {
                    Setting<?> setting = (Setting<?>) value;
                    setting.bindOwner(settingOwner);
                    settings.add(setting);
                }
            } catch (IllegalAccessException problem) {
                throw new IllegalStateException("cannot read setting field " + field, problem);
            }
        }
        return settings;
    }
}
