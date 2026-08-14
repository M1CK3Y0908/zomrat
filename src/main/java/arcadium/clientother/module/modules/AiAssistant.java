package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;

public class AiAssistant extends Module {
    public final BooleanProperty gameContext = new BooleanProperty("GameContext", true);

    public AiAssistant() {
        super("AiAssistant", false);
    }
}
