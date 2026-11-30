package zomrat.clientlua.api;

import zomrat.clientother.zombies.data.BossState;
import zomrat.clientother.zombies.data.PowerUpState;
import zomrat.clientother.zombies.data.ZombiesHudData;
import zomrat.clientother.zombies.engine.ZombiesDetectionEngine;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class ZombiesAPI {

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("isInZombies", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                return LuaValue.valueOf(data != null && data.inZombiesGame);
            }
        });

        table.set("getMapName", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                return LuaValue.valueOf(data != null && data.map != null ? data.map.getDisplayName() : "None");
            }
        });

        table.set("getWave", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                return LuaValue.valueOf(data != null ? data.currentRound : 0);
            }
        });

        table.set("getRound", table.get("getWave"));

        table.set("getZombiesLeft", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                return LuaValue.valueOf(data != null ? data.zombiesLeft : 0);
            }
        });

        table.set("getLuckyChestRoom", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                return LuaValue.valueOf(data != null && data.luckyChest != null && data.luckyChest.currentRoom != null ? data.luckyChest.currentRoom : "Unknown");
            }
        });

        table.set("getPowerUps", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                if (data != null && data.activePowerUps != null) {
                    int index = 1;
                    for (PowerUpState pu : data.activePowerUps) {
                        LuaTable puTable = new LuaTable();
                        puTable.set("name", LuaValue.valueOf(pu.displayName));
                        puTable.set("remainingSeconds", LuaValue.valueOf(pu.remainingSeconds));
                        result.set(index++, puTable);
                    }
                }
                return result;
            }
        });

        table.set("getBosses", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
                if (data != null && data.activeBosses != null) {
                    int index = 1;
                    for (BossState boss : data.activeBosses) {
                        LuaTable bossTable = new LuaTable();
                        bossTable.set("name", LuaValue.valueOf(boss.displayName));
                        bossTable.set("threatLevel", LuaValue.valueOf(boss.threat != null ? boss.threat.name() : "BOSS"));
                        bossTable.set("health", LuaValue.valueOf(boss.health));
                        bossTable.set("maxHealth", LuaValue.valueOf(boss.maxHealth));
                        result.set(index++, bossTable);
                    }
                }
                return result;
            }
        });

        return table;
    }
}

