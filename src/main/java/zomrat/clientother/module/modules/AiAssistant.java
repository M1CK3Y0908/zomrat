package zomrat.clientother.module.modules;

import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.BooleanProperty;

public class AiAssistant extends Module {
    public final BooleanProperty gameContext = new BooleanProperty("GameContext", true);

    public AiAssistant() {
        super("AiAssistant", false);
    }
}
