package de.mxrlon.mixin;

import de.mxrlon.Config;
import de.mxrlon.TotemStyle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TotemParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TotemParticle.class)
public class TotemParticleMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void mxrlon$style(CallbackInfo ci) {
        if (!Config.data.enabled) return;
        ((Particle) (Object) this).scale(Config.data.particleSize);
        var self = (SingleQuadParticleInvoker) this;
        int choice = TotemStyle.index(Config.data.particleColor, TotemStyle.COLORS.length);
        if (choice != 0) {
            int rgb = TotemStyle.COLORS[choice];
            if (rgb == -1) rgb = net.minecraft.util.Mth.hsvToRgb((float) Math.random(), 0.75f, 1f);
            self.mxrlon$setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
        }
        var sprite = TotemStyle.sprite();
        if (sprite != null) self.mxrlon$setSprite(sprite);
    }
}
