package com.ultravisuals.mixin;

import com.ultravisuals.UltraVisualsClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void onApplyFog(Camera camera, BackgroundRenderer.FogType fogType, Vector4f color, float viewDistance, boolean thickenFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        if (fogType == BackgroundRenderer.FogType.FOG_TERRAIN) {
            Fog original = cir.getReturnValue();
            float end = Math.min(original.end(), UltraVisualsClient.fogDistance);
            float start = end * 0.75f;
            cir.setReturnValue(new Fog(start, end, FogShape.CYLINDER, original.red(), original.green(), original.blue(), original.alpha()));
        }
    }
}
