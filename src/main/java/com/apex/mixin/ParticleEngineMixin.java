package com.apex.mixin;

import com.apex.Apex;
import com.apex.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void apex$limit(Particle particle, CallbackInfo ci) {
        if (Config.on("behindWallParticles")) {
            var centre = particle.getBoundingBox().getCenter();
            if (Minecraft.getInstance().gameRenderer.mainCamera().position().distanceToSqr(centre)
                    > (double) Config.num("keepNearby") * Config.num("keepNearby")
                    && !com.apex.Visibility.canSee(centre)) {
                ci.cancel();
                return;
            }
        }
        if (!Config.on("particleCulling")) return;
        double distance = Minecraft.getInstance().gameRenderer.mainCamera().position()
            .distanceToSqr(particle.getBoundingBox().getCenter());
        if (distance <= (double) Config.num("keepNearby") * Config.num("keepNearby")) return;
        if (distance > (double) Config.num("particleDistance") * Config.num("particleDistance")
                || ++Apex.particlesThisTick > Config.num("particlesPerTick")) {
            ci.cancel();
        }
    }
}
