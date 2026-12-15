package com.ultravisuals.mixin;

import com.ultravisuals.UltraVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void onShouldRender(E entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!UltraVisualsClient.frustumCulling) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || entity == client.player) return;

        Vec3d look = client.player.getRotationVec(1.0f);
        Vec3d toEntity = entity.getPos().subtract(client.player.getPos());
        if (toEntity.lengthSquared() > 36.0 && look.dotProduct(toEntity.normalize()) < -0.35) {
            cir.setReturnValue(false);
        }
    }
}
