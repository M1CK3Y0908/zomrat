package zomrat.clientmisc.event.impl;

import zomrat.clientmisc.event.events.Event;
import zomrat.clientmisc.event.types.EventType;

public class TickEvent implements Event {
    private final EventType type;

    public TickEvent(EventType type) {
        this.type = type;
    }

    public EventType getType() {
        return this.type;
    }
}
