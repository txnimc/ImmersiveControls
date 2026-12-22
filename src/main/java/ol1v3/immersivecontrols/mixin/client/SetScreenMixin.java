package ol1v3.immersivecontrols.mixin.client;

import net.minecraft.client.gui.screens.Screen;
import ol1v3.immersivecontrols.client.ScreenSwap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=26.3 {
@Mixin(net.minecraft.client.gui.Gui.class)
//?} else {
/*@Mixin(net.minecraft.client.Minecraft.class)
*///?}
public class SetScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen immersivecontrols$swapControls(Screen screen) {
        return ScreenSwap.swap(screen);
    }
}
