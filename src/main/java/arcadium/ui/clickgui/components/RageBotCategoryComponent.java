package arcadium.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.module.Module;
import arcadium.module.modules.RageBot;
import arcadium.property.Property;
import arcadium.property.properties.*;
import arcadium.ui.clickgui.dataset.impl.FloatSlider;
import arcadium.ui.clickgui.dataset.impl.IntSlider;
import arcadium.ui.clickgui.dataset.impl.PercentageSlider;

import java.util.List;

public class RageBotCategoryComponent extends CategoryComponent {

    public RageBotCategoryComponent(String category, List<Module> modules) {
        super(category, modules);
        this.modulesInCategory.clear();

        Module rbMod = Arcadium.moduleManager.getModule(RageBot.class);
        if (rbMod != null) {
            ModuleComponent rbComp = new ModuleComponent(rbMod, this, 0);
            rbComp.hideHeader = true;
            rbComp.settings.clear(); // Rebuild manually to filter out Arsenal settings

            for (Property<?> baseProperty : Arcadium.propertyManager.properties.get(rbMod.getClass())) {
                String pName = baseProperty.getName();
                boolean isWeaponSpecific = pName.endsWith("Range") || pName.endsWith("Smooth") || pName.endsWith("Delay") 
                    || pName.endsWith("AimPos") || pName.endsWith("Predict");
                
                if (isWeaponSpecific) {
                    if (!pName.equals("FireDelay(ms)") && !pName.equals("PredictDelay(ms)") 
                        && !pName.equals("SwapDelay(ms)") && !pName.equals("Prediction")) {
                        continue; // Skip weapon-specific properties
                    }
                }

                if (baseProperty instanceof BooleanProperty) {
                    rbComp.settings.add(new CheckBoxComponent((BooleanProperty) baseProperty, rbComp, 0));
                } else if (baseProperty instanceof FloatProperty) {
                    rbComp.settings.add(new SliderComponent(new FloatSlider((FloatProperty) baseProperty), rbComp, 0));
                } else if (baseProperty instanceof IntProperty) {
                    rbComp.settings.add(new SliderComponent(new IntSlider((IntProperty) baseProperty), rbComp, 0));
                } else if (baseProperty instanceof PercentProperty) {
                    rbComp.settings.add(new SliderComponent(new PercentageSlider((PercentProperty) baseProperty), rbComp, 0));
                } else if (baseProperty instanceof ModeProperty) {
                    rbComp.settings.add(new ModeComponent((ModeProperty) baseProperty, rbComp, 0));
                }
            }
            rbComp.settings.add(new BindComponent(rbComp, 0));
            this.modulesInCategory.add(rbComp);
        }
    }
}
