package arcadium.clientmisc.event.impl;

import arcadium.clientmisc.event.events.Event;
import arcadium.clientmisc.event.types.EventType;

public class TickEvent implements Event {
    private final EventType type;

    public TickEvent(EventType type) {
        this.type = type;
    }

    public EventType getType() {
        return this.type;
    }
}
