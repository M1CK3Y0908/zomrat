/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class CommandTeleport
extends CommandBase {
    @Override
    public String getCommandName() {
        return "tp";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.tp.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 1) {
            throw new WrongUsageException("commands.tp.usage", new Object[0]);
        }
        int \u26032 = 0;
        if (stringArray.length == 2 || stringArray.length == 4 || stringArray.length == 6) {
            Entity entity = CommandTeleport.getEntity(iCommandSender, stringArray[0]);
            \u26032 = 1;
        } else {
            entity = CommandTeleport.getCommandSenderAsPlayer(iCommandSender);
        }
        if (stringArray.length == 1 || stringArray.length == 2) {
            \u2603 = CommandTeleport.getEntity(iCommandSender, stringArray[stringArray.length - 1]);
            if (\u2603.worldObj != entity.worldObj) {
                throw new CommandException("commands.tp.notSameDimension", new Object[0]);
            }
            entity.mountEntity(null);
            if (entity instanceof EntityPlayerMP) {
                ((EntityPlayerMP)entity).playerNetServerHandler.setPlayerLocation(\u2603.posX, \u2603.posY, \u2603.posZ, \u2603.rotationYaw, \u2603.rotationPitch);
            } else {
                entity.setLocationAndAngles(\u2603.posX, \u2603.posY, \u2603.posZ, \u2603.rotationYaw, \u2603.rotationPitch);
            }
            CommandTeleport.notifyOperators(iCommandSender, (ICommand)this, "commands.tp.success", entity.getName(), \u2603.getName());
            return;
        }
        if (stringArray.length < \u26032 + 3) {
            throw new WrongUsageException("commands.tp.usage", new Object[0]);
        }
        if (entity.worldObj == null) {
            return;
        }
        int n = \u26032;
        CommandBase.CoordinateArg \u26033 = CommandTeleport.parseCoordinate(entity.posX, stringArray[n++], true);
        CommandBase.CoordinateArg \u26034 = CommandTeleport.parseCoordinate(entity.posY, stringArray[n++], 0, 0, false);
        CommandBase.CoordinateArg \u26035 = CommandTeleport.parseCoordinate(entity.posZ, stringArray[n++], true);
        CommandBase.CoordinateArg \u26036 = CommandTeleport.parseCoordinate(entity.rotationYaw, stringArray.length > n ? stringArray[n++] : "~", false);
        CommandBase.CoordinateArg \u26037 = CommandTeleport.parseCoordinate(entity.rotationPitch, stringArray.length > n ? stringArray[n] : "~", false);
        if (entity instanceof EntityPlayerMP) {
            EnumSet<S08PacketPlayerPosLook.EnumFlags> enumSet = EnumSet.noneOf(S08PacketPlayerPosLook.EnumFlags.class);
            if (\u26033.func_179630_c()) {
                enumSet.add(S08PacketPlayerPosLook.EnumFlags.X);
            }
            if (\u26034.func_179630_c()) {
                enumSet.add(S08PacketPlayerPosLook.EnumFlags.Y);
            }
            if (\u26035.func_179630_c()) {
                enumSet.add(S08PacketPlayerPosLook.EnumFlags.Z);
            }
            if (\u26037.func_179630_c()) {
                enumSet.add(S08PacketPlayerPosLook.EnumFlags.X_ROT);
            }
            if (\u26036.func_179630_c()) {
                enumSet.add(S08PacketPlayerPosLook.EnumFlags.Y_ROT);
            }
            float \u26038 = (float)\u26036.func_179629_b();
            if (!\u26036.func_179630_c()) {
                \u26038 = MathHelper.wrapAngleTo180_float(\u26038);
            }
            float \u26039 = (float)\u26037.func_179629_b();
            if (!\u26037.func_179630_c()) {
                \u26039 = MathHelper.wrapAngleTo180_float(\u26039);
            }
            if (\u26039 > 90.0f || \u26039 < -90.0f) {
                \u26039 = MathHelper.wrapAngleTo180_float(180.0f - \u26039);
                \u26038 = MathHelper.wrapAngleTo180_float(\u26038 + 180.0f);
            }
            entity.mountEntity(null);
            ((EntityPlayerMP)entity).playerNetServerHandler.setPlayerLocation(\u26033.func_179629_b(), \u26034.func_179629_b(), \u26035.func_179629_b(), \u26038, \u26039, enumSet);
            entity.setRotationYawHead(\u26038);
        } else {
            float \u260310 = (float)MathHelper.wrapAngleTo180_double(\u26036.func_179628_a());
            float \u260311 = (float)MathHelper.wrapAngleTo180_double(\u26037.func_179628_a());
            if (\u260311 > 90.0f || \u260311 < -90.0f) {
                \u260311 = MathHelper.wrapAngleTo180_float(180.0f - \u260311);
                \u260310 = MathHelper.wrapAngleTo180_float(\u260310 + 180.0f);
            }
            entity.setLocationAndAngles(\u26033.func_179628_a(), \u26034.func_179628_a(), \u26035.func_179628_a(), \u260310, \u260311);
            entity.setRotationYawHead(\u260310);
        }
        CommandTeleport.notifyOperators(iCommandSender, (ICommand)this, "commands.tp.success.coordinates", entity.getName(), \u26033.func_179628_a(), \u26034.func_179628_a(), \u26035.func_179628_a());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1 || stringArray.length == 2) {
            return CommandTeleport.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

