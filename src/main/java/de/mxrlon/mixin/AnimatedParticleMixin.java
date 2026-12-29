package de.mxrlon.mixin;

import de.mxrlon.Config;
import de.mxrlon.TotemStyle;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.TotemParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleAnimatedParticle.class)
public class AnimatedParticleMixin {
    // Die Animation setzt jeden Tick ihr eigenes Bild, deshalb danach die gewählte Form wieder setzen
    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void mxrlon$keepShape(CallbackInfo ci) {
        if (!Config.data.enabled || !((Object) this instanceof TotemParticle)) return;
        var sprite = TotemStyle.sprite();
        if (sprite != null) ((SingleQuadParticleInvoker) this).mxrlon$setSprite(sprite);
    }
}
