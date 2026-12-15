package com.ultravisuals.mixin;

import com.ultravisuals.UltraVisualsClient;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Redirect(
        method = "update",
        at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 1)
    )
    private float forceMaxGamma(Double instance) {
        return UltraVisualsClient.fullbright ? 15.0f : instance.floatValue();
    }
}
