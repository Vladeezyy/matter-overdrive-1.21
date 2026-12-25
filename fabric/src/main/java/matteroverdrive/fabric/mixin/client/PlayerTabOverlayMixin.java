package matteroverdrive.fabric.mixin.client;

import matteroverdrive.client.android.AndroidHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge's RenderHudLayerEvent.Pre for the tab list, which an android's HUD hides (26.4: the hud draws the overlay directly) */
@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void matteroverdrive$tabList(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (AndroidHud.hides(AndroidHud.VanillaLayer.TAB_LIST)) ci.cancel();
    }
}
