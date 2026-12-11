/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 *  com.google.common.collect.ComparisonChain
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 */
package net.minecraft.command;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public class PlayerSelector {
    private static final Pattern tokenPattern = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern intListPattern = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern keyValueListPattern = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
    private static final Set<String> WORLD_BINDING_ARGS = Sets.newHashSet((Object[])new String[]{"x", "y", "z", "dx", "dy", "dz", "rm", "r"});

    public static EntityPlayerMP matchOnePlayer(ICommandSender iCommandSender, String string) {
        return PlayerSelector.matchOneEntity(iCommandSender, string, EntityPlayerMP.class);
    }

    public static <T extends Entity> T matchOneEntity(ICommandSender iCommandSender, String string, Class<? extends T> clazz) {
        List<T> list = PlayerSelector.matchEntities(iCommandSender, string, clazz);
        return (T)(list.size() == 1 ? (Entity)list.get(0) : null);
    }

    public static IChatComponent matchEntitiesToChatComponent(ICommandSender iCommandSender, String string) {
        List<Entity> list = PlayerSelector.matchEntities(iCommandSender, string, Entity.class);
        if (list.isEmpty()) {
            return null;
        }
        ArrayList \u26032 = Lists.newArrayList();
        for (Entity entity : list) {
            \u26032.add(entity.getDisplayName());
        }
        return CommandBase.join(\u26032);
    }

    public static <T extends Entity> List<T> matchEntities(ICommandSender iCommandSender, String string, Class<? extends T> clazz) {
        Matcher matcher = tokenPattern.matcher(string);
        if (matcher.matches() && iCommandSender.canCommandSenderUseCommand(1, "@")) {
            Map<String, String> map = PlayerSelector.getArgumentMap(matcher.group(2));
            if (!PlayerSelector.isEntityTypeValid(iCommandSender, map)) {
                return Collections.emptyList();
            }
            String \u26032 = matcher.group(1);
            BlockPos \u26033 = PlayerSelector.func_179664_b(map, iCommandSender.getPosition());
            List<World> \u26034 = PlayerSelector.getWorlds(iCommandSender, map);
            ArrayList \u26035 = Lists.newArrayList();
            for (World world : \u26034) {
                if (world == null) continue;
                ArrayList arrayList = Lists.newArrayList();
                arrayList.addAll(PlayerSelector.func_179663_a(map, \u26032));
                arrayList.addAll(PlayerSelector.getXpLevelPredicates(map));
                arrayList.addAll(PlayerSelector.getGamemodePredicates(map));
                arrayList.addAll(PlayerSelector.getTeamPredicates(map));
                arrayList.addAll(PlayerSelector.getScorePredicates(map));
                arrayList.addAll(PlayerSelector.getNamePredicates(map));
                arrayList.addAll(PlayerSelector.func_180698_a(map, \u26033));
                arrayList.addAll(PlayerSelector.getRotationsPredicates(map));
                \u26035.addAll(PlayerSelector.filterResults(map, clazz, arrayList, \u26032, world, \u26033));
            }
            return PlayerSelector.func_179658_a(\u26035, map, iCommandSender, clazz, \u26032, \u26033);
        }
        return Collections.emptyList();
    }

    private static List<World> getWorlds(ICommandSender iCommandSender, Map<String, String> map) {
        ArrayList arrayList = Lists.newArrayList();
        if (PlayerSelector.func_179665_h(map)) {
            arrayList.add(iCommandSender.getEntityWorld());
        } else {
            Collections.addAll(arrayList, MinecraftServer.getServer().worldServers);
        }
        return arrayList;
    }

    private static <T extends Entity> boolean isEntityTypeValid(ICommandSender iCommandSender, Map<String, String> map) {
        String string = PlayerSelector.func_179651_b(map, "type");
        String string2 = string = string != null && string.startsWith("!") ? string.substring(1) : string;
        if (string != null && !EntityList.isStringValidEntityName(string)) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.entity.invalidType", string);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
            return false;
        }
        return true;
    }

    private static List<Predicate<Entity>> func_179663_a(Map<String, String> map, String string) {
        ArrayList arrayList = Lists.newArrayList();
        String \u26032 = PlayerSelector.func_179651_b(map, "type");
        boolean bl = \u2603 = \u26032 != null && \u26032.startsWith("!");
        if (\u2603) {
            \u26032 = \u26032.substring(1);
        }
        final String \u26033 = \u26032;
        boolean \u26034 = !string.equals("e");
        boolean bl2 = \u2603 = string.equals("r") && \u26032 != null;
        if (\u26032 != null && string.equals("e") || \u2603) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    return EntityList.isStringEntityName(entity, \u26033) != \u2603;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        } else if (\u26034) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    return entity instanceof EntityPlayer;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> getXpLevelPredicates(Map<String, String> map) {
        ArrayList arrayList = Lists.newArrayList();
        final int \u26032 = PlayerSelector.parseIntWithDefault(map, "lm", -1);
        final int \u26033 = PlayerSelector.parseIntWithDefault(map, "l", -1);
        if (\u26032 > -1 || \u26033 > -1) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    if (!(entity instanceof EntityPlayerMP)) {
                        return false;
                    }
                    EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entity;
                    return !(\u26032 > -1 && entityPlayerMP.experienceLevel < \u26032 || \u26033 > -1 && entityPlayerMP.experienceLevel > \u26033);
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> getGamemodePredicates(Map<String, String> map) {
        ArrayList arrayList = Lists.newArrayList();
        final int \u26032 = PlayerSelector.parseIntWithDefault(map, "m", WorldSettings.GameType.NOT_SET.getID());
        if (\u26032 != WorldSettings.GameType.NOT_SET.getID()) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    if (!(entity instanceof EntityPlayerMP)) {
                        return false;
                    }
                    EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entity;
                    return entityPlayerMP.theItemInWorldManager.getGameType().getID() == \u26032;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> getTeamPredicates(Map<String, String> map) {
        ArrayList arrayList = Lists.newArrayList();
        String \u26032 = PlayerSelector.func_179651_b(map, "team");
        boolean bl = \u2603 = \u26032 != null && \u26032.startsWith("!");
        if (\u2603) {
            \u26032 = \u26032.substring(1);
        }
        final String \u26033 = \u26032;
        if (\u26032 != null) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    if (!(entity instanceof EntityLivingBase)) {
                        return false;
                    }
                    EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
                    Team \u26032 = entityLivingBase.getTeam();
                    String \u260332 = \u26032 == null ? "" : \u26032.getRegisteredName();
                    return \u260332.equals(\u26033) != \u2603;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> getScorePredicates(Map<String, String> map) {
        ArrayList arrayList = Lists.newArrayList();
        final Map<String, Integer> \u26032 = PlayerSelector.func_96560_a(map);
        if (\u26032 != null && \u26032.size() > 0) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    Scoreboard scoreboard = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
                    for (Map.Entry entry : \u26032.entrySet()) {
                        String string = (String)entry.getKey();
                        boolean \u260322 = false;
                        if (string.endsWith("_min") && string.length() > 4) {
                            \u260322 = true;
                            string = string.substring(0, string.length() - 4);
                        }
                        if ((\u2603 = scoreboard.getObjective(string)) == null) {
                            return false;
                        }
                        String string2 = \u2603 = entity instanceof EntityPlayerMP ? entity.getName() : entity.getUniqueID().toString();
                        if (!scoreboard.entityHasObjective(\u2603, \u2603)) {
                            return false;
                        }
                        Score \u26033 = scoreboard.getValueFromObjective(\u2603, \u2603);
                        int \u26034 = \u26033.getScorePoints();
                        if (\u26034 < (Integer)entry.getValue() && \u260322) {
                            return false;
                        }
                        if (\u26034 <= (Integer)entry.getValue() || \u260322) continue;
                        return false;
                    }
                    return true;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> getNamePredicates(Map<String, String> map) {
        ArrayList arrayList = Lists.newArrayList();
        String \u26032 = PlayerSelector.func_179651_b(map, "name");
        boolean bl = \u2603 = \u26032 != null && \u26032.startsWith("!");
        if (\u2603) {
            \u26032 = \u26032.substring(1);
        }
        final String \u26033 = \u26032;
        if (\u26032 != null) {
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    return entity.getName().equals(\u26033) != \u2603;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> func_180698_a(Map<String, String> map, final BlockPos blockPos) {
        ArrayList arrayList = Lists.newArrayList();
        final int \u26032 = PlayerSelector.parseIntWithDefault(map, "rm", -1);
        final int \u26033 = PlayerSelector.parseIntWithDefault(map, "r", -1);
        if (blockPos != null && (\u26032 >= 0 || \u26033 >= 0)) {
            final int n = \u26032 * \u26032;
            \u2603 = \u26033 * \u26033;
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    int n2 = (int)entity.getDistanceSqToCenter(blockPos);
                    return !(\u26032 >= 0 && n2 < n || \u26033 >= 0 && n2 > \u2603);
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static List<Predicate<Entity>> getRotationsPredicates(Map<String, String> map2) {
        Map<String, String> map2;
        int n;
        ArrayList arrayList = Lists.newArrayList();
        if (map2.containsKey("rym") || map2.containsKey("ry")) {
            n = PlayerSelector.func_179650_a(PlayerSelector.parseIntWithDefault(map2, "rym", 0));
            \u2603 = PlayerSelector.func_179650_a(PlayerSelector.parseIntWithDefault(map2, "ry", 359));
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    int n2 = PlayerSelector.func_179650_a((int)Math.floor(entity.rotationYaw));
                    if (n > \u2603) {
                        return n2 >= n || n2 <= \u2603;
                    }
                    return n2 >= n && n2 <= \u2603;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        if (map2.containsKey("rxm") || map2.containsKey("rx")) {
            n = PlayerSelector.func_179650_a(PlayerSelector.parseIntWithDefault(map2, "rxm", 0));
            \u2603 = PlayerSelector.func_179650_a(PlayerSelector.parseIntWithDefault(map2, "rx", 359));
            arrayList.add(new Predicate<Entity>(){

                public boolean apply(Entity entity) {
                    int n2 = PlayerSelector.func_179650_a((int)Math.floor(entity.rotationPitch));
                    if (n > \u2603) {
                        return n2 >= n || n2 <= \u2603;
                    }
                    return n2 >= n && n2 <= \u2603;
                }

                public /* synthetic */ boolean apply(Object object) {
                    return this.apply((Entity)object);
                }
            });
        }
        return arrayList;
    }

    private static <T extends Entity> List<T> filterResults(Map<String, String> map, Class<? extends T> clazz, List<Predicate<Entity>> list, String string, World world, BlockPos blockPos2) {
        ArrayList arrayList = Lists.newArrayList();
        String \u26032 = PlayerSelector.func_179651_b(map, "type");
        \u26032 = \u26032 != null && \u26032.startsWith("!") ? \u26032.substring(1) : \u26032;
        boolean \u26033 = !string.equals("e");
        boolean \u26034 = string.equals("r") && \u26032 != null;
        int \u26035 = PlayerSelector.parseIntWithDefault(map, "dx", 0);
        int \u26036 = PlayerSelector.parseIntWithDefault(map, "dy", 0);
        int \u26037 = PlayerSelector.parseIntWithDefault(map, "dz", 0);
        int \u26038 = PlayerSelector.parseIntWithDefault(map, "r", -1);
        Predicate \u26039 = Predicates.and(list);
        Predicate \u260310 = Predicates.and(EntitySelectors.selectAnything, (Predicate)\u26039);
        if (blockPos2 != null) {
            int n = world.playerEntities.size();
            boolean bl = \u2603 = n < (\u2603 = world.loadedEntityList.size()) / 16;
            if (map.containsKey("dx") || map.containsKey("dy") || map.containsKey("dz")) {
                final AxisAlignedBB axisAlignedBB = PlayerSelector.func_179661_a(blockPos2, \u26035, \u26036, \u26037);
                if (\u26033 && \u2603 && !\u26034) {
                    Predicate<Entity> predicate = new Predicate<Entity>(){

                        public boolean apply(Entity entity) {
                            if (entity.posX < axisAlignedBB.minX || entity.posY < axisAlignedBB.minY || entity.posZ < axisAlignedBB.minZ) {
                                return false;
                            }
                            return !(entity.posX >= axisAlignedBB.maxX) && !(entity.posY >= axisAlignedBB.maxY) && !(entity.posZ >= axisAlignedBB.maxZ);
                        }

                        public /* synthetic */ boolean apply(Object object) {
                            return this.apply((Entity)object);
                        }
                    };
                    arrayList.addAll(world.getPlayers(clazz, Predicates.and((Predicate)\u260310, (Predicate)predicate)));
                } else {
                    arrayList.addAll(world.getEntitiesWithinAABB(clazz, axisAlignedBB, \u260310));
                }
            } else if (\u26038 >= 0) {
                BlockPos blockPos2;
                AxisAlignedBB \u260311 = new AxisAlignedBB(blockPos2.getX() - \u26038, blockPos2.getY() - \u26038, blockPos2.getZ() - \u26038, blockPos2.getX() + \u26038 + 1, blockPos2.getY() + \u26038 + 1, blockPos2.getZ() + \u26038 + 1);
                if (\u26033 && \u2603 && !\u26034) {
                    arrayList.addAll(world.getPlayers(clazz, \u260310));
                } else {
                    arrayList.addAll(world.getEntitiesWithinAABB(clazz, \u260311, \u260310));
                }
            } else if (string.equals("a")) {
                arrayList.addAll(world.getPlayers(clazz, \u26039));
            } else if (string.equals("p") || string.equals("r") && !\u26034) {
                arrayList.addAll(world.getPlayers(clazz, \u260310));
            } else {
                arrayList.addAll(world.getEntities(clazz, \u260310));
            }
        } else if (string.equals("a")) {
            arrayList.addAll(world.getPlayers(clazz, \u26039));
        } else if (string.equals("p") || string.equals("r") && !\u26034) {
            arrayList.addAll(world.getPlayers(clazz, \u260310));
        } else {
            arrayList.addAll(world.getEntities(clazz, \u260310));
        }
        return arrayList;
    }

    private static <T extends Entity> List<T> func_179658_a(List<T> arrayList2, Map<String, String> map, ICommandSender iCommandSender, Class<? extends T> clazz, String string, final BlockPos blockPos) {
        ArrayList arrayList2;
        int n = PlayerSelector.parseIntWithDefault(map, "c", string.equals("a") || string.equals("e") ? 0 : 1);
        if (string.equals("p") || string.equals("a") || string.equals("e")) {
            if (blockPos != null) {
                Collections.sort(arrayList2, new Comparator<Entity>(){

                    @Override
                    public int compare(Entity entity, Entity entity2) {
                        return ComparisonChain.start().compare(entity.getDistanceSq(blockPos), entity2.getDistanceSq(blockPos)).result();
                    }

                    @Override
                    public /* synthetic */ int compare(Object object, Object object2) {
                        return this.compare((Entity)object, (Entity)object2);
                    }
                });
            }
        } else if (string.equals("r")) {
            Collections.shuffle(arrayList2);
        }
        if ((\u2603 = iCommandSender.getCommandSenderEntity()) != null && clazz.isAssignableFrom(\u2603.getClass()) && n == 1 && arrayList2.contains(\u2603) && !"r".equals(string)) {
            arrayList2 = Lists.newArrayList((Object[])new Entity[]{\u2603});
        }
        if (n != 0) {
            if (n < 0) {
                Collections.reverse(arrayList2);
            }
            arrayList2 = arrayList2.subList(0, Math.min(Math.abs(n), arrayList2.size()));
        }
        return arrayList2;
    }

    private static AxisAlignedBB func_179661_a(BlockPos blockPos, int n, int n2, int n3) {
        boolean bl = n < 0;
        \u2603 = n2 < 0;
        \u2603 = n3 < 0;
        int \u26032 = blockPos.getX() + (bl ? n : 0);
        int \u26033 = blockPos.getY() + (\u2603 ? n2 : 0);
        int \u26034 = blockPos.getZ() + (\u2603 ? n3 : 0);
        int \u26035 = blockPos.getX() + (bl ? 0 : n) + 1;
        int \u26036 = blockPos.getY() + (\u2603 ? 0 : n2) + 1;
        int \u26037 = blockPos.getZ() + (\u2603 ? 0 : n3) + 1;
        return new AxisAlignedBB(\u26032, \u26033, \u26034, \u26035, \u26036, \u26037);
    }

    public static int func_179650_a(int n) {
        if ((n %= 360) >= 160) {
            n -= 360;
        }
        if (n < 0) {
            n += 360;
        }
        return n;
    }

    private static BlockPos func_179664_b(Map<String, String> map, BlockPos blockPos) {
        return new BlockPos(PlayerSelector.parseIntWithDefault(map, "x", blockPos.getX()), PlayerSelector.parseIntWithDefault(map, "y", blockPos.getY()), PlayerSelector.parseIntWithDefault(map, "z", blockPos.getZ()));
    }

    private static boolean func_179665_h(Map<String, String> map) {
        for (String string : WORLD_BINDING_ARGS) {
            if (!map.containsKey(string)) continue;
            return true;
        }
        return false;
    }

    private static int parseIntWithDefault(Map<String, String> map, String string, int n) {
        return map.containsKey(string) ? MathHelper.parseIntWithDefault(map.get(string), n) : n;
    }

    private static String func_179651_b(Map<String, String> map, String string) {
        return map.get(string);
    }

    public static Map<String, Integer> func_96560_a(Map<String, String> map) {
        HashMap hashMap = Maps.newHashMap();
        for (String string : map.keySet()) {
            if (!string.startsWith("score_") || string.length() <= "score_".length()) continue;
            hashMap.put(string.substring("score_".length()), MathHelper.parseIntWithDefault(map.get(string), 1));
        }
        return hashMap;
    }

    public static boolean matchesMultiplePlayers(String string) {
        Matcher matcher = tokenPattern.matcher(string);
        if (matcher.matches()) {
            Map<String, String> map = PlayerSelector.getArgumentMap(matcher.group(2));
            String \u26032 = matcher.group(1);
            int \u26033 = "a".equals(\u26032) || "e".equals(\u26032) ? 0 : 1;
            return PlayerSelector.parseIntWithDefault(map, "c", \u26033) != 1;
        }
        return false;
    }

    public static boolean hasArguments(String string) {
        return tokenPattern.matcher(string).matches();
    }

    private static Map<String, String> getArgumentMap(String string2) {
        String string2;
        Object object;
        HashMap hashMap = Maps.newHashMap();
        if (string2 == null) {
            return hashMap;
        }
        int \u26032 = 0;
        int \u26033 = -1;
        Matcher \u26034 = intListPattern.matcher(string2);
        while (\u26034.find()) {
            object = null;
            switch (\u26032++) {
                case 0: {
                    object = "x";
                    break;
                }
                case 1: {
                    object = "y";
                    break;
                }
                case 2: {
                    object = "z";
                    break;
                }
                case 3: {
                    object = "r";
                }
            }
            if (object != null && \u26034.group(1).length() > 0) {
                hashMap.put(object, \u26034.group(1));
            }
            \u26033 = \u26034.end();
        }
        if (\u26033 < string2.length()) {
            object = keyValueListPattern.matcher(\u26033 == -1 ? string2 : string2.substring(\u26033));
            while (((Matcher)object).find()) {
                hashMap.put(((Matcher)object).group(1), ((Matcher)object).group(2));
            }
        }
        return hashMap;
    }
}

