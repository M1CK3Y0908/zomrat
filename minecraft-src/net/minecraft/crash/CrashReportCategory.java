/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.crash;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.util.BlockPos;

public class CrashReportCategory {
    private final CrashReport crashReport;
    private final String name;
    private final List<Entry> children = Lists.newArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportCategory(CrashReport crashReport, String string) {
        this.crashReport = crashReport;
        this.name = string;
    }

    public static String getCoordinateInfo(double d, double d2, double d3) {
        return String.format("%.2f,%.2f,%.2f - %s", d, d2, d3, CrashReportCategory.getCoordinateInfo(new BlockPos(d, d2, d3)));
    }

    public static String getCoordinateInfo(BlockPos blockPos) {
        int n = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        StringBuilder \u26032 = new StringBuilder();
        try {
            \u26032.append(String.format("World: (%d,%d,%d)", n, \u2603, \u2603));
        }
        catch (Throwable \u26033) {
            \u26032.append("(Error finding world loc)");
        }
        \u26032.append(", ");
        try {
            \u2603 = n >> 4;
            \u2603 = \u2603 >> 4;
            \u2603 = n & 0xF;
            \u2603 = \u2603 >> 4;
            \u2603 = \u2603 & 0xF;
            \u2603 = \u2603 << 4;
            \u2603 = \u2603 << 4;
            \u2603 = (\u2603 + 1 << 4) - 1;
            \u2603 = (\u2603 + 1 << 4) - 1;
            \u26032.append(String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603));
        }
        catch (Throwable \u26034) {
            \u26032.append("(Error finding chunk loc)");
        }
        \u26032.append(", ");
        try {
            \u2603 = n >> 9;
            \u2603 = \u2603 >> 9;
            \u2603 = \u2603 << 5;
            \u2603 = \u2603 << 5;
            \u2603 = (\u2603 + 1 << 5) - 1;
            \u2603 = (\u2603 + 1 << 5) - 1;
            \u2603 = \u2603 << 9;
            \u2603 = \u2603 << 9;
            \u2603 = (\u2603 + 1 << 9) - 1;
            \u2603 = (\u2603 + 1 << 9) - 1;
            \u26032.append(String.format("Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)", \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603));
        }
        catch (Throwable \u26035) {
            \u26032.append("(Error finding world loc)");
        }
        return \u26032.toString();
    }

    public void addCrashSectionCallable(String string, Callable<String> callable) {
        try {
            this.addCrashSection(string, callable.call());
        }
        catch (Throwable throwable) {
            this.addCrashSectionThrowable(string, throwable);
        }
    }

    public void addCrashSection(String string, Object object) {
        this.children.add(new Entry(string, object));
    }

    public void addCrashSectionThrowable(String string, Throwable throwable) {
        this.addCrashSection(string, throwable);
    }

    public int getPrunedStackTrace(int n) {
        StackTraceElement[] stackTraceElementArray = Thread.currentThread().getStackTrace();
        if (stackTraceElementArray.length <= 0) {
            return 0;
        }
        this.stackTrace = new StackTraceElement[stackTraceElementArray.length - 3 - n];
        System.arraycopy(stackTraceElementArray, 3 + n, this.stackTrace, 0, this.stackTrace.length);
        return this.stackTrace.length;
    }

    public boolean firstTwoElementsOfStackTraceMatch(StackTraceElement stackTraceElement, StackTraceElement stackTraceElement2) {
        if (this.stackTrace.length == 0 || stackTraceElement == null) {
            return false;
        }
        \u2603 = this.stackTrace[0];
        if (!(\u2603.isNativeMethod() == stackTraceElement.isNativeMethod() && \u2603.getClassName().equals(stackTraceElement.getClassName()) && \u2603.getFileName().equals(stackTraceElement.getFileName()) && \u2603.getMethodName().equals(stackTraceElement.getMethodName()))) {
            return false;
        }
        if (stackTraceElement2 != null != this.stackTrace.length > 1) {
            return false;
        }
        if (stackTraceElement2 != null && !this.stackTrace[1].equals(stackTraceElement2)) {
            return false;
        }
        this.stackTrace[0] = stackTraceElement;
        return true;
    }

    public void trimStackTraceEntriesFromBottom(int n) {
        StackTraceElement[] stackTraceElementArray = new StackTraceElement[this.stackTrace.length - n];
        System.arraycopy(this.stackTrace, 0, stackTraceElementArray, 0, stackTraceElementArray.length);
        this.stackTrace = stackTraceElementArray;
    }

    public void appendToStringBuilder(StringBuilder stringBuilder2) {
        stringBuilder2.append("-- ").append(this.name).append(" --\n");
        stringBuilder2.append("Details:");
        for (Entry entry : this.children) {
            stringBuilder2.append("\n\t");
            stringBuilder2.append(entry.getKey());
            stringBuilder2.append(": ");
            stringBuilder2.append(entry.getValue());
        }
        if (this.stackTrace != null && this.stackTrace.length > 0) {
            StringBuilder stringBuilder2;
            stringBuilder2.append("\nStacktrace:");
            for (StackTraceElement stackTraceElement : this.stackTrace) {
                stringBuilder2.append("\n\tat ");
                stringBuilder2.append(stackTraceElement.toString());
            }
        }
    }

    public StackTraceElement[] getStackTrace() {
        return this.stackTrace;
    }

    public static void addBlockInfo(CrashReportCategory crashReportCategory, final BlockPos blockPos, final Block block, final int n) {
        \u2603 = Block.getIdFromBlock(block);
        crashReportCategory.addCrashSectionCallable("Block type", new Callable<String>(){

            @Override
            public String call() throws Exception {
                try {
                    return String.format("ID #%d (%s // %s)", \u2603, block.getUnlocalizedName(), block.getClass().getCanonicalName());
                }
                catch (Throwable throwable) {
                    return "ID #" + \u2603;
                }
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Block data value", new Callable<String>(){

            @Override
            public String call() throws Exception {
                if (n < 0) {
                    return "Unknown? (Got " + n + ")";
                }
                String string = String.format("%4s", Integer.toBinaryString(n)).replace(" ", "0");
                return String.format("%1$d / 0x%1$X / 0b%2$s", n, string);
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Block location", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return CrashReportCategory.getCoordinateInfo(blockPos);
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
    }

    public static void addBlockInfo(CrashReportCategory crashReportCategory, final BlockPos blockPos, final IBlockState iBlockState) {
        crashReportCategory.addCrashSectionCallable("Block", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return iBlockState.toString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Block location", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return CrashReportCategory.getCoordinateInfo(blockPos);
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
    }

    static class Entry {
        private final String key;
        private final String value;

        public Entry(String string, Object object2) {
            this.key = string;
            if (object2 == null) {
                this.value = "~~NULL~~";
            } else if (object2 instanceof Throwable) {
                Throwable throwable = (Throwable)object2;
                this.value = "~~ERROR~~ " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
            } else {
                Object object2;
                this.value = object2.toString();
            }
        }

        public String getKey() {
            return this.key;
        }

        public String getValue() {
            return this.value;
        }
    }
}

