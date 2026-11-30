package zomrat.clientlua.api;

import zomrat.clientlua.simulation.SimulatedPlayer;
import zomrat.clientlua.simulation.SimulationWrapper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.*;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class WorldAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // 1. Entity Queries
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

        // 2. Block & Environment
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

        table.set("getBlockAt", table.get("getBlock"));

        table.set("getDimension", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld != null && mc.theWorld.provider != null) {
                    return LuaValue.valueOf(mc.theWorld.provider.getDimensionName());
                }
                return LuaValue.valueOf("");
            }
        });

        table.set("getScoreboard", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable list = new LuaTable();
                if (mc.theWorld != null) {
                    Scoreboard scoreboard = mc.theWorld.getScoreboard();
                    ScoreObjective objective = scoreboard.getObjectiveInDisplaySlot(1);
                    if (objective != null) {
                        Collection<Score> scores = scoreboard.getSortedScores(objective);
                        int idx = 1;
                        for (Score score : scores) {
                            ScorePlayerTeam team = scoreboard.getPlayersTeam(score.getPlayerName());
                            String name = ScorePlayerTeam.formatPlayerName(team, score.getPlayerName());
                            list.set(idx++, LuaValue.valueOf(name));
                        }
                    }
                }
                return list;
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

        // 3. Physics Simulation Engine
        table.set("createSimulation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                SimulatedPlayer sim = SimulatedPlayer.fromClientPlayer();
                return SimulationWrapper.wrap(sim);
            }
        });

        table.set("simulatePlayer", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int ticks = LuaArgHelper.optInt(args, 1, 10);
                SimulatedPlayer sim = SimulatedPlayer.fromClientPlayer();
                if (LuaArgHelper.getArgCount(args) >= 2) sim.moveForward = LuaArgHelper.optFloat(args, 2, sim.moveForward);
                if (LuaArgHelper.getArgCount(args) >= 3) sim.moveStrafe = LuaArgHelper.optFloat(args, 3, sim.moveStrafe);
                if (LuaArgHelper.getArgCount(args) >= 4) sim.jump = LuaArgHelper.optBoolean(args, 4, sim.jump);
                if (LuaArgHelper.getArgCount(args) >= 5) sim.sneak = LuaArgHelper.optBoolean(args, 5, sim.sneak);
                if (LuaArgHelper.getArgCount(args) >= 6) sim.rotationYaw = LuaArgHelper.optFloat(args, 6, sim.rotationYaw);
                if (LuaArgHelper.getArgCount(args) >= 7) sim.rotationPitch = LuaArgHelper.optFloat(args, 7, sim.rotationPitch);
                if (LuaArgHelper.getArgCount(args) >= 8) sim.sprinting = LuaArgHelper.optBoolean(args, 8, sim.sprinting);

                LuaTable trajectory = new LuaTable();
                for (int t = 1; t <= ticks; t++) {
                    sim.tick();
                    LuaTable step = new LuaTable();
                    step.set("x", LuaValue.valueOf(sim.posX));
                    step.set("y", LuaValue.valueOf(sim.posY));
                    step.set("z", LuaValue.valueOf(sim.posZ));
                    step.set("motionX", LuaValue.valueOf(sim.motionX));
                    step.set("motionY", LuaValue.valueOf(sim.motionY));
                    step.set("motionZ", LuaValue.valueOf(sim.motionZ));
                    step.set("onGround", LuaValue.valueOf(sim.onGround));
                    trajectory.set(t, step);
                }
                return trajectory;
            }
        });

        // 4. Raycasting Engine
        table.set("raycastBlock", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null || mc.theWorld == null) return LuaValue.NIL;
                double distance = LuaArgHelper.optDouble(args, 1, 4.5);
                float yaw = LuaArgHelper.optFloat(args, 2, mc.thePlayer.rotationYaw);
                float pitch = LuaArgHelper.optFloat(args, 3, mc.thePlayer.rotationPitch);

                Vec3 eyeVec = mc.thePlayer.getPositionEyes(1.0f);
                float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
                float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
                float f2 = -MathHelper.cos(-pitch * 0.017453292F);
                float f3 = MathHelper.sin(-pitch * 0.017453292F);
                Vec3 lookVec = new Vec3((double) (f1 * f2), (double) f3, (double) (f * f2));
                Vec3 sumVec = eyeVec.addVector(lookVec.xCoord * distance, lookVec.yCoord * distance, lookVec.zCoord * distance);

                MovingObjectPosition mop = mc.theWorld.rayTraceBlocks(eyeVec, sumVec, false, false, false);
                if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                    LuaTable res = new LuaTable();
                    res.set("x", LuaValue.valueOf(mop.getBlockPos().getX()));
                    res.set("y", LuaValue.valueOf(mop.getBlockPos().getY()));
                    res.set("z", LuaValue.valueOf(mop.getBlockPos().getZ()));
                    res.set("side", LuaValue.valueOf(mop.sideHit != null ? mop.sideHit.name() : "UP"));
                    res.set("hitX", LuaValue.valueOf(mop.hitVec.xCoord));
                    res.set("hitY", LuaValue.valueOf(mop.hitVec.yCoord));
                    res.set("hitZ", LuaValue.valueOf(mop.hitVec.zCoord));
                    return res;
                }
                return LuaValue.NIL;
            }
        });

        table.set("raycastEntity", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null || mc.theWorld == null) return LuaValue.NIL;
                double distance = LuaArgHelper.optDouble(args, 1, 3.0);
                float yaw = LuaArgHelper.optFloat(args, 2, mc.thePlayer.rotationYaw);
                float pitch = LuaArgHelper.optFloat(args, 3, mc.thePlayer.rotationPitch);

                Vec3 eyeVec = mc.thePlayer.getPositionEyes(1.0f);
                float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
                float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
                float f2 = -MathHelper.cos(-pitch * 0.017453292F);
                float f3 = MathHelper.sin(-pitch * 0.017453292F);
                Vec3 lookVec = new Vec3((double) (f1 * f2), (double) f3, (double) (f * f2));
                Vec3 reachVec = eyeVec.addVector(lookVec.xCoord * distance, lookVec.yCoord * distance, lookVec.zCoord * distance);

                Entity pointedEntity = null;
                Vec3 hitVec = null;
                List<Entity> list = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().addCoord(lookVec.xCoord * distance, lookVec.yCoord * distance, lookVec.zCoord * distance).expand(1.0, 1.0, 1.0));
                double closest = distance;

                for (Entity entity : list) {
                    if (entity instanceof EntityLivingBase && entity.canBeCollidedWith()) {
                        float border = entity.getCollisionBorderSize();
                        AxisAlignedBB aabb = entity.getEntityBoundingBox().expand(border, border, border);
                        MovingObjectPosition intercept = aabb.calculateIntercept(eyeVec, reachVec);
                        if (aabb.isVecInside(eyeVec)) {
                            if (closest >= 0.0D) {
                                pointedEntity = entity;
                                hitVec = intercept == null ? eyeVec : intercept.hitVec;
                                closest = 0.0D;
                            }
                        } else if (intercept != null) {
                            double distToHit = eyeVec.distanceTo(intercept.hitVec);
                            if (distToHit < closest || closest == 0.0D) {
                                pointedEntity = entity;
                                hitVec = intercept.hitVec;
                                closest = distToHit;
                            }
                        }
                    }
                }

                if (pointedEntity != null) {
                    LuaTable res = new LuaTable();
                    res.set("entity", EntityWrapper.wrap(pointedEntity));
                    res.set("distance", LuaValue.valueOf(closest));
                    if (hitVec != null) {
                        res.set("hitX", LuaValue.valueOf(hitVec.xCoord));
                        res.set("hitY", LuaValue.valueOf(hitVec.yCoord));
                        res.set("hitZ", LuaValue.valueOf(hitVec.zCoord));
                    }
                    return res;
                }
                return LuaValue.NIL;
            }
        });

        // 5. Block Placement
        table.set("canPlaceBlock", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld == null || mc.thePlayer == null) return LuaValue.FALSE;
                int x = LuaArgHelper.optInt(args, 1, 0);
                int y = LuaArgHelper.optInt(args, 2, 0);
                int z = LuaArgHelper.optInt(args, 3, 0);
                String sideStr = LuaArgHelper.optString(args, 4, "UP");
                EnumFacing side = EnumFacing.UP;
                try { side = EnumFacing.valueOf(sideStr.toUpperCase()); } catch (Exception ignored) {}
                ItemStack stack = mc.thePlayer.getHeldItem();
                if (stack != null && stack.getItem() instanceof ItemBlock) {
                    ItemBlock ib = (ItemBlock) stack.getItem();
                    boolean can = ib.canPlaceBlockOnSide(mc.theWorld, new BlockPos(x, y, z), side, mc.thePlayer, stack);
                    return LuaValue.valueOf(can);
                }
                return LuaValue.FALSE;
            }
        });

        table.set("placeBlock", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld == null || mc.thePlayer == null || mc.playerController == null) return LuaValue.FALSE;
                int x = LuaArgHelper.optInt(args, 1, 0);
                int y = LuaArgHelper.optInt(args, 2, 0);
                int z = LuaArgHelper.optInt(args, 3, 0);
                String sideStr = LuaArgHelper.optString(args, 4, "UP");
                EnumFacing side = EnumFacing.UP;
                try { side = EnumFacing.valueOf(sideStr.toUpperCase()); } catch (Exception ignored) {}
                float hx = LuaArgHelper.optFloat(args, 5, 0.5f);
                float hy = LuaArgHelper.optFloat(args, 6, 0.5f);
                float hz = LuaArgHelper.optFloat(args, 7, 0.5f);
                boolean success = mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem(), new BlockPos(x, y, z), side, new Vec3(hx, hy, hz));
                return LuaValue.valueOf(success);
            }
        });

        // 6. Advanced World Scanning & Tile Entities
        table.set("searchBlocks", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable list = new LuaTable();
                if (mc.theWorld == null || mc.thePlayer == null) return list;
                int radius = Math.min(32, LuaArgHelper.optInt(args, 1, 10));
                int targetId = LuaArgHelper.optInt(args, 2, -1);
                String targetName = LuaArgHelper.optString(args, 2, "").toLowerCase();

                int px = (int) mc.thePlayer.posX;
                int py = (int) mc.thePlayer.posY;
                int pz = (int) mc.thePlayer.posZ;
                int count = 1;

                for (int x = px - radius; x <= px + radius; x++) {
                    for (int y = Math.max(0, py - radius); y <= Math.min(255, py + radius); y++) {
                        for (int z = pz - radius; z <= pz + radius; z++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            net.minecraft.block.Block b = mc.theWorld.getBlockState(pos).getBlock();
                            if (b instanceof net.minecraft.block.BlockAir) continue;
                            int bid = net.minecraft.block.Block.getIdFromBlock(b);

                            boolean match = false;
                            if (targetId != -1 && bid == targetId) match = true;
                            else if (!targetName.isEmpty() && (b.getLocalizedName().toLowerCase().contains(targetName) || b.getUnlocalizedName().toLowerCase().contains(targetName))) match = true;

                            if (match) {
                                LuaTable entry = new LuaTable();
                                entry.set("x", LuaValue.valueOf(x));
                                entry.set("y", LuaValue.valueOf(y));
                                entry.set("z", LuaValue.valueOf(z));
                                entry.set("id", LuaValue.valueOf(bid));
                                entry.set("name", LuaValue.valueOf(b.getLocalizedName()));
                                list.set(count++, entry);
                                if (count > 200) return list;
                            }
                        }
                    }
                }
                return list;
            }
        });

        table.set("getSignText", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable lines = new LuaTable();
                if (mc.theWorld == null) return lines;
                int x = LuaArgHelper.optInt(args, 1, 0);
                int y = LuaArgHelper.optInt(args, 2, 0);
                int z = LuaArgHelper.optInt(args, 3, 0);
                net.minecraft.tileentity.TileEntity te = mc.theWorld.getTileEntity(new BlockPos(x, y, z));
                if (te instanceof net.minecraft.tileentity.TileEntitySign) {
                    net.minecraft.tileentity.TileEntitySign sign = (net.minecraft.tileentity.TileEntitySign) te;
                    for (int i = 0; i < sign.signText.length; i++) {
                        lines.set(i + 1, LuaValue.valueOf(sign.signText[i] != null ? sign.signText[i].getUnformattedText() : ""));
                    }
                }
                return lines;
            }
        });

        table.set("getBlockHardness", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld == null) return LuaValue.valueOf(1.0f);
                int x = LuaArgHelper.optInt(args, 1, 0);
                int y = LuaArgHelper.optInt(args, 2, 0);
                int z = LuaArgHelper.optInt(args, 3, 0);
                BlockPos pos = new BlockPos(x, y, z);
                net.minecraft.block.Block b = mc.theWorld.getBlockState(pos).getBlock();
                return LuaValue.valueOf(b.getBlockHardness(mc.theWorld, pos));
            }
        });

        table.set("getBlockSlipperiness", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld == null) return LuaValue.valueOf(0.6f);
                int x = LuaArgHelper.optInt(args, 1, 0);
                int y = LuaArgHelper.optInt(args, 2, 0);
                int z = LuaArgHelper.optInt(args, 3, 0);
                BlockPos pos = new BlockPos(x, y, z);
                net.minecraft.block.Block b = mc.theWorld.getBlockState(pos).getBlock();
                return LuaValue.valueOf(b.slipperiness);
            }
        });

        table.set("spawnParticle", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.theWorld == null) return LuaValue.NIL;
                String name = LuaArgHelper.optString(args, 1, "crit");
                double x = LuaArgHelper.optDouble(args, 2, 0);
                double y = LuaArgHelper.optDouble(args, 3, 0);
                double z = LuaArgHelper.optDouble(args, 4, 0);
                double vx = LuaArgHelper.optDouble(args, 5, 0);
                double vy = LuaArgHelper.optDouble(args, 6, 0);
                double vz = LuaArgHelper.optDouble(args, 7, 0);
                try {
                    net.minecraft.util.EnumParticleTypes type = net.minecraft.util.EnumParticleTypes.valueOf(name.toUpperCase());
                    mc.theWorld.spawnParticle(type, x, y, z, vx, vy, vz);
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
