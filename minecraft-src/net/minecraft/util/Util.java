/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import org.apache.logging.log4j.Logger;

public class Util {
    public static EnumOS getOSType() {
        String string = System.getProperty("os.name").toLowerCase();
        if (string.contains("win")) {
            return EnumOS.WINDOWS;
        }
        if (string.contains("mac")) {
            return EnumOS.OSX;
        }
        if (string.contains("solaris")) {
            return EnumOS.SOLARIS;
        }
        if (string.contains("sunos")) {
            return EnumOS.SOLARIS;
        }
        if (string.contains("linux")) {
            return EnumOS.LINUX;
        }
        if (string.contains("unix")) {
            return EnumOS.LINUX;
        }
        return EnumOS.UNKNOWN;
    }

    public static <V> V runTask(FutureTask<V> futureTask, Logger logger) {
        try {
            futureTask.run();
            return futureTask.get();
        }
        catch (ExecutionException executionException) {
            logger.fatal("Error executing task", (Throwable)executionException);
        }
        catch (InterruptedException interruptedException) {
            logger.fatal("Error executing task", (Throwable)interruptedException);
        }
        return null;
    }

    public static enum EnumOS {
        LINUX,
        SOLARIS,
        WINDOWS,
        OSX,
        UNKNOWN;

    }
}

