package de.mxrlon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.mxrlon.Config;
import de.mxrlon.TotemStyle;
import de.mxrlon.WorldFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public class TotemSoundMixin {
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void mxrlon$damage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        WorldFx.damaged(packet.entityId(), packet.sourceCauseId());
    }

    // Partikel beim eigenen Pop ausblenden, bei anderen bleiben sie
    @WrapOperation(method = "handleEntityEvent", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V"))
    private void mxrlon$particles(ParticleEngine engine, Entity entity, ParticleOptions options, int lifetime,
                                  Operation<Void> original) {
        if (Config.data.enabled && Config.data.hideOwnPop && entity == Minecraft.getInstance().player) return;
        original.call(engine, entity, options, lifetime);
    }

    @WrapOperation(method = "handleEntityEvent", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private void mxrlon$sound(ClientLevel level, double x, double y, double z, SoundEvent sound, SoundSource source,
                              float volume, float pitch, boolean delay, Operation<Void> original) {
        if (Config.data.enabled && Config.data.totemSound != 0 && sound == SoundEvents.TOTEM_USE) {
            sound = TotemStyle.sound();
        }
        original.call(level, x, y, z, sound, source, volume, pitch, delay);
    }
}
