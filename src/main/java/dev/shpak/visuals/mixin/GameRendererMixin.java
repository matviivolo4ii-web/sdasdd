package dev.shpak.visuals.mixin;

import dev.shpak.visuals.ShpakVisuals;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    /** Зум: поки затиснута клавіша, поле зору зменшується в 4 рази. */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void shpak$zoom(CallbackInfoReturnable<Float> cir) {
        if (ShpakVisuals.zooming) {
            cir.setReturnValue(cir.getReturnValue() * 0.25f);
        }
    }
}
