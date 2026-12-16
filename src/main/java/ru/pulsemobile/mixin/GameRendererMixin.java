package ru.pulsemobile.mixin;

import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.pulsemobile.PulseClient;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void onGetProjectionMatrix(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        float stretch = PulseClient.getStretchMultiplier();
        if (stretch > 1.0f) {
            Matrix4f matrix = new Matrix4f(cir.getReturnValue());
            matrix.scale(1.0f / stretch, 1.0f, 1.0f);
            cir.setReturnValue(matrix);
        }
    }
}
