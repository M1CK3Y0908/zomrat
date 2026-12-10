package dev.m1ckey.zombies.test;

import com.google.gson.JsonObject;
import dev.m1ckey.zombies.core.profile.Profiler;
import dev.m1ckey.zombies.event.Cancellable;
import dev.m1ckey.zombies.event.Event;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.event.EventPriority;
import dev.m1ckey.zombies.event.Stoppable;
import dev.m1ckey.zombies.event.Subscribe;
import dev.m1ckey.zombies.module.Category;
import dev.m1ckey.zombies.module.Module;
import dev.m1ckey.zombies.module.ModuleManager;
import dev.m1ckey.zombies.setting.Setting;

import java.util.ArrayList;
import java.util.List;

/**
 * Dependency-free self-test suite for the Minecraft-independent parts of the framework.
 *
 * <p>Deliberately not JUnit: the build has no test dependencies and the spec forbids adding runtime
 * dependencies for a refactor. Run with plain {@code java} against the compiled classes; the exit
 * code is non-zero when anything fails, so it can gate a migration step.</p>
 */
public final class SelfTest {

    private static int passed;
    private static final List<String> failures = new ArrayList<String>();
    private static boolean STOP_LEAK;

    private SelfTest() {
    }

    // ------------------------------------------------------------------ fixtures

    static class PingEvent implements Event {
        final List<String> order;

        PingEvent(List<String> order) {
            this.order = order;
        }
    }

    static final class DerivedPingEvent extends PingEvent {
        DerivedPingEvent(List<String> order) {
            super(order);
        }
    }

    static final class StoppablePingEvent implements Event, Stoppable {
        private boolean stopped;

        @Override
        public void stop() {
            this.stopped = true;
        }

        @Override
        public boolean isStopped() {
            return this.stopped;
        }
    }

    static final class CancelPingEvent implements Event, Cancellable {
        private boolean cancelled;
        final List<String> order;

        CancelPingEvent(List<String> order) {
            this.order = order;
        }

        @Override
        public boolean isCancelled() {
            return this.cancelled;
        }

        @Override
        public void setCancelled(boolean cancelled) {
            this.cancelled = cancelled;
        }
    }

    /** Owner whose handlers record call order. */
    static final class Recorder {
        final String tag;
        final List<String> order;

        Recorder(String tag, List<String> order) {
            this.tag = tag;
            this.order = order;
        }

        @Subscribe(EventPriority.LOWEST)
        public void lowest(PingEvent event) {
            event.order.add(this.tag + ":lowest");
        }

        @Subscribe(EventPriority.HIGHEST)
        public void highest(PingEvent event) {
            event.order.add(this.tag + ":highest");
        }

        @Subscribe
        public void medium(PingEvent event) {
            event.order.add(this.tag + ":medium");
        }

        @Subscribe(EventPriority.HIGHEST)
        public void stopper(StoppablePingEvent event) {
            event.stop();
        }

        @Subscribe(EventPriority.LOWEST)
        public void afterStop(StoppablePingEvent event) {
            // Must never run: the HIGHEST-priority stopper above halts dispatch.
            STOP_LEAK = true;
        }

        @Subscribe
        public void cancel(CancelPingEvent event) {
            event.setCancelled(true);
        }

        @Subscribe
        public void afterCancel(CancelPingEvent event) {
            event.order.add("after-cancel");
        }

        @Subscribe
        public void onlyBase(PingEvent event) {
            event.order.add(this.tag + ":base");
        }
    }

    static final class Thrower {
        @Subscribe(EventPriority.HIGHEST)
        public void boom(PingEvent event) {
            throw new IllegalStateException("intentional test failure");
        }
    }

    /** Module fixture with one setting and one handler. */
    static final class TestModule extends Module {
        final Setting.Bool flag = new Setting.Bool("Test Flag", true);
        final Setting.Int amount = new Setting.Int("Test Amount", 5, 0, 10);
        final Setting.Mode mode = new Setting.Mode("Test Mode", 0, "OFF", "ON", "FANCY");
        final List<String> calls = new ArrayList<String>();
        int enableCount;
        int disableCount;

        TestModule() {
            super("TestModule", "fixture", Category.MISC);
            this.setting(this.flag);
            this.setting(this.amount);
            this.setting(this.mode);
        }

        @Subscribe
        public void onPing(PingEvent event) {
            this.calls.add("ping");
            event.order.add("module");
        }

