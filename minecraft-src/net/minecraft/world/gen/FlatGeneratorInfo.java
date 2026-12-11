/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.FlatLayerInfo;

public class FlatGeneratorInfo {
    private final List<FlatLayerInfo> flatLayers = Lists.newArrayList();
    private final Map<String, Map<String, String>> worldFeatures = Maps.newHashMap();
    private int biomeToUse;

    public int getBiome() {
        return this.biomeToUse;
    }

    public void setBiome(int n) {
        this.biomeToUse = n;
    }

    public Map<String, Map<String, String>> getWorldFeatures() {
        return this.worldFeatures;
    }

    public List<FlatLayerInfo> getFlatLayers() {
        return this.flatLayers;
    }

    public void func_82645_d() {
        int n = 0;
        for (FlatLayerInfo flatLayerInfo : this.flatLayers) {
            flatLayerInfo.setMinY(n);
            n += flatLayerInfo.getLayerCount();
        }
    }

    public String toString() {
        int n;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(3);
        stringBuilder.append(";");
        for (n = 0; n < this.flatLayers.size(); ++n) {
            if (n > 0) {
                stringBuilder.append(",");
            }
            stringBuilder.append(this.flatLayers.get(n).toString());
        }
        stringBuilder.append(";");
        stringBuilder.append(this.biomeToUse);
        if (!this.worldFeatures.isEmpty()) {
            stringBuilder.append(";");
            n = 0;
            for (Map.Entry<String, Map<String, String>> entry : this.worldFeatures.entrySet()) {
                if (n++ > 0) {
                    stringBuilder.append(",");
                }
                stringBuilder.append(entry.getKey().toLowerCase());
                Map<String, String> map = entry.getValue();
                if (map.isEmpty()) continue;
                stringBuilder.append("(");
                int \u26032 = 0;
                for (Map.Entry<String, String> entry2 : map.entrySet()) {
                    if (\u26032++ > 0) {
                        stringBuilder.append(" ");
                    }
                    stringBuilder.append(entry2.getKey());
                    stringBuilder.append("=");
                    stringBuilder.append(entry2.getValue());
                }
                stringBuilder.append(")");
            }
        } else {
            stringBuilder.append(";");
        }
        return stringBuilder.toString();
    }

    private static FlatLayerInfo func_180715_a(int n, String string, int n2) {
        Object object;
        String[] \u26035 = n >= 3 ? string.split("\\*", 2) : string.split("x", 2);
        int \u26032 = 1;
        int \u26033 = 0;
        if (\u26035.length == 2) {
            try {
                \u26032 = Integer.parseInt(\u26035[0]);
                if (n2 + \u26032 >= 256) {
                    \u26032 = 256 - n2;
                }
                if (\u26032 < 0) {
                    \u26032 = 0;
                }
            }
            catch (Throwable throwable) {
                return null;
            }
        }
        Block \u26034 = null;
        try {
            object = \u26035[\u26035.length - 1];
            if (n < 3) {
                \u26035 = ((String)object).split(":", 2);
                if (\u26035.length > 1) {
                    \u26033 = Integer.parseInt(\u26035[1]);
                }
                \u26034 = Block.getBlockById(Integer.parseInt(\u26035[0]));
            } else {
                \u26035 = ((String)object).split(":", 3);
                Block block = \u26034 = \u26035.length > 1 ? Block.getBlockFromName(\u26035[0] + ":" + \u26035[1]) : null;
                if (\u26034 != null) {
                    \u26033 = \u26035.length > 2 ? Integer.parseInt(\u26035[2]) : 0;
                } else {
                    \u26034 = Block.getBlockFromName(\u26035[0]);
                    if (\u26034 != null) {
                        int n3 = \u26033 = \u26035.length > 1 ? Integer.parseInt(\u26035[1]) : 0;
                    }
                }
                if (\u26034 == null) {
                    return null;
                }
            }
            if (\u26034 == Blocks.air) {
                \u26033 = 0;
            }
            if (\u26033 < 0 || \u26033 > 15) {
                \u26033 = 0;
            }
        }
        catch (Throwable throwable) {
            return null;
        }
        object = new FlatLayerInfo(n, \u26032, \u26034, \u26033);
        ((FlatLayerInfo)object).setMinY(n2);
        return object;
    }

