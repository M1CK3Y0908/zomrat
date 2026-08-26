package arcadium.clientlua.api;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.List;

public class WorldAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("getEntities", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                if (mc.theWorld != null) {
                    List<Entity> list = mc.theWorld.loadedEntityList;
                    for (int i = 0; i < list.size(); i++) {
                        Entity e = list.get(i);
                        if (e != null) {
                            result.set(i + 1, EntityWrapper.wrap(e));
                        }
                    }
                }
                return result;
            }
        });

        table.set("getPlayers", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                if (mc.theWorld != null) {
                    List<EntityPlayer> list = mc.theWorld.playerEntities;
                    for (int i = 0; i < list.size(); i++) {
                        EntityPlayer p = list.get(i);
                        if (p != null) {
                            result.set(i + 1, EntityWrapper.wrap(p));
                        }
                    }
                }
                return result;
            }
        });

        table.set("getMobs", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                if (mc.theWorld != null) {
                    int index = 1;
                    for (Entity e : mc.theWorld.loadedEntityList) {
                        if (e instanceof EntityMob) {
                            result.set(index++, EntityWrapper.wrap(e));
                        }
                    }
                }
                return result;
            }
        });

        table.set("getAnimals", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                if (mc.theWorld != null) {
                    int index = 1;
                    for (Entity e : mc.theWorld.loadedEntityList) {
                        if (e instanceof EntityAnimal) {
                            result.set(index++, EntityWrapper.wrap(e));
                        }
                    }
                }
                return result;
            }
        });

        table.set("getItems", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                if (mc.theWorld != null) {
                    int index = 1;
                    for (Entity e : mc.theWorld.loadedEntityList) {
                        if (e instanceof EntityItem) {
                            result.set(index++, EntityWrapper.wrap(e));
                        }
                    }
                }
                return result;
            }
        });

        table.set("getEntityById", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld != null && LuaArgHelper.getArgCount(args) >= 1) {
                    int id = LuaArgHelper.optInt(args, 1, -1);
                    Entity e = mc.theWorld.getEntityByID(id);
                    if (e != null) {
                        return EntityWrapper.wrap(e);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("getNearestEntity", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld == null || mc.thePlayer == null) return LuaValue.NIL;
                double maxDist = LuaArgHelper.optDouble(args, 1, 6.0);
                String typeFilter = LuaArgHelper.optString(args, 2, "all").toLowerCase();

                Entity nearest = null;
                double closestDist = maxDist;

                for (Entity e : mc.theWorld.loadedEntityList) {
                    if (e == mc.thePlayer || e.isDead) continue;
                    if (typeFilter.equals("player") && !(e instanceof EntityPlayer)) continue;
                    if (typeFilter.equals("mob") && !(e instanceof EntityMob)) continue;
                    if (typeFilter.equals("animal") && !(e instanceof EntityAnimal)) continue;

                    double d = mc.thePlayer.getDistanceToEntity(e);
                    if (d < closestDist) {
                        closestDist = d;
                        nearest = e;
                    }
                }

                return nearest != null ? EntityWrapper.wrap(nearest) : LuaValue.NIL;
            }
        });

        table.set("getEntitiesInAABB", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable result = new LuaTable();
                if (mc.theWorld != null && LuaArgHelper.getArgCount(args) >= 6) {
                    double minX = LuaArgHelper.optDouble(args, 1, 0);
                    double minY = LuaArgHelper.optDouble(args, 2, 0);
                    double minZ = LuaArgHelper.optDouble(args, 3, 0);
                    double maxX = LuaArgHelper.optDouble(args, 4, 0);
                    double maxY = LuaArgHelper.optDouble(args, 5, 0);
                    double maxZ = LuaArgHelper.optDouble(args, 6, 0);
                    AxisAlignedBB bb = new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
                    List<Entity> list = mc.theWorld.getEntitiesWithinAABB(Entity.class, bb);
                    for (int i = 0; i < list.size(); i++) {
                        result.set(i + 1, EntityWrapper.wrap(list.get(i)));
                    }
                }
                return result;
            }
        });

        table.set("getBlock", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld != null && LuaArgHelper.getArgCount(args) >= 3) {
                    int x = (int) Math.floor(LuaArgHelper.optDouble(args, 1, 0));
                    int y = (int) Math.floor(LuaArgHelper.optDouble(args, 2, 0));
                    int z = (int) Math.floor(LuaArgHelper.optDouble(args, 3, 0));
                    BlockPos pos = new BlockPos(x, y, z);
                    IBlockState state = mc.theWorld.getBlockState(pos);
                    Block block = state.getBlock();
                    return BlockWrapper.wrap(block, pos, state);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getTime", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.theWorld != null ? mc.theWorld.getWorldTime() : 0);
            }
        });

        table.set("setTime", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld != null && LuaArgHelper.getArgCount(args) >= 1) {
                    long time = (long) LuaArgHelper.optDouble(args, 1, 0);
                    mc.theWorld.setWorldTime(time);
                }
                return LuaValue.NIL;
            }
        });

        table.set("isRaining", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.theWorld != null && mc.theWorld.isRaining());
            }
        });

        table.set("isThundering", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.theWorld != null && mc.theWorld.isThundering());
            }
        });

        table.set("playSound", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld != null && LuaArgHelper.getArgCount(args) >= 4) {
                    String name = LuaArgHelper.optString(args, 1, "");
                    double x = LuaArgHelper.optDouble(args, 2, 0);
                    double y = LuaArgHelper.optDouble(args, 3, 0);
                    double z = LuaArgHelper.optDouble(args, 4, 0);
                    float volume = LuaArgHelper.optFloat(args, 5, 1.0f);
                    float pitch = LuaArgHelper.optFloat(args, 6, 1.0f);
                    mc.theWorld.playSound(x, y, z, name, volume, pitch, false);
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

