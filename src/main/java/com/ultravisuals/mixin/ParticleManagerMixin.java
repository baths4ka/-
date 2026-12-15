package com.ultravisuals.mixin;

import com.ultravisuals.UltraVisualsClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void onAddParticle(Particle particle, CallbackInfo ci) {
        int limit = UltraVisualsClient.particlePercent;
        if (limit <= 0) {
            ci.cancel();
        } else if (limit < 100 && ThreadLocalRandom.current().nextInt(100) >= limit) {
            ci.cancel();
        }
    }
}
