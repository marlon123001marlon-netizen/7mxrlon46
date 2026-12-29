package de.mxrlon.mixin;

import de.mxrlon.Config;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public class HitboxRendererMixin {
    // Eigene Hitboxen ersetzen die von F3+B
    @Inject(method = "emitGizmos", at = @At("HEAD"), cancellable = true)
    private void mxrlon$replace(CallbackInfo ci) {
        if (Config.data.enabled && Config.data.hitbox) ci.cancel();
    }
}
