/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.properties.Property
 */
package net.minecraft.nbt;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StringUtils;

public final class NBTUtil {
    public static GameProfile readGameProfileFromNBT(NBTTagCompound nBTTagCompound) {
        String string = null;
        \u2603 = null;
        if (nBTTagCompound.hasKey("Name", 8)) {
            string = nBTTagCompound.getString("Name");
        }
        if (nBTTagCompound.hasKey("Id", 8)) {
            \u2603 = nBTTagCompound.getString("Id");
        }
        if (!StringUtils.isNullOrEmpty(string) || !StringUtils.isNullOrEmpty(\u2603)) {
            UUID uUID;
            try {
                uUID = UUID.fromString(\u2603);
            }
            catch (Throwable throwable) {
                uUID = null;
            }
            GameProfile \u26032 = new GameProfile(uUID, string);
            if (nBTTagCompound.hasKey("Properties", 10)) {
                NBTTagCompound nBTTagCompound2 = nBTTagCompound.getCompoundTag("Properties");
                for (String string2 : nBTTagCompound2.getKeySet()) {
                    NBTTagList nBTTagList = nBTTagCompound2.getTagList(string2, 10);
                    for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                        NBTTagCompound nBTTagCompound3 = nBTTagList.getCompoundTagAt(i);
                        String \u26033 = nBTTagCompound3.getString("Value");
                        if (nBTTagCompound3.hasKey("Signature", 8)) {
                            \u26032.getProperties().put((Object)string2, (Object)new Property(string2, \u26033, nBTTagCompound3.getString("Signature")));
                            continue;
                        }
                        \u26032.getProperties().put((Object)string2, (Object)new Property(string2, \u26033));
                    }
                }
            }
            return \u26032;
        }
        return null;
    }

    public static NBTTagCompound writeGameProfile(NBTTagCompound nBTTagCompound2, GameProfile gameProfile) {
        NBTTagCompound nBTTagCompound2;
        if (!StringUtils.isNullOrEmpty(gameProfile.getName())) {
            nBTTagCompound2.setString("Name", gameProfile.getName());
        }
        if (gameProfile.getId() != null) {
            nBTTagCompound2.setString("Id", gameProfile.getId().toString());
        }
        if (!gameProfile.getProperties().isEmpty()) {
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            for (String string : gameProfile.getProperties().keySet()) {
                NBTTagList nBTTagList = new NBTTagList();
                for (Property property : gameProfile.getProperties().get((Object)string)) {
                    NBTTagCompound nBTTagCompound4 = new NBTTagCompound();
                    nBTTagCompound4.setString("Value", property.getValue());
                    if (property.hasSignature()) {
                        nBTTagCompound4.setString("Signature", property.getSignature());
                    }
                    nBTTagList.appendTag(nBTTagCompound4);
                }
                nBTTagCompound3.setTag(string, nBTTagList);
            }
            nBTTagCompound2.setTag("Properties", nBTTagCompound3);
        }
        return nBTTagCompound2;
    }

    public static boolean func_181123_a(NBTBase nBTBase3, NBTBase nBTBase2, boolean bl) {
        NBTBase nBTBase3;
        if (nBTBase3 == nBTBase2) {
            return true;
        }
        if (nBTBase3 == null) {
            return true;
        }
        if (nBTBase2 == null) {
            return false;
        }
        if (!nBTBase3.getClass().equals(nBTBase2.getClass())) {
            return false;
        }
        if (nBTBase3 instanceof NBTTagCompound) {
            NBTTagCompound nBTTagCompound = (NBTTagCompound)nBTBase3;
            \u2603 = (NBTTagCompound)nBTBase2;
            for (String string : nBTTagCompound.getKeySet()) {
                NBTBase nBTBase4 = nBTTagCompound.getTag(string);
                if (NBTUtil.func_181123_a(nBTBase4, \u2603.getTag(string), bl)) continue;
                return false;
            }
            return true;
        }
        if (nBTBase3 instanceof NBTTagList && bl) {
            NBTTagList nBTTagList = (NBTTagList)nBTBase3;
            \u2603 = (NBTTagList)nBTBase2;
            if (nBTTagList.tagCount() == 0) {
                return \u2603.tagCount() == 0;
            }
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                NBTBase nBTBase5 = nBTTagList.get(i);
                boolean \u26032 = false;
                for (int j = 0; j < \u2603.tagCount(); ++j) {
                    if (!NBTUtil.func_181123_a(nBTBase5, \u2603.get(j), bl)) continue;
                    \u26032 = true;
                    break;
                }
                if (\u26032) continue;
                return false;
            }
            return true;
        }
        return nBTBase3.equals(nBTBase2);
    }
}