        @Override
        protected void onEnable() {
            this.enableCount++;
        }

        @Override
        protected void onDisable() {
            this.disableCount++;
        }
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) {
        eventBusOrdering();
        eventBusDuplicates();
        eventBusStop();
        eventBusCancellation();
        eventBusExactClass();
        eventBusExceptionIsolation();
        eventBusUnsubscribe();
        settingRoundTrip();
        settingValidation();
        settingFrozenNames();
        moduleLifecycle();
        moduleConfigRoundTrip();
        moduleManagerRegistry();
        moduleManagerKeys();
        profilerStats();

        System.out.println();
        System.out.println("passed: " + passed + ", failed: " + failures.size());
        for (String failure : failures) {
            System.out.println("  FAILED: " + failure);
        }
        System.exit(failures.isEmpty() ? 0 : 1);
    }

    // ------------------------------------------------------------------ event bus

    private static void eventBusOrdering() {
        EventBus bus = new EventBus();
        List<String> order = new ArrayList<String>();
        Recorder first = new Recorder("a", order);
        Recorder second = new Recorder("b", order);
        bus.subscribe(first);
        bus.subscribe(second);
        bus.post(new PingEvent(order));

        // HIGHEST before MEDIUM before LOWEST, and registration order within a priority.
        String joined = order.toString();
        check("bus: priority order groups", joined.contains("a:highest, b:highest"));
        check("bus: medium after highest", joined.indexOf("a:medium") > joined.indexOf("b:highest"));
        check("bus: lowest last", joined.endsWith("b:lowest]"));
        eq("bus: listener count (2 owners x 4 handlers)", 8, bus.listenerCount(PingEvent.class));
    }

    private static void eventBusDuplicates() {
        EventBus bus = new EventBus();
        Recorder recorder = new Recorder("dup", new ArrayList<String>());
        bus.subscribe(recorder);
        int before = bus.totalListenerCount();
        bus.subscribe(recorder);
        eq("bus: duplicate registration ignored", before, bus.totalListenerCount());
    }

    private static void eventBusStop() {
        EventBus bus = new EventBus();
        bus.subscribe(new Recorder("stop", new ArrayList<String>()));
        bus.post(new StoppablePingEvent());
        check("bus: dispatch halted by Stoppable", !STOP_LEAK);
    }

    private static void eventBusCancellation() {
        EventBus bus = new EventBus();
        List<String> order = new ArrayList<String>();
        bus.subscribe(new Recorder("cancel", order));
        CancelPingEvent event = bus.post(new CancelPingEvent(order));
        check("bus: cancellation flag set by listener", event.isCancelled());
        // Legacy parity: cancellation does NOT halt dispatch; the producer decides.
        eq("bus: dispatch continues after cancellation", 1, order.size());
    }

    private static void eventBusExactClass() {
        EventBus bus = new EventBus();
        List<String> order = new ArrayList<String>();
        bus.subscribe(new Recorder("exact", order));
        bus.post(new DerivedPingEvent(order));
        eq("bus: exact-class dispatch only", 0, order.size());
    }

    private static void eventBusExceptionIsolation() {
        EventBus bus = new EventBus();
        List<String> order = new ArrayList<String>();
        bus.subscribe(new Thrower());
        bus.subscribe(new Recorder("after", order));
        bus.post(new PingEvent(order));
        check("bus: listener exception does not abort dispatch", !order.isEmpty());
    }

    private static void eventBusUnsubscribe() {
        EventBus bus = new EventBus();
        Recorder recorder = new Recorder("unsub", new ArrayList<String>());
        bus.subscribe(recorder);
        int before = bus.totalListenerCount();
        bus.unsubscribeAll(recorder);
        eq("bus: unsubscribeAll removed everything", 0, bus.totalListenerCount());
        check("bus: pre-unsubscribe count was positive", before > 0);
        bus.unsubscribeAll(recorder); // idempotent
        eq("bus: unsubscribeAll is idempotent", 0, bus.totalListenerCount());
    }

    // ------------------------------------------------------------------ settings

