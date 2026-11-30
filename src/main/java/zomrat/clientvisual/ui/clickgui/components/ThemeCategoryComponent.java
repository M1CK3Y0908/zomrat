package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientvisual.ui.clickgui.dataset.impl.FloatSlider;
import zomrat.clientvisual.ui.clickgui.dataset.impl.IntSlider;
import zomrat.clientvisual.ui.clickgui.dataset.impl.PercentageSlider;

import java.util.List;

public class ThemeCategoryComponent extends CategoryComponent {

    public ThemeCategoryComponent(String category, List<Module> modules) {
        super(category, modules);
        this.modulesInCategory.clear();

        Module themeMod = Zomrat.moduleManager.getModule(ClientTheme.class);
        if (themeMod != null) {
            ModuleComponent themeComp = new ModuleComponent(themeMod, this, 0);
            themeComp.hideHeader = true;
            themeComp.settings.clear(); // Rebuild manually

            for (Property<?> baseProperty : Zomrat.propertyManager.properties.get(themeMod.getClass())) {
                if (baseProperty instanceof BooleanProperty) {
                    themeComp.settings.add(new CheckBoxComponent((BooleanProperty) baseProperty, themeComp, 0));
                } else if (baseProperty instanceof FloatProperty) {
                    themeComp.settings.add(new SliderComponent(new FloatSlider((FloatProperty) baseProperty), themeComp, 0));
                } else if (baseProperty instanceof IntProperty) {
                    themeComp.settings.add(new SliderComponent(new IntSlider((IntProperty) baseProperty), themeComp, 0));
                } else if (baseProperty instanceof PercentProperty) {
                    themeComp.settings.add(new SliderComponent(new PercentageSlider((PercentProperty) baseProperty), themeComp, 0));
                } else if (baseProperty instanceof ModeProperty) {
                    themeComp.settings.add(new ModeComponent((ModeProperty) baseProperty, themeComp, 0));
                } else if (baseProperty instanceof ColorProperty) {
                    themeComp.settings.add(new ColorSliderComponent((ColorProperty) baseProperty, themeComp, 0));
                }
            }
            themeComp.settings.add(new BindComponent(themeComp, 0));
            this.modulesInCategory.add(themeComp);
        }
    }
}
