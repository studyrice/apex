package com.apex;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class Apex implements ClientModInitializer {
    public static volatile long lastServerPacket;
    public static int particlesThisTick;

    @Override
    public void onInitializeClient() {
        Config.load();
        ClientTickEvents.START_CLIENT_TICK.register(client -> particlesThisTick = 0);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> { lastServerPacket = 0; PerfHud.reset(); });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lastServerPacket = 0);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("apex", "lag_warning"), (graphics, delta) -> {
                Minecraft mc = Minecraft.getInstance();
                if (!Config.on("lagWarning") || lastServerPacket == 0 || mc.hasSingleplayerServer()) return;
                long silent = Util.getMillis() - lastServerPacket;
                if (silent < Math.max(1500, Config.num("lagThresholdMs"))) return;
                String text = "Server silent for " + (silent / 100) / 10.0 + "s";
                graphics.text(mc.font, text, (graphics.guiWidth() - mc.font.width(text)) / 2, 20, 0xFFFF5555);
            });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("apex", "performance"), (graphics, delta) -> PerfHud.render(graphics));
    }
}
