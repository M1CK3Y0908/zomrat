package zomrat.clientlua.api;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.*;

public class PathfindingAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("isWalkable", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int x = LuaArgHelper.optInt(a, 1, 0);
                int y = LuaArgHelper.optInt(a, 2, 0);
                int z = LuaArgHelper.optInt(a, 3, 0);
                return LuaValue.valueOf(checkWalkable(new BlockPos(x, y, z)));
            }
        });

        table.set("findPath", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.theWorld == null) return new LuaTable();
                int sx = LuaArgHelper.optInt(a, 1, 0);
                int sy = LuaArgHelper.optInt(a, 2, 0);
                int sz = LuaArgHelper.optInt(a, 3, 0);
                int tx = LuaArgHelper.optInt(a, 4, 0);
                int ty = LuaArgHelper.optInt(a, 5, 0);
                int tz = LuaArgHelper.optInt(a, 6, 0);
                int maxIterations = LuaArgHelper.optInt(a, 7, 500);

                BlockPos start = new BlockPos(sx, sy, sz);
                BlockPos target = new BlockPos(tx, ty, tz);

                List<BlockPos> path = aStar(start, target, maxIterations);
                LuaTable result = new LuaTable();
                int idx = 1;
                for (BlockPos p : path) {
                    LuaTable pt = new LuaTable();
                    pt.set("x", LuaValue.valueOf(p.getX()));
                    pt.set("y", LuaValue.valueOf(p.getY()));
                    pt.set("z", LuaValue.valueOf(p.getZ()));
                    result.set(idx++, pt);
                }
                return result;
            }
        });

        return table;
    }

    private static boolean checkWalkable(BlockPos pos) {
        if (mc.theWorld == null) return false;
        Block ground = mc.theWorld.getBlockState(pos.down()).getBlock();
        Block body = mc.theWorld.getBlockState(pos).getBlock();
        Block head = mc.theWorld.getBlockState(pos.up()).getBlock();

        boolean groundSolid = ground.isCollidable() && !(ground instanceof BlockAir);
        boolean bodyPassable = !body.isCollidable() || body instanceof BlockAir;
        boolean headPassable = !head.isCollidable() || head instanceof BlockAir;

        return groundSolid && bodyPassable && headPassable;
    }

    private static class Node implements Comparable<Node> {
        BlockPos pos;
        Node parent;
        double gCost;
        double hCost;

        Node(BlockPos pos, Node parent, double gCost, double hCost) {
            this.pos = pos;
            this.parent = parent;
            this.gCost = gCost;
            this.hCost = hCost;
        }

        double fCost() { return gCost + hCost; }

        @Override
        public int compareTo(Node o) {
            return Double.compare(this.fCost(), o.fCost());
        }
    }

    private static List<BlockPos> aStar(BlockPos start, BlockPos target, int maxIterations) {
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Map<BlockPos, Node> allNodes = new HashMap<>();
        Set<BlockPos> closedSet = new HashSet<>();

        Node startNode = new Node(start, null, 0, start.distanceSq(target));
        openSet.add(startNode);
        allNodes.put(start, startNode);

        int iterations = 0;
        Node closestNode = startNode;

        int[] dx = {1, -1, 0, 0, 1, -1, 1, -1};
        int[] dz = {0, 0, 1, -1, 1, -1, -1, 1};
        int[] dy = {0, 1, -1};

        while (!openSet.isEmpty() && iterations++ < maxIterations) {
            Node current = openSet.poll();
            if (current.hCost < closestNode.hCost) {
                closestNode = current;
            }

            if (current.pos.equals(target) || current.pos.distanceSq(target) <= 1.0) {
                return retracePath(current);
            }

            closedSet.add(current.pos);

            for (int yOffset : dy) {
                for (int i = 0; i < dx.length; i++) {
                    BlockPos neighborPos = current.pos.add(dx[i], yOffset, dz[i]);
                    if (closedSet.contains(neighborPos)) continue;
                    if (!checkWalkable(neighborPos)) continue;

                    double moveCost = (dx[i] != 0 && dz[i] != 0 ? 1.414 : 1.0) + (yOffset != 0 ? 1.2 : 0);
                    double g = current.gCost + moveCost;
                    double h = neighborPos.distanceSq(target);

                    Node neighbor = allNodes.get(neighborPos);
                    if (neighbor == null || g < neighbor.gCost) {
                        neighbor = new Node(neighborPos, current, g, h);
                        allNodes.put(neighborPos, neighbor);
                        openSet.add(neighbor);
                    }
                }
            }
        }

        return retracePath(closestNode);
    }

    private static List<BlockPos> retracePath(Node endNode) {
        List<BlockPos> path = new ArrayList<>();
        Node curr = endNode;
        while (curr != null) {
            path.add(0, curr.pos);
            curr = curr.parent;
        }
        return path;
    }
}