    private static void settingRoundTrip() {
        Setting.Bool bool = new Setting.Bool("Flag", false);
        Setting.Int integer = new Setting.Int("Count", 3, 0, 100);
        Setting.Float decimal = new Setting.Float("Ratio", 0.5F, 0.0F, 1.0F);
        Setting.Mode mode = new Setting.Mode("Style", 1, "OFF", "ON", "FANCY");
        Setting.Color color = new Setting.Color("Tint", 0x123456);
        Setting.Percent percent = new Setting.Percent("Opacity", 80);
        Setting.Text text = new Setting.Text("Label", "hello");

        JsonObject json = new JsonObject();
        bool.write(json);
        integer.write(json);
        decimal.write(json);
        mode.write(json);
        color.write(json);
        percent.write(json);
        text.write(json);

        eq("settings: bool key", false, json.get("Flag").getAsBoolean());
        eq("settings: int key", 3, json.get("Count").getAsInt());
        eq("settings: mode serialised as string", "ON", json.get("Style").getAsString());
        eq("settings: colour serialised as hex", "123456", json.get("Tint").getAsString());
        eq("settings: percent key", 80, json.get("Opacity").getAsInt());

        Setting.Bool bool2 = new Setting.Bool("Flag", true);
        Setting.Int integer2 = new Setting.Int("Count", 0, 0, 100);
        Setting.Mode mode2 = new Setting.Mode("Style", 0, "OFF", "ON", "FANCY");
        Setting.Color color2 = new Setting.Color("Tint", 0);
        Setting.Percent percent2 = new Setting.Percent("Opacity", 0);
        Setting.Text text2 = new Setting.Text("Label", "");

        check("settings: bool read", bool2.read(json) && bool2.get() == false);
        check("settings: int read", integer2.read(json) && integer2.get() == 3);
        check("settings: mode read by name", mode2.read(json) && mode2.get() == 1);
        check("settings: colour read", color2.read(json) && color2.get() == 0x123456);
        check("settings: percent read", percent2.read(json) && percent2.get() == 80);
        check("settings: text read", text2.read(json) && "hello".equals(text2.get()));
        check("settings: missing key returns false", !new Setting.Bool("Absent", true).read(json));
    }

    private static void settingValidation() {
        Setting.Int bounded = new Setting.Int("Bounded", 5, 0, 10);
        check("settings: out-of-range rejected", !bounded.set(11));
        eq("settings: value unchanged after rejection", 5, bounded.get());
        check("settings: in-range accepted", bounded.set(10));

        Setting.Percent percent = new Setting.Percent("Pct", 50);
        check("settings: percent > 100 rejected", !percent.set(101));
        check("settings: percent negative rejected", !percent.set(-1));

        Setting.Float decimal = new Setting.Float("F", 0.5F, 0.0F, 1.0F);
        check("settings: float below min rejected", !decimal.set(-0.1F));

        Setting.Mode mode = new Setting.Mode("M", 0, "A", "B");
        check("settings: unknown mode name rejected", !mode.setByName("C"));
        check("settings: mode name case-insensitive", mode.setByName("b") && mode.get() == 1);
    }

    private static void settingFrozenNames() {
        List<String> expected = new ArrayList<String>();
        expected.add("Animations");
        expected.add("Rage Indicator");
        expected.add("Rage Swap");
        expected.add("Rage SilentAim");
        Setting.Bool animations = new Setting.Bool("Animations", true);
        Setting.Bool rageIndicator = new Setting.Bool("Rage Indicator", true);
        Setting.Bool rageSwap = new Setting.Bool("Rage Swap", true);
        Setting.Bool rageSilentAim = new Setting.Bool("Rage SilentAim", true);
        eq("settings: frozen name 1", expected.get(0), animations.name());
        eq("settings: frozen name 2", expected.get(1), rageIndicator.name());
        eq("settings: frozen name 3", expected.get(2), rageSwap.name());
        eq("settings: frozen name 4", expected.get(3), rageSilentAim.name());
    }

    // ------------------------------------------------------------------ modules

    private static void moduleLifecycle() {
        EventBus bus = new EventBus();
        TestModule module = new TestModule();
        module.attach(bus);
        eq("module: starts disabled", false, module.isEnabled());
        eq("module: no listeners while disabled", 0, bus.totalListenerCount());

        module.setEnabled(true);
        eq("module: onEnable called once", 1, module.enableCount);
        check("module: subscribed when enabled", bus.totalListenerCount() > 0);

        bus.post(new PingEvent(new ArrayList<String>()));
        eq("module: handler invoked while enabled", 1, module.calls.size());

        module.setEnabled(false);
        eq("module: onDisable called once", 1, module.disableCount);
        eq("module: unsubscribed when disabled", 0, bus.totalListenerCount());

        bus.post(new PingEvent(new ArrayList<String>()));
        eq("module: handler not invoked while disabled", 1, module.calls.size());

        module.setEnabled(false);
        eq("module: setting the same state is a no-op", 1, module.disableCount);
    }

