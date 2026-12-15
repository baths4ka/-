package com.ultravisuals;

import com.ultravisuals.gui.VisualsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class UltraVisualsClient implements ClientModInitializer {
    public static boolean hudEnabled = true;
    public static boolean noHurtCam = true;
    public static boolean lowFire = true;
    public static boolean fullbright = true;

    public static boolean potatoMode = false;
    public static float fogDistance = 96.0f;
    public static int particlePercent = 100;
    public static boolean frustumCulling = true;

    private static KeyBinding openMenuKey;
    private static String cachedStats = "FPS: 0 | Ping: 0ms";
    private static int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ultravisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.ultravisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new VisualsScreen());
            }

            if (client.player != null && ++tickCounter >= 10) {
                tickCounter = 0;
                int fps = client.getCurrentFps();
                int ping = 0;
                if (client.getNetworkHandler() != null) {
                    PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                    if (entry != null) ping = entry.getLatency();
                }
                cachedStats = "FPS: " + fps + " | Ping: " + ping + "ms" + (potatoMode ? " [LOW]" : "");
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    public static void applyPotatoPreset(boolean enable) {
        potatoMode = enable;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;

        if (enable) {
            fogDistance = 40.0f;
            particlePercent = 10;
            frustumCulling = true;
            client.options.getGraphicsMode().setValue(GraphicsMode.FAST);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            client.options.getEntityShadows().setValue(false);
            client.options.getAo().setValue(false);
            client.options.getBiomeBlendRadius().setValue(0);
        } else {
            fogDistance = 112.0f;
            particlePercent = 100;
            client.options.getGraphicsMode().setValue(GraphicsMode.FANCY);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
            client.options.getParticles().setValue(ParticlesMode.ALL);
            client.options.getEntityShadows().setValue(true);
            client.options.getAo().setValue(true);
            client.options.getBiomeBlendRadius().setValue(2);
        }
        client.options.write();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§d[UltraVisuals] §fСлабая графика: " + (enable ? "§aВКЛЮЧЕНА (Макс. FPS)" : "§cВЫКЛЮЧЕНА")), true);
        }
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        if (!hudEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden) return;

        int textWidth = client.textRenderer.getWidth(cachedStats);
        context.fill(4, 4, textWidth + 10, 16, 0x80000000);
        context.fill(4, 4, 6, 16, 0xFF8400FF);
        context.drawTextWithShadow(client.textRenderer, cachedStats, 8, 6, 0xFFFFFFFF);
    }
}
