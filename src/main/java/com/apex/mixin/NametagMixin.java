package com.apex.mixin;

import com.apex.Config;
import com.apex.Visibility;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class NametagMixin {
    @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true, require = 0)
    private void apex$hideBehindWalls(Entity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || !Config.on("hideWallNametags")) return;
        if (Config.on("keepStarred") && entity.getDisplayName().getString().contains("\u272F")) return;
        AABB box = entity.getBoundingBox();
        var c = box.getCenter();
        // the top corners let a name show as soon as an edge peeks past a wall
        if (Visibility.canSee(c.add(0, box.getYsize() / 2, 0))
                || Visibility.canSee(new net.minecraft.world.phys.Vec3(box.minX, box.maxY, box.minZ))
                || Visibility.canSee(new net.minecraft.world.phys.Vec3(box.maxX, box.maxY, box.maxZ))) return;
        cir.setReturnValue(false);
    }
}
