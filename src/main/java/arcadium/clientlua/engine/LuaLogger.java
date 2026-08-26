package arcadium.clientlua.engine;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class LuaLogger {
    public static class LogEntry {
        public enum Type { INFO, WARN, ERROR }
        
        private final Type type;
        private final String message;
        private final String timestamp;

        public LogEntry(Type type, String message) {
            this.type = type;
            this.message = message;
            this.timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        }

        public Type getType() { return type; }
        public String getMessage() { return message; }
        public String getTimestamp() { return timestamp; }

        public String getFormatted() {
            return "[" + timestamp + "] [" + type.name() + "] " + message;
        }
    }

    private final List<LogEntry> logs = Collections.synchronizedList(new ArrayList<>());
    private static final int MAX_LOG_LINES = 1000;
    private final String scriptName;

    public LuaLogger(String scriptName) {
        this.scriptName = scriptName;
    }

    public void log(String message) {
        addEntry(new LogEntry(LogEntry.Type.INFO, message));
        System.out.println("[Arcadium-Lua][" + scriptName + "] " + message);
    }

    public void warn(String message) {
        addEntry(new LogEntry(LogEntry.Type.WARN, message));
        System.out.println("[Arcadium-Lua-Warn][" + scriptName + "] " + message);
    }

    public void error(String message) {
        addEntry(new LogEntry(LogEntry.Type.ERROR, message));
        System.err.println("[Arcadium-Lua-Error][" + scriptName + "] " + message);
    }

    public void error(String message, Throwable t) {
        StringBuilder sb = new StringBuilder(message);
        if (t != null) {
            sb.append("\n").append(t.getMessage());
            for (StackTraceElement element : t.getStackTrace()) {
                sb.append("\n    at ").append(element.toString());
            }
        }
        error(sb.toString());
    }

    private void addEntry(LogEntry entry) {
        synchronized (logs) {
            if (logs.size() >= MAX_LOG_LINES) {
                logs.remove(0);
            }
            logs.add(entry);
        }
    }

    public List<LogEntry> getLogs() {
        synchronized (logs) {
            return new ArrayList<>(logs);
        }
    }

    public void clear() {
        logs.clear();
    }
}
