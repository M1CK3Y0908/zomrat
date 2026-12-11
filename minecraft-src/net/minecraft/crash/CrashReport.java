/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.commons.io.IOUtils
 *  org.apache.commons.lang3.ArrayUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.crash;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.world.gen.layer.IntCache;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CrashReport {
    private static final Logger logger = LogManager.getLogger();
    private final String description;
    private final Throwable cause;
    private final CrashReportCategory theReportCategory = new CrashReportCategory(this, "System Details");
    private final List<CrashReportCategory> crashReportSections = Lists.newArrayList();
    private File crashReportFile;
    private boolean firstCategoryInCrashReport = true;
    private StackTraceElement[] stacktrace = new StackTraceElement[0];

    public CrashReport(String string, Throwable throwable) {
        this.description = string;
        this.cause = throwable;
        this.populateEnvironment();
    }

    private void populateEnvironment() {
        this.theReportCategory.addCrashSectionCallable("Minecraft Version", new Callable<String>(){

            @Override
            public String call() {
                return "1.8.9";
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        this.theReportCategory.addCrashSectionCallable("Operating System", new Callable<String>(){

            @Override
            public String call() {
                return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        this.theReportCategory.addCrashSectionCallable("Java Version", new Callable<String>(){

            @Override
            public String call() {
                return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        this.theReportCategory.addCrashSectionCallable("Java VM Version", new Callable<String>(){

            @Override
            public String call() {
                return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        this.theReportCategory.addCrashSectionCallable("Memory", new Callable<String>(){

            @Override
            public String call() {
                Runtime runtime = Runtime.getRuntime();
                long \u26032 = runtime.maxMemory();
                long \u26033 = runtime.totalMemory();
                long \u26034 = runtime.freeMemory();
                long \u26035 = \u26032 / 1024L / 1024L;
                long \u26036 = \u26033 / 1024L / 1024L;
                long \u26037 = \u26034 / 1024L / 1024L;
                return \u26034 + " bytes (" + \u26037 + " MB) / " + \u26033 + " bytes (" + \u26036 + " MB) up to " + \u26032 + " bytes (" + \u26035 + " MB)";
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        this.theReportCategory.addCrashSectionCallable("JVM Flags", new Callable<String>(){

            @Override
            public String call() {
                RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
                List<String> \u26032 = runtimeMXBean.getInputArguments();
                int \u26033 = 0;
                StringBuilder \u26034 = new StringBuilder();
                for (String string : \u26032) {
                    if (!string.startsWith("-X")) continue;
                    if (\u26033++ > 0) {
                        \u26034.append(" ");
                    }
                    \u26034.append(string);
                }
                return String.format("%d total; %s", \u26033, \u26034.toString());
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        this.theReportCategory.addCrashSectionCallable("IntCache", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return IntCache.getCacheSizes();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
    }

    public String getDescription() {
        return this.description;
    }

    public Throwable getCrashCause() {
        return this.cause;
    }

    public void getSectionsInStringBuilder(StringBuilder stringBuilder2) {
        StringBuilder stringBuilder2;
        if ((this.stacktrace == null || this.stacktrace.length <= 0) && this.crashReportSections.size() > 0) {
            this.stacktrace = (StackTraceElement[])ArrayUtils.subarray((Object[])this.crashReportSections.get(0).getStackTrace(), (int)0, (int)1);
        }
        if (this.stacktrace != null && this.stacktrace.length > 0) {
            stringBuilder2.append("-- Head --\n");
            stringBuilder2.append("Stacktrace:\n");
            for (StackTraceElement stackTraceElement : this.stacktrace) {
                stringBuilder2.append("\t").append("at ").append(stackTraceElement.toString());
                stringBuilder2.append("\n");
            }
            stringBuilder2.append("\n");
        }
        for (CrashReportCategory crashReportCategory : this.crashReportSections) {
            crashReportCategory.appendToStringBuilder(stringBuilder2);
            stringBuilder2.append("\n\n");
        }
        this.theReportCategory.appendToStringBuilder(stringBuilder2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public String getCauseStackTraceOrString() {
        StringWriter stringWriter = null;
        PrintWriter \u26032 = null;
        Throwable \u26033 = this.cause;
        if (\u26033.getMessage() == null) {
            if (\u26033 instanceof NullPointerException) {
                \u26033 = new NullPointerException(this.description);
            } else if (\u26033 instanceof StackOverflowError) {
                \u26033 = new StackOverflowError(this.description);
            } else if (\u26033 instanceof OutOfMemoryError) {
                \u26033 = new OutOfMemoryError(this.description);
            }
            \u26033.setStackTrace(this.cause.getStackTrace());
        }
        String \u26034 = \u26033.toString();
        try {
            stringWriter = new StringWriter();
            \u26032 = new PrintWriter(stringWriter);
            \u26033.printStackTrace(\u26032);
            \u26034 = stringWriter.toString();
        }
        catch (Throwable throwable) {
            IOUtils.closeQuietly((Writer)stringWriter);
            IOUtils.closeQuietly(\u26032);
            throw throwable;
        }
        IOUtils.closeQuietly((Writer)stringWriter);
        IOUtils.closeQuietly((Writer)\u26032);
        return \u26034;
    }

    public String getCompleteReport() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Crash Report ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(CrashReport.getWittyComment());
        stringBuilder.append("\n\n");
        stringBuilder.append("Time: ");
        stringBuilder.append(new SimpleDateFormat().format(new Date()));
        stringBuilder.append("\n");
        stringBuilder.append("Description: ");
        stringBuilder.append(this.description);
        stringBuilder.append("\n\n");
        stringBuilder.append(this.getCauseStackTraceOrString());
        stringBuilder.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");
        for (int i = 0; i < 87; ++i) {
            stringBuilder.append("-");
        }
        stringBuilder.append("\n\n");
        this.getSectionsInStringBuilder(stringBuilder);
        return stringBuilder.toString();
    }

    public File getFile() {
        return this.crashReportFile;
    }

    public boolean saveToFile(File file) {
        if (this.crashReportFile != null) {
            return false;
        }
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try {
            FileWriter fileWriter = new FileWriter(file);
            fileWriter.write(this.getCompleteReport());
            fileWriter.close();
            this.crashReportFile = file;
            return true;
        }
        catch (Throwable throwable) {
            logger.error("Could not save crash report to " + file, throwable);
            return false;
        }
    }

    public CrashReportCategory getCategory() {
        return this.theReportCategory;
    }

    public CrashReportCategory makeCategory(String string) {
        return this.makeCategoryDepth(string, 1);
    }

    public CrashReportCategory makeCategoryDepth(String string, int n) {
        CrashReportCategory crashReportCategory = new CrashReportCategory(this, string);
        if (this.firstCategoryInCrashReport) {
            int n2 = crashReportCategory.getPrunedStackTrace(n);
            StackTraceElement[] \u26032 = this.cause.getStackTrace();
            StackTraceElement \u26033 = null;
            StackTraceElement \u26034 = null;
            \u2603 = \u26032.length - n2;
            if (\u2603 < 0) {
                System.out.println("Negative index in crash report handler (" + \u26032.length + "/" + n2 + ")");
            }
            if (\u26032 != null && 0 <= \u2603 && \u2603 < \u26032.length) {
                \u26033 = \u26032[\u2603];
                if (\u26032.length + 1 - n2 < \u26032.length) {
                    \u26034 = \u26032[\u26032.length + 1 - n2];
                }
            }
            this.firstCategoryInCrashReport = crashReportCategory.firstTwoElementsOfStackTraceMatch(\u26033, \u26034);
            if (n2 > 0 && !this.crashReportSections.isEmpty()) {
                CrashReportCategory crashReportCategory2 = this.crashReportSections.get(this.crashReportSections.size() - 1);
                crashReportCategory2.trimStackTraceEntriesFromBottom(n2);
            } else if (\u26032 != null && \u26032.length >= n2 && 0 <= \u2603 && \u2603 < \u26032.length) {
                this.stacktrace = new StackTraceElement[\u2603];
                System.arraycopy(\u26032, 0, this.stacktrace, 0, this.stacktrace.length);
            } else {
                this.firstCategoryInCrashReport = false;
            }
        }
        this.crashReportSections.add(crashReportCategory);
        return crashReportCategory;
    }

    private static String getWittyComment() {
        String[] stringArray = new String[]{"Who set us up the TNT?", "Everything's going to plan. No, really, that was supposed to happen.", "Uh... Did I do that?", "Oops.", "Why did you do that?", "I feel sad now :(", "My bad.", "I'm sorry, Dave.", "I let you down. Sorry :(", "On the bright side, I bought you a teddy bear!", "Daisy, daisy...", "Oh - I know what I did wrong!", "Hey, that tickles! Hehehe!", "I blame Dinnerbone.", "You should try our sister game, Minceraft!", "Don't be sad. I'll do better next time, I promise!", "Don't be sad, have a hug! <3", "I just don't know what went wrong :(", "Shall we play a game?", "Quite honestly, I wouldn't worry myself about that.", "I bet Cylons wouldn't have this problem.", "Sorry :(", "Surprise! Haha. Well, this is awkward.", "Would you like a cupcake?", "Hi. I'm Minecraft, and I'm a crashaholic.", "Ooh. Shiny.", "This doesn't make any sense!", "Why is it breaking :(", "Don't do that.", "Ouch. That hurt :(", "You're mean.", "This is a token for 1 free hug. Redeem at your nearest Mojangsta: [~~HUG~~]", "There are four lights!", "But it works on my machine."};
        try {
            return stringArray[(int)(System.nanoTime() % (long)stringArray.length)];
        }
        catch (Throwable \u26032) {
            return "Witty comment unavailable :(";
        }
    }

    public static CrashReport makeCrashReport(Throwable throwable, String string) {
        CrashReport crashReport = throwable instanceof ReportedException ? ((ReportedException)throwable).getCrashReport() : new CrashReport(string, throwable);
        return crashReport;
    }
}

