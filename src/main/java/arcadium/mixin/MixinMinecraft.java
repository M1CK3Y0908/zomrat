package arcadium.mixin;

import arcadium.Arcadium;
import arcadium.init.Initializer;
import arcadium.event.EventManager;
import arcadium.event.types.EventType;
import arcadium.event.impl.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = {Minecraft.class}, priority = 9999)
public abstract class MixinMinecraft {
    @Shadow
    private int leftClickCounter;
    @Shadow
    public PlayerControllerMP playerController;
    @Shadow
    public WorldClient theWorld;
    @Shadow
    public EntityPlayerSP thePlayer;
    @Shadow
    public GuiScreen currentScreen;

    @Inject(
            method = {"startGame"},
            at = {@At("HEAD")}
    )
    private void startGame(CallbackInfo callbackInfo) {
        new Initializer();
    }

    @Inject(
            method = {"startGame"},
            at = {@At("HEAD")}
    )
    private void preStartGame(CallbackInfo callbackInfo) {
        System.out.println("[Arcadium] Checking WebClient.isLoggedIn...");
        boolean loggedIn = arcadium.auth.WebClient.isLoggedIn;
        System.out.println("[Arcadium] WebClient.isLoggedIn = " + loggedIn);
        if (!loggedIn) {
            System.out.println("[Arcadium] Not logged in, launching native auth GUI...");
            arcadium.auth.NativeGuard.showNativeLoginAndAuth(arcadium.Arcadium.version);
            
            // Sync Native info back to Java for UI rendering
            arcadium.auth.WebClient.currentUid = arcadium.auth.NativeGuard.getCurrentUid();
            arcadium.auth.WebClient.currentPoints = arcadium.auth.NativeGuard.getCurrentPoints();
            arcadium.auth.WebClient.currentUsername = arcadium.auth.NativeGuard.getCurrentUsername();
            arcadium.auth.WebClient.currentRole = arcadium.auth.NativeGuard.getUserRole();
            arcadium.auth.WebClient.isLoggedIn = true;
            arcadium.auth.WebClient.currentToken = arcadium.auth.NativeGuard.getAuthToken();
            arcadium.auth.WsClient.connectToServer();
            
            // Fetch avatar asynchronously
            arcadium.auth.WebClient.currentAvatarPath = arcadium.auth.NativeGuard.getCurrentAvatarPath();
            arcadium.auth.WebClient.fetchAvatarAsync(arcadium.auth.WebClient.currentAvatarPath);
            
            System.out.println("[Arcadium] Native Auth GUI returned, login complete. UID=" + arcadium.auth.WebClient.currentUid);
        }
    }

    @Inject(
            method = {"startGame"},
            at = {@At("RETURN")}
    )
    private void postStartGame(CallbackInfo callbackInfo) {
        // Arcadium initialization deferred until GuiClientLogin success
        System.out.println("[Arcadium] postStartGame -> Showing GuiClientLogin (or bypassing)");
        new arcadium.Arcadium();
        System.out.println("[Arcadium] Arcadium client initialized successfully.");
    }

    @Inject(
            method = {"runTick"},
            at = {@At("HEAD")}
    )
    private void runTick(CallbackInfo callbackInfo) {
        if (arcadium.auth.NativeGuard.isLoaded()) {
            long token = arcadium.auth.NativeGuard.getValidationToken();
            if (token == 0) {
                System.out.println("[Arcadium] Token is 0, halting JVM!");
                // Heartbeat failed! Kill process!
                Runtime.getRuntime().halt(0);
            }
        }
        if (this.theWorld != null && this.thePlayer != null) {
            EventManager.call(new TickEvent(EventType.PRE));
        }
    }

    @Inject(
            method = {"runTick"},
            at = {@At("RETURN")}
    )
    private void postRunTick(CallbackInfo callbackInfo) {
        if (this.theWorld != null && this.thePlayer != null) {
            EventManager.call(new TickEvent(EventType.POST));
        }
    }

    @Inject(
            method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"},
            at = {@At("HEAD")}
    )
    private void loadWorld(WorldClient worldClient, String string, CallbackInfo callbackInfo) {
        EventManager.call(new LoadWorldEvent());
    }

    @Inject(
            method = {"updateFramebufferSize"},
            at = {@At("RETURN")}
    )
    private void updateFramebufferSize(CallbackInfo callbackInfo) {
        EventManager.call(new ResizeEvent());
    }

    @Inject(
            method = {"clickMouse"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void clickMouse(CallbackInfo callbackInfo) {
        LeftClickMouseEvent event = new LeftClickMouseEvent();
        EventManager.call(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }
    }

    @Inject(
            method = {"rightClickMouse"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void rightClickMouse(CallbackInfo callbackInfo) {
        RightClickMouseEvent event = new RightClickMouseEvent();
        EventManager.call(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }
    }

    @Inject(
            method = {"sendClickBlockToController"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void sendClickBlockToController(CallbackInfo callbackInfo) {
        HitBlockEvent event = new HitBlockEvent();
        EventManager.call(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
            this.playerController.resetBlockRemoving();
        }
    }

    @Redirect(
            method = {"runTick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/settings/KeyBinding;setKeyBindState(IZ)V"
            )
    )
    private void setKeyBindState(int integer, boolean boolean2) {
        KeyBinding.setKeyBindState(integer, boolean2);
        if (boolean2 && this.currentScreen == null) {
            EventManager.call(new KeyEvent(integer));
        }
    }

    @Redirect(
            method = {"runTick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/InventoryPlayer;changeCurrentItem(I)V"
            )
    )
    private void changeCurrentItem(InventoryPlayer inventoryPlayer, int slot) {
        SwapItemEvent event = new SwapItemEvent(-1, slot);
        EventManager.call(event);
        if (!event.isCancelled()) {
            inventoryPlayer.changeCurrentItem(slot);
        }
    }
}
