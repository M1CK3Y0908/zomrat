package arcadium.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.module.Module;
import arcadium.module.modules.ClientTheme;
import arcadium.property.Property;
import arcadium.property.properties.*;
import arcadium.ui.clickgui.dataset.impl.FloatSlider;
import arcadium.ui.clickgui.dataset.impl.IntSlider;
import arcadium.ui.clickgui.dataset.impl.PercentageSlider;

import java.util.List;

public class ThemeCategoryComponent extends CategoryComponent {

    public ThemeCategoryComponent(String category, List<Module> modules) {
        super(category, modules);
        this.modulesInCategory.clear();

        Module themeMod = Arcadium.moduleManager.getModule(ClientTheme.class);
        if (themeMod != null) {
            ModuleComponent themeComp = new ModuleComponent(themeMod, this, 0);
            themeComp.hideHeader = true;
            themeComp.settings.clear(); // Rebuild manually

            for (Property<?> baseProperty : Arcadium.propertyManager.properties.get(themeMod.getClass())) {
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