    private static List<FlatLayerInfo> func_180716_a(int n, String string) {
        if (string == null || string.length() < 1) {
            return null;
        }
        ArrayList arrayList = Lists.newArrayList();
        String[] \u26032 = string.split(",");
        int \u26033 = 0;
        for (String string2 : \u26032) {
            FlatLayerInfo flatLayerInfo = FlatGeneratorInfo.func_180715_a(n, string2, \u26033);
            if (flatLayerInfo == null) {
                return null;
            }
            arrayList.add(flatLayerInfo);
            \u26033 += flatLayerInfo.getLayerCount();
        }
        return arrayList;
    }

    public static FlatGeneratorInfo createFlatGeneratorFromString(String string) {
        if (string == null) {
            return FlatGeneratorInfo.getDefaultFlatGenerator();
        }
        String[] stringArray = string.split(";", -1);
        int n = \u2603 = stringArray.length == 1 ? 0 : MathHelper.parseIntWithDefault(stringArray[0], 0);
        if (\u2603 < 0 || \u2603 > 3) {
            return FlatGeneratorInfo.getDefaultFlatGenerator();
        }
        FlatGeneratorInfo \u26032 = new FlatGeneratorInfo();
        int \u26033 = stringArray.length == 1 ? 0 : 1;
        if ((\u2603 = FlatGeneratorInfo.func_180716_a(\u2603, stringArray[\u26033++])) == null || \u2603.isEmpty()) {
            return FlatGeneratorInfo.getDefaultFlatGenerator();
        }
        \u26032.getFlatLayers().addAll(\u2603);
        \u26032.func_82645_d();
        int \u26034 = BiomeGenBase.plains.biomeID;
        if (\u2603 > 0 && stringArray.length > \u26033) {
            \u26034 = MathHelper.parseIntWithDefault(stringArray[\u26033++], \u26034);
        }
        \u26032.setBiome(\u26034);
        if (\u2603 > 0 && stringArray.length > \u26033) {
            for (String string2 : \u2603 = stringArray[\u26033++].toLowerCase().split(",")) {
                String[] stringArray2 = string2.split("\\(", 2);
                HashMap \u26035 = Maps.newHashMap();
                if (stringArray2[0].length() <= 0) continue;
                \u26032.getWorldFeatures().put(stringArray2[0], \u26035);
                if (stringArray2.length <= 1 || !stringArray2[1].endsWith(")") || stringArray2[1].length() <= 1) continue;
                \u2603 = stringArray2[1].substring(0, stringArray2[1].length() - 1).split(" ");
                for (int i = 0; i < \u2603.length; ++i) {
                    String[] stringArray3 = \u2603[i].split("=", 2);
                    if (stringArray3.length != 2) continue;
                    \u26035.put(stringArray3[0], stringArray3[1]);
                }
            }
        } else {
            \u26032.getWorldFeatures().put("village", Maps.newHashMap());
        }
        return \u26032;
    }

    public static FlatGeneratorInfo getDefaultFlatGenerator() {
        FlatGeneratorInfo flatGeneratorInfo = new FlatGeneratorInfo();
        flatGeneratorInfo.setBiome(BiomeGenBase.plains.biomeID);
        flatGeneratorInfo.getFlatLayers().add(new FlatLayerInfo(1, Blocks.bedrock));
        flatGeneratorInfo.getFlatLayers().add(new FlatLayerInfo(2, Blocks.dirt));
        flatGeneratorInfo.getFlatLayers().add(new FlatLayerInfo(1, Blocks.grass));
        flatGeneratorInfo.func_82645_d();
        flatGeneratorInfo.getWorldFeatures().put("village", Maps.newHashMap());
        return flatGeneratorInfo;
    }
}

