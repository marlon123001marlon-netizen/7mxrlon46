package de.mxrlon.mixin;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SingleQuadParticle.class)
public interface SingleQuadParticleInvoker {
    @Invoker("setColor") void mxrlon$setColor(float red, float green, float blue);
    @Invoker("setSprite") void mxrlon$setSprite(TextureAtlasSprite sprite);
}
