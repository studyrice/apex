package com.apex;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Visibility {
    /** True if no solid block lies between the camera and the point. */
    public static boolean canSee(Vec3 point) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return true;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        return mc.level.clip(new ClipContext(eye, point, ClipContext.Block.VISUAL,
            ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
    }
}
