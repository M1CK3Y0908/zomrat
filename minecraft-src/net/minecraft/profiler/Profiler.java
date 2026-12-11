/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.profiler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Profiler {
    private static final Logger logger = LogManager.getLogger();
    private final List<String> sectionList = Lists.newArrayList();
    private final List<Long> timestampList = Lists.newArrayList();
    public boolean profilingEnabled;
    private String profilingSection = "";
    private final Map<String, Long> profilingMap = Maps.newHashMap();

    public void clearProfiling() {
        this.profilingMap.clear();
        this.profilingSection = "";
        this.sectionList.clear();
    }

    public void startSection(String string) {
        if (!this.profilingEnabled) {
            return;
        }
        if (this.profilingSection.length() > 0) {
            this.profilingSection = this.profilingSection + ".";
        }
        this.profilingSection = this.profilingSection + string;
        this.sectionList.add(this.profilingSection);
        this.timestampList.add(System.nanoTime());
    }

    public void endSection() {
        if (!this.profilingEnabled) {
            return;
        }
        long l = System.nanoTime();
        \u2603 = this.timestampList.remove(this.timestampList.size() - 1);
        this.sectionList.remove(this.sectionList.size() - 1);
        \u2603 = l - \u2603;
        if (this.profilingMap.containsKey(this.profilingSection)) {
            this.profilingMap.put(this.profilingSection, this.profilingMap.get(this.profilingSection) + \u2603);
        } else {
            this.profilingMap.put(this.profilingSection, \u2603);
        }
        if (\u2603 > 100000000L) {
            logger.warn("Something's taking too long! '" + this.profilingSection + "' took aprox " + (double)\u2603 / 1000000.0 + " ms");
        }
        this.profilingSection = !this.sectionList.isEmpty() ? this.sectionList.get(this.sectionList.size() - 1) : "";
    }

    public List<Result> getProfilingData(String string2) {
        if (!this.profilingEnabled) {
            return null;
        }
        String string = string2;
        long l = this.profilingMap.containsKey("root") ? this.profilingMap.get("root") : 0L;
        long \u26037 = this.profilingMap.containsKey(string2) ? this.profilingMap.get(string2) : -1L;
        ArrayList \u26032 = Lists.newArrayList();
        if (string2.length() > 0) {
            string2 = string2 + ".";
        }
        long l2 = 0L;
        for (String string3 : this.profilingMap.keySet()) {
            if (string3.length() <= string2.length() || !string3.startsWith(string2) || string3.indexOf(".", string2.length() + 1) >= 0) continue;
            l2 += this.profilingMap.get(string3).longValue();
        }
        float \u26033 = l2;
        if (l2 < \u26037) {
            l2 = \u26037;
        }
        if (l < l2) {
            l = l2;
        }
        for (String string3 : this.profilingMap.keySet()) {
            if (string3.length() <= string2.length() || !string3.startsWith(string2) || string3.indexOf(".", string2.length() + 1) >= 0) continue;
            long l3 = this.profilingMap.get(string3);
            double \u26034 = (double)l3 * 100.0 / (double)l2;
            double \u26035 = (double)l3 * 100.0 / (double)l;
            String \u26036 = string3.substring(string2.length());
            \u26032.add(new Result(\u26036, \u26034, \u26035));
        }
        for (String string4 : this.profilingMap.keySet()) {
            this.profilingMap.put(string4, this.profilingMap.get(string4) * 999L / 1000L);
        }
        if ((float)l2 > \u26033) {
            \u26032.add(new Result("unspecified", (double)((float)l2 - \u26033) * 100.0 / (double)l2, (double)((float)l2 - \u26033) * 100.0 / (double)l));
        }
        Collections.sort(\u26032);
        \u26032.add(0, new Result(string, 100.0, (double)l2 * 100.0 / (double)l));
        return \u26032;
    }

    public void endStartSection(String string) {
        this.endSection();
        this.startSection(string);
    }

    public String getNameOfLastSection() {
        return this.sectionList.size() == 0 ? "[UNKNOWN]" : this.sectionList.get(this.sectionList.size() - 1);
    }

    public static final class Result
    implements Comparable<Result> {
        public double field_76332_a;
        public double field_76330_b;
        public String field_76331_c;

        public Result(String string, double d, double d2) {
            this.field_76331_c = string;
            this.field_76332_a = d;
            this.field_76330_b = d2;
        }

        @Override
        public int compareTo(Result result) {
            if (result.field_76332_a < this.field_76332_a) {
                return -1;
            }
            if (result.field_76332_a > this.field_76332_a) {
                return 1;
            }
            return result.field_76331_c.compareTo(this.field_76331_c);
        }

        public int getColor() {
            return (this.field_76331_c.hashCode() & 0xAAAAAA) + 0x444444;
        }

        @Override
        public /* synthetic */ int compareTo(Object object) {
            return this.compareTo((Result)object);
        }
    }
}

