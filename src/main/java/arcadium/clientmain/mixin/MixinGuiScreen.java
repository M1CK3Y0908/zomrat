package arcadium.clientmain.mixin;

import arcadium.clientmisc.chineseinputfix.ChineseInputFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(GuiScreen.class)
public abstract class MixinGuiScreen {

    @Shadow
    public Minecraft mc;

    @Shadow
    protected abstract void keyTyped(char typedChar, int keyCode);

    @Inject(method = "handleKeyboardInput", at = @At("HEAD"), cancellable = true)
    public void handleKeyboardInput(CallbackInfo ci) {
        char c = Keyboard.getEventCharacter();
        int k = Keyboard.getEventKey();
        if (ChineseInputFix.isCharacterInputEvent(c, k)) {
            this.keyTyped(c, k);
        }
        if (this.mc != null) {
            this.mc.dispatchKeypresses();
        }
        ci.cancel();
    }
}
