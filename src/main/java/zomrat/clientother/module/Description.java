package zomrat.clientother.module;

import zomrat.clientother.util.text.I18n;

/**
 * 统一委托至 I18n 多语言系统，保持兼容性
 */
public class Description {
    public static String getModuleDescription(String moduleName) {
        return I18n.getModuleDescription(moduleName);
    }

    public static String getPropertyDescription(String moduleName, String propertyName) {
        return I18n.getPropertyDescription(moduleName, propertyName);
    }
}

