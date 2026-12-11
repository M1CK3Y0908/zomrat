/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 */
package net.minecraft.command.server;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.Callable;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;

public abstract class CommandBlockLogic
implements ICommandSender {
    private static final SimpleDateFormat timestampFormat = new SimpleDateFormat("HH:mm:ss");
    private int successCount;
    private boolean trackOutput = true;
    private IChatComponent lastOutput = null;
    private String commandStored = "";
    private String customName = "@";
    private final CommandResultStats resultStats = new CommandResultStats();

    public int getSuccessCount() {
        return this.successCount;
    }

    public IChatComponent getLastOutput() {
        return this.lastOutput;
    }

    public void writeDataToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setString("Command", this.commandStored);
        nBTTagCompound.setInteger("SuccessCount", this.successCount);
        nBTTagCompound.setString("CustomName", this.customName);
        nBTTagCompound.setBoolean("TrackOutput", this.trackOutput);
        if (this.lastOutput != null && this.trackOutput) {
            nBTTagCompound.setString("LastOutput", IChatComponent.Serializer.componentToJson(this.lastOutput));
        }
        this.resultStats.writeStatsToNBT(nBTTagCompound);
    }

    public void readDataFromNBT(NBTTagCompound nBTTagCompound) {
        this.commandStored = nBTTagCompound.getString("Command");
        this.successCount = nBTTagCompound.getInteger("SuccessCount");
        if (nBTTagCompound.hasKey("CustomName", 8)) {
            this.customName = nBTTagCompound.getString("CustomName");
        }
        if (nBTTagCompound.hasKey("TrackOutput", 1)) {
            this.trackOutput = nBTTagCompound.getBoolean("TrackOutput");
        }
        if (nBTTagCompound.hasKey("LastOutput", 8) && this.trackOutput) {
            this.lastOutput = IChatComponent.Serializer.jsonToComponent(nBTTagCompound.getString("LastOutput"));
        }
        this.resultStats.readStatsFromNBT(nBTTagCompound);
    }

    @Override
    public boolean canCommandSenderUseCommand(int n, String string) {
        return n <= 2;
    }

    public void setCommand(String string) {
        this.commandStored = string;
        this.successCount = 0;
    }

    public String getCommand() {
        return this.commandStored;
    }

    public void trigger(World world) {
        if (world.isRemote) {
            this.successCount = 0;
        }
        if ((\u2603 = MinecraftServer.getServer()) != null && \u2603.isAnvilFileSet() && \u2603.isCommandBlockEnabled()) {
            ICommandManager iCommandManager = \u2603.getCommandManager();
            try {
                this.lastOutput = null;
                this.successCount = iCommandManager.executeCommand(this, this.commandStored);
            }
            catch (Throwable \u26032) {
                CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Executing command block");
                CrashReportCategory \u26033 = crashReport.makeCategory("Command to be executed");
                \u26033.addCrashSectionCallable("Command", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return CommandBlockLogic.this.getCommand();
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                \u26033.addCrashSectionCallable("Name", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return CommandBlockLogic.this.getName();
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                throw new ReportedException(crashReport);
            }
        } else {
            this.successCount = 0;
        }
    }

    @Override
    public String getName() {
        return this.customName;
    }

    @Override
    public IChatComponent getDisplayName() {
        return new ChatComponentText(this.getName());
    }

    public void setName(String string) {
        this.customName = string;
    }

    @Override
    public void addChatMessage(IChatComponent iChatComponent) {
        if (this.trackOutput && this.getEntityWorld() != null && !this.getEntityWorld().isRemote) {
            this.lastOutput = new ChatComponentText("[" + timestampFormat.format(new Date()) + "] ").appendSibling(iChatComponent);
            this.updateCommand();
        }
    }

    @Override
    public boolean sendCommandFeedback() {
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        return minecraftServer == null || !minecraftServer.isAnvilFileSet() || minecraftServer.worldServers[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void setCommandStat(CommandResultStats.Type type, int n) {
        this.resultStats.setCommandStatScore(this, type, n);
    }

    public abstract void updateCommand();

    public abstract int func_145751_f();

    public abstract void func_145757_a(ByteBuf var1);

    public void setLastOutput(IChatComponent iChatComponent) {
        this.lastOutput = iChatComponent;
    }

    public void setTrackOutput(boolean bl) {
        this.trackOutput = bl;
    }

    public boolean shouldTrackOutput() {
        return this.trackOutput;
    }

    public boolean tryOpenEditCommandBlock(EntityPlayer entityPlayer) {
        if (!entityPlayer.capabilities.isCreativeMode) {
            return false;
        }
        if (entityPlayer.getEntityWorld().isRemote) {
            entityPlayer.openEditCommandBlock(this);
        }
        return true;
    }

    public CommandResultStats getCommandResultStats() {
        return this.resultStats;
    }
}

