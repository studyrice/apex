package com.apex.mixin;

import com.apex.Apex;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ServerActivityMixin {
    @Inject(method = "handleSetTime", at = @At("HEAD"))
    private void apex$onServerTime(ClientboundSetTimePacket packet, CallbackInfo ci) {
        Apex.lastServerPacket = Util.getMillis();
        com.apex.PerfHud.serverTime(packet.gameTime());
    }
}
