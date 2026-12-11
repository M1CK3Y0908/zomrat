/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class CommandSummon
extends CommandBase {
    @Override
    public String getCommandName() {
        return "summon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.summon.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 1) {
            throw new WrongUsageException("commands.summon.usage", new Object[0]);
        }
        String string = stringArray[0];
        BlockPos \u26032 = iCommandSender.getPosition();
        Vec3 \u26033 = iCommandSender.getPositionVector();
        double \u26034 = \u26033.xCoord;
        double \u26035 = \u26033.yCoord;
        double \u26036 = \u26033.zCoord;
        if (stringArray.length >= 4) {
            \u26034 = CommandSummon.parseDouble(\u26034, stringArray[1], true);
            \u26035 = CommandSummon.parseDouble(\u26035, stringArray[2], false);
            \u26036 = CommandSummon.parseDouble(\u26036, stringArray[3], true);
            \u26032 = new BlockPos(\u26034, \u26035, \u26036);
        }
        if (!(\u2603 = iCommandSender.getEntityWorld()).isBlockLoaded(\u26032)) {
            throw new CommandException("commands.summon.outOfWorld", new Object[0]);
        }
        if ("LightningBolt".equals(string)) {
            \u2603.addWeatherEffect(new EntityLightningBolt(\u2603, \u26034, \u26035, \u26036));
            CommandSummon.notifyOperators(iCommandSender, (ICommand)this, "commands.summon.success", new Object[0]);
            return;
        }
        NBTTagCompound \u26037 = new NBTTagCompound();
        boolean \u26038 = false;
        if (stringArray.length >= 5) {
            Object object = CommandSummon.getChatComponentFromNthArg(iCommandSender, stringArray, 4);
            try {
                \u26037 = JsonToNBT.getTagFromJson(object.getUnformattedText());
                \u26038 = true;
            }
            catch (NBTException \u26039) {
                throw new CommandException("commands.summon.tagError", \u26039.getMessage());
            }
        }
        \u26037.setString("id", string);
        try {
            object = EntityList.createEntityFromNBT(\u26037, \u2603);
        }
        catch (RuntimeException runtimeException) {
            throw new CommandException("commands.summon.failed", new Object[0]);
        }
        if (object == null) {
            throw new CommandException("commands.summon.failed", new Object[0]);
        }
        ((Entity)object).setLocationAndAngles(\u26034, \u26035, \u26036, ((Entity)object).rotationYaw, ((Entity)object).rotationPitch);
        if (!\u26038 && object instanceof EntityLiving) {
            ((EntityLiving)object).onInitialSpawn(\u2603.getDifficultyForLocation(new BlockPos((Entity)object)), null);
        }
        \u2603.spawnEntityInWorld((Entity)object);
        Object \u260311 = object;
        NBTTagCompound \u260310 = \u26037;
        while (\u260311 != null && \u260310.hasKey("Riding", 10)) {
            Entity entity = EntityList.createEntityFromNBT(\u260310.getCompoundTag("Riding"), \u2603);
            if (entity != null) {
                entity.setLocationAndAngles(\u26034, \u26035, \u26036, entity.rotationYaw, entity.rotationPitch);
                \u2603.spawnEntityInWorld(entity);
                ((Entity)\u260311).mountEntity(entity);
            }
            \u260311 = entity;
            \u260310 = \u260310.getCompoundTag("Riding");
        }
        CommandSummon.notifyOperators(iCommandSender, (ICommand)this, "commands.summon.success", new Object[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandSummon.getListOfStringsMatchingLastWord(stringArray, EntityList.getEntityNameList());
        }
        if (stringArray.length > 1 && stringArray.length <= 4) {
            return CommandSummon.func_175771_a(stringArray, 1, blockPos);
        }
        return null;
    }
}