    private static void moduleConfigRoundTrip() {
        EventBus bus = new EventBus();
        TestModule module = new TestModule();
        module.attach(bus);
        module.flag.set(false);
        module.amount.set(9);
        module.mode.set(2);
        module.setKey(42);
        module.setHidden(true);
        module.setHold(true);

        JsonObject block = new JsonObject();
        module.writeConfig(block);
        check("module: config has toggled", block.has("toggled"));
        check("module: config has key", block.has("key"));
        eq("module: config key value", 42, block.get("key").getAsInt());
        eq("module: config setting value", 9, block.get("Test Amount").getAsInt());
        eq("module: config mode as string", "FANCY", block.get("Test Mode").getAsString());

        TestModule restored = new TestModule();
        restored.attach(new EventBus());
        int applied = restored.readConfig(block);
        check("module: settings applied from config (>=3)", applied >= 3);
        eq("module: restored flag", false, restored.flag.get());
        eq("module: restored amount", 9, restored.amount.get());
        eq("module: restored mode", 2, restored.mode.get());
        eq("module: restored key", 42, restored.key());
        eq("module: restored hidden", true, restored.isHidden());
    }

    private static void moduleManagerRegistry() {
        EventBus bus = new EventBus();
        ModuleManager manager = new ModuleManager(bus);
        TestModule first = manager.register(new TestModule(), false);
        check("manager: registered", manager.size() == 1);
        check("manager: lookup by name", manager.get("testmodule") == first);
        check("manager: lookup by class", manager.get(TestModule.class) == first);
        check("manager: category query", manager.byCategory(Category.MISC).contains(first));

        boolean rejected = false;
        try {
            manager.register(new TestModule(), false);
        } catch (IllegalStateException expected) {
            rejected = true;
        }
        check("manager: duplicate module name rejected", rejected);

        manager.disableAll();
        eq("manager: disableAll", false, first.isEnabled());
    }

    private static void moduleManagerKeys() {
        EventBus bus = new EventBus();
        ModuleManager manager = new ModuleManager(bus);
        TestModule toggleModule = manager.register(new TestModule(), false);
        toggleModule.setKey(100);

        manager.handleKey(100, true);
        eq("manager: key press toggles", true, toggleModule.isEnabled());
        manager.handleKey(100, true);
        eq("manager: key press toggles back", false, toggleModule.isEnabled());

        toggleModule.setHold(true);
        toggleModule.setEnabled(false);
        manager.handleKey(100, true);
        eq("manager: hold press enables", true, toggleModule.isEnabled());
        manager.handleKey(100, false);
        eq("manager: hold release disables", false, toggleModule.isEnabled());
    }

    // ------------------------------------------------------------------ profiler

    private static void profilerStats() {
        if (!Profiler.ENABLED) {
            check("profiler: disabled by default (enable with -Dm1ckey.profile=true)", true);
            return;
        }
        for (int i = 1; i <= 100; i++) {
            long start = Profiler.begin();
            sleepMicros(i);
            Profiler.end("selftest", start);
        }
        Profiler.Section section = Profiler.sections().get(0);
        eq("profiler: sample count", 100L, section.count());
        check("profiler: p50 <= p99", section.percentile(50) <= section.percentile(99));
        check("profiler: average positive", section.average() > 0L);
        check("profiler: csv has header", Profiler.csv().startsWith("section,count,avg_ns"));
    }

    private static void sleepMicros(long micros) {
        long deadline = System.nanoTime() + micros * 1000L;
        while (System.nanoTime() < deadline) {
            Thread.yield();
        }
    }

    // ------------------------------------------------------------------ assertions

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failures.add(name);
            System.out.println("  FAIL " + name);
        }
    }

    private static void eq(String name, Object expected, Object actual) {
        boolean equal = expected == null ? actual == null : expected.equals(actual);
        if (equal) {
            passed++;
            System.out.println("  ok   " + name + " = " + actual);
        } else {
            failures.add(name + " (expected " + expected + ", got " + actual + ")");
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
