package com.apex.mixin;

import com.apex.Config;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityCullingMixin {
    @Unique private final Map<Entity, long[]> apex$cache = new WeakHashMap<>();

    @Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true, require = 0)
    private void apex$behindWall(Entity entity, Frustum frustum, double x, double y, double z, float partialTick,
                                 CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || !Config.on("behindWallCulling")) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || entity == mc.player || entity instanceof Player) return;
        if (Config.on("keepHighlighted") && entity.isCurrentlyGlowing()) return;
        if (Config.on("keepStarred") && entity.getDisplayName().getString().contains("\u272F")) return;

        long now = Util.getMillis();
        long[] cached = apex$cache.get(entity);
        if (cached == null || now - cached[0] > 100) {
            Vec3 eye = new Vec3(x, y, z);
            AABB box = entity.getBoundingBox().inflate(0.25);
            Vec3 c = box.getCenter();
            boolean visible = eye.distanceToSqr(c) < 64;
            Vec3[] points = {c,
                new Vec3(box.minX, box.maxY, box.minZ), new Vec3(box.maxX, box.maxY, box.maxZ),
                new Vec3(box.minX, box.maxY, box.maxZ), new Vec3(box.maxX, box.maxY, box.minZ),
                new Vec3(c.x, box.minY + 0.3, c.z)};
            for (int i = 0; !visible && i < points.length; i++) {
                visible = mc.level.clip(new ClipContext(eye, points[i], ClipContext.Block.VISUAL,
                    ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
            }
            cached = new long[] {now, visible ? 1 : 0};
            apex$cache.put(entity, cached);
        }
        if (cached[1] == 0) cir.setReturnValue(false);
    }
}
