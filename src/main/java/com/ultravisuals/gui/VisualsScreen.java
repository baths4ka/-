package com.ultravisuals.gui;

import com.ultravisuals.UltraVisualsClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class VisualsScreen extends Screen {
    private int activeTab = 0;

    public VisualsScreen() {
        super(Text.literal("UltraVisuals Menu"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        int centerX = this.width / 2;
        int startY = this.height / 2 - 75;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(activeTab == 0 ? "§d[ Оптимизация ]" : "Оптимизация"),
                btn -> { activeTab = 0; this.init(); }
        ).dimensions(centerX - 105, startY - 28, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(activeTab == 1 ? "§d[ Визуалы ]" : "Визуалы"),
                btn -> { activeTab = 1; this.init(); }
        ).dimensions(centerX + 5, startY - 28, 100, 20).build());

        if (activeTab == 0) {
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Слабая графика: " + (UltraVisualsClient.potatoMode ? "§aВКЛ (Макс FPS)" : "§cВЫКЛ")),
                    btn -> {
                        UltraVisualsClient.applyPotatoPreset(!UltraVisualsClient.potatoMode);
                        this.init();
                    }
            ).dimensions(centerX - 105, startY, 210, 22).build());

            this.addDrawableChild(new SliderWidget(centerX - 105, startY + 28, 210, 20,
                    Text.literal("Туман (дальность): " + (int) UltraVisualsClient.fogDistance + " бл."),
                    (UltraVisualsClient.fogDistance - 16.0) / (128.0 - 16.0)) {
                @Override
                protected void updateMessage() {
                    setMessage(Text.literal("Туман (дальность): " + (int) UltraVisualsClient.fogDistance + " бл."));
                }

                @Override
                protected void applyValue() {
                    UltraVisualsClient.fogDistance = (float) (16.0 + this.value * (128.0 - 16.0));
                }
            });

            this.addDrawableChild(new SliderWidget(centerX - 105, startY + 54, 210, 20,
                    Text.literal("Частицы в игре: " + UltraVisualsClient.particlePercent + "%"),
                    UltraVisualsClient.particlePercent / 100.0) {
                @Override
                protected void updateMessage() {
                    setMessage(Text.literal("Частицы в игре: " + UltraVisualsClient.particlePercent + "%"));
                }

                @Override
                protected void applyValue() {
                    UltraVisualsClient.particlePercent = (int) (this.value * 100);
                }
            });

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Не рисовать мобов за спиной: " + (UltraVisualsClient.frustumCulling ? "§aВКЛ" : "§cВЫКЛ")),
                    btn -> {
                        UltraVisualsClient.frustumCulling = !UltraVisualsClient.frustumCulling;
                        this.init();
                    }
            ).dimensions(centerX - 105, startY + 80, 210, 20).build());

        } else {
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("FPS и Пинг HUD: " + (UltraVisualsClient.hudEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                    btn -> { UltraVisualsClient.hudEnabled = !UltraVisualsClient.hudEnabled; this.init(); }
            ).dimensions(centerX - 105, startY, 210, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Анти-тряска камеры: " + (UltraVisualsClient.noHurtCam ? "§aВКЛ" : "§cВЫКЛ")),
                    btn -> { UltraVisualsClient.noHurtCam = !UltraVisualsClient.noHurtCam; this.init(); }
            ).dimensions(centerX - 105, startY + 26, 210, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Низкий огонь (LowFire): " + (UltraVisualsClient.lowFire ? "§aВКЛ" : "§cВЫКЛ")),
                    btn -> { UltraVisualsClient.lowFire = !UltraVisualsClient.lowFire; this.init(); }
            ).dimensions(centerX - 105, startY + 52, 210, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Fullbright (Яркость): " + (UltraVisualsClient.fullbright ? "§aВКЛ" : "§cВЫКЛ")),
                    btn -> { UltraVisualsClient.fullbright = !UltraVisualsClient.fullbright; this.init(); }
            ).dimensions(centerX - 105, startY + 78, 210, 20).build());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 75;
        context.fill(centerX - 115, startY - 36, centerX + 115, startY + 112, 0xCC121216);
        context.fill(centerX - 115, startY - 36, centerX + 115, startY - 34, 0xFF8400FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
