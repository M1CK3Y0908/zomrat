import com.sun.management.ThreadMXBean;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Standalone benchmark of event-dispatch strategies on Java 8 (no Minecraft classes involved).
 *
 * It reproduces the current implementation's dispatch shape (HashMap<Class, List<MethodData>>
 * with a CopyOnWriteArrayList and Method.invoke) and compares it with:
 *   - MethodHandle.invoke
 *   - a precomputed typed listener (one virtual call + MethodHandle)
 *   - a precomputed direct typed listener (upper bound: one virtual call)
 *
 * Reported: ns/op and bytes allocated per dispatch (current-thread allocation counter).
 */
public final class EventDispatchBench {

    interface Event { }

    static final class TestEvent implements Event {
        final float partialTicks;
        TestEvent(float p) { this.partialTicks = p; }
    }

    static long sink;

    // ---------- listeners ----------
    static final class ReflectionListener {
        final int id;
        ReflectionListener(int id) { this.id = id; }
        public void onEvent(TestEvent e) { sink += (long) e.partialTicks + id; }
    }

    interface TypedListener { void onEvent(TestEvent e); }
    interface DirectListener { void onEvent(TestEvent e); }

    static final class DirectListenerImpl implements DirectListener {
        final int id;
        DirectListenerImpl(int id) { this.id = id; }
        public void onEvent(TestEvent e) { sink += (long) e.partialTicks + id; }
    }

    // ---------- current shape: Method.invoke over a COW list ----------
    static final class MethodData {
        final Object source; final Method target;
        MethodData(Object s, Method m) { source = s; target = m; }
    }

    static final class ReflectiveBus {
        final CopyOnWriteArrayList<MethodData> list = new CopyOnWriteArrayList<MethodData>();
        ReflectiveBus(int n) throws Exception {
            Method m = ReflectionListener.class.getMethod("onEvent", TestEvent.class);
            m.setAccessible(true);
            for (int i = 0; i < n; i++) list.add(new MethodData(new ReflectionListener(i), m));
        }
        void call(Event e) {
            for (MethodData d : list) {
                try { d.target.invoke(d.source, e); }
                catch (IllegalAccessException | InvocationTargetException ex) { throw new RuntimeException(ex); }
            }
        }
    }

    // ---------- MethodHandle over a plain array ----------
    static final class MethodHandleBus {
        final MethodHandle[] handles;
        final Object[] receivers;
        MethodHandleBus(int n) throws Exception {
            Method m = ReflectionListener.class.getMethod("onEvent", TestEvent.class);
            MethodHandle mh = MethodHandles.lookup().unreflect(m);
            handles = new MethodHandle[n]; receivers = new Object[n];
            for (int i = 0; i < n; i++) { handles[i] = mh; receivers[i] = new ReflectionListener(i); }
        }
        void call(Event e) {
            TestEvent t = (TestEvent) e;
            try {
                for (int i = 0; i < handles.length; i++) handles[i].invoke(receivers[i], t);
            } catch (Throwable th) { throw new RuntimeException(th); }
        }
    }

    // ---------- precomputed typed listener (virtual call + MH) ----------
    static final class TypedBus {
        final TypedListener[] listeners;
        TypedBus(int n) throws Exception {
            Method m = ReflectionListener.class.getMethod("onEvent", TestEvent.class);
            final MethodHandle mh = MethodHandles.lookup().unreflect(m);
            listeners = new TypedListener[n];
            for (int i = 0; i < n; i++) {
                final ReflectionListener r = new ReflectionListener(i);
                listeners[i] = new TypedListener() {
                    public void onEvent(TestEvent e) {
                        try { mh.invoke(r, e); } catch (Throwable t) { throw new RuntimeException(t); }
                    }
                };
            }
        }
        void call(Event e) {
            TestEvent t = (TestEvent) e;
            for (int i = 0; i < listeners.length; i++) listeners[i].onEvent(t);
        }
    }

    // ---------- direct interface array (upper bound) ----------
    static final class DirectBus {
        final DirectListener[] listeners;
        DirectBus(int n) {
            listeners = new DirectListener[n];
            for (int i = 0; i < n; i++) listeners[i] = new DirectListenerImpl(i);
        }
        void call(Event e) {
            TestEvent t = (TestEvent) e;
            for (int i = 0; i < listeners.length; i++) listeners[i].onEvent(t);
        }
    }

    interface Case { void call(Event e); }

    static long allocBytes() {
        return ((ThreadMXBean) ManagementFactory.getThreadMXBean()).getCurrentThreadAllocatedBytes();
    }

    static void bench(String name, Case c, Event e, int iterations) {
        // warmup
        for (int i = 0; i < 2_000_000; i++) c.call(e);
        long before = allocBytes();
        long t0 = System.nanoTime();
        for (int i = 0; i < iterations; i++) c.call(e);
        long t1 = System.nanoTime();
        long after = allocBytes();
        double nsPerDispatch = (t1 - t0) / (double) iterations;
        double bytesPerDispatch = (after - before) / (double) iterations;
        System.out.printf("%-28s %8.1f ns/dispatch  %7.2f B/dispatch%n", name, nsPerDispatch, bytesPerDispatch);
    }

    public static void main(String[] args) throws Exception {
        final int n = 8;                 // listeners per event, typical for Render3D (15) and Update (12)
        final int iters = 5_000_000;
        final Event event = new TestEvent(0.5f);

        ReflectiveBus refBus = new ReflectiveBus(n);
        MethodHandleBus mhBus = new MethodHandleBus(n);
        TypedBus typedBus = new TypedBus(n);
        final DirectBus directBus = new DirectBus(n);

        System.out.println("java.version = " + System.getProperty("java.version")
                + "  vm = " + System.getProperty("java.vm.name"));
        System.out.println("listeners=" + n + " iterations=" + iters + " (after 2,000,000 warmup)");
        System.out.println();

        bench("Method.invoke + COW list", new Case() { public void call(Event e) { refBus.call(e); } }, event, iters);
        bench("MethodHandle + array", new Case() { public void call(Event e) { mhBus.call(e); } }, event, iters);
        bench("typed listener + MH", new Case() { public void call(Event e) { typedBus.call(e); } }, event, iters);
        bench("direct virtual call", new Case() { public void call(Event e) { directBus.call(e); } }, event, iters);

        // second pass in reverse order, to expose warmup ordering effects
        System.out.println();
        bench("direct virtual call", new Case() { public void call(Event e) { directBus.call(e); } }, event, iters);
        bench("typed listener + MH", new Case() { public void call(Event e) { typedBus.call(e); } }, event, iters);
        bench("MethodHandle + array", new Case() { public void call(Event e) { mhBus.call(e); } }, event, iters);
        bench("Method.invoke + COW list", new Case() { public void call(Event e) { refBus.call(e); } }, event, iters);

        System.out.println();
        System.out.println("sink=" + sink);
    }
}
