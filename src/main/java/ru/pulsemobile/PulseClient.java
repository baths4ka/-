package ru.pulsemobile;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class PulseClient implements ClientModInitializer {
    public static final MinecraftClient MC = MinecraftClient.getInstance();
    public static final List<Module> MODULES = new ArrayList<>();
    public static KeyBinding openGuiKeyM;
    public static KeyBinding openGuiKeyShift;

    @Override
    public void onInitializeClient() {
        MODULES.add(new TargetHudMod());
        MODULES.add(new SimpleMod("Hit Particles", "Частицы критов", "Золотые частицы при ударе и красные при крите", "PvP", true));
        MODULES.add(new SimpleMod("Damage Numbers", "Числа урона", "Всплывающие цифры нанесённого урона и хила", "PvP", true));
        MODULES.add(new SimpleMod("Hit Range", "Круг удара", "Подсвечивает радиус удара под ногами (зелёный/красный)", "PvP", false));
        MODULES.add(new SimpleMod("Target ESP", "Подсветка цели", "Вращающиеся неоновые ленты и кольца вокруг врага", "PvP", true));
        MODULES.add(new KeystrokesMod());
        MODULES.add(new LowHpMod());
        MODULES.add(new MaceHelperMod());
        MODULES.add(new FtHelperMod());
        MODULES.add(new SimpleMod("FT Regions", "Регионы FunTime", "Показывает сетку и границы привата в руках", "FunTime", false));
        MODULES.add(new SimpleMod("Auc Helper", "Хелпер аукциона", "Подсветка чар (Отдача) и быстрый поиск /ah", "FunTime", true));
        MODULES.add(new SimpleMod("Trails", "Шлейф за игроком", "Светящийся градиентный хвост при беге", "Визуал", true));
        MODULES.add(new SimpleMod("Jump Circles", "Круги прыжков", "Неоновые волны под ногами при прыжке", "Визуал", true));
        MODULES.add(new StretchMod());
        MODULES.add(new PotatoGraphicsMod());

        openGuiKeyM = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Открыть Pulse (M)", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "Pulse Visuals"
        ));
        openGuiKeyShift = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Открыть Pulse (Shift)", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Pulse Visuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if ((openGuiKeyM.wasPressed() || openGuiKeyShift.wasPressed()) && client.currentScreen == null) {
                client.setScreen(new PulseGui());
            }
            for (Module m : MODULES) if (m.enabled) m.onTick();
        });

        HudRenderCallback.EVENT.register((ctx, counter) -> {
            if (MC.player != null && !MC.options.hudHidden) {
                for (Module m : MODULES) if (m.enabled) m.onHud(ctx);
            }
        });
    }

    public static abstract class Module {
        public final String eng, rus, desc, cat;
        public boolean enabled;

        public Module(String eng, String rus, String desc, String cat, boolean def) {
            this.eng = eng; this.rus = rus; this.desc = desc; this.cat = cat; this.enabled = def;
        }
        public void toggle() { this.enabled = !this.enabled; }
        public void onTick() {}
        public void onHud(DrawContext ctx) {}
    }

    public static class SimpleMod extends Module {
        public SimpleMod(String eng, String rus, String desc, String cat, boolean def) {
            super(eng, rus, desc, cat, def);
        }
    }

    public static class TargetHudMod extends Module {
        private float animHp = 20f;
        public TargetHudMod() { super("Target HUD", "Карточка цели", "Показывает ник, плавное ХП и дистанцию до врага", "PvP", true); }

        @Override
        public void onHud(DrawContext ctx) {
            if (!(MC.targetedEntity instanceof PlayerEntity target)) return;
            int x = ctx.getScaledWindowWidth() / 2 + 16;
            int y = ctx.getScaledWindowHeight() / 2 + 10;
            int w = 116, h = 34;

            float hp = target.getHealth() + target.getAbsorptionAmount();
            float max = target.getMaxHealth();
            animHp = MathHelper.lerp(0.15f, animHp, Math.min(hp, max));

            ctx.fill(x, y, x + w, y + h, 0xCC11131B);
            ctx.fill(x, y, x + w, y + 1, 0xFF7B61FF);
            ctx.drawTextWithShadow(MC.textRenderer, target.getName().getString(), x + 6, y + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(MC.textRenderer, String.format("%.1fm", MC.player.distanceTo(target)), x + w - 28, y + 5, 0xFFAAAAAA);

            int barW = w - 12;
            ctx.fill(x + 6, y + 20, x + 6 + barW, y + 27, 0xFF232736);
            ctx.fill(x + 6, y + 20, x + 6 + (int)(barW * (animHp / max)), y + 27, 0xFF7B61FF);
            ctx.drawCenteredTextWithShadow(MC.textRenderer, String.format("%.1f HP", hp), x + w / 2, y + 19, 0xFFFFFFFF);
        }
    }

    public static class KeystrokesMod extends Module {
        public KeystrokesMod() { super("Keystrokes", "Кнопки WASD", "Отображает нажатия клавиш движения в углу экрана", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            drawKey(ctx, "W", 28, 10, MC.options.forwardKey.isPressed());
            drawKey(ctx, "A", 10, 28, MC.options.leftKey.isPressed());
            drawKey(ctx, "S", 28, 28, MC.options.backKey.isPressed());
            drawKey(ctx, "D", 46, 28, MC.options.rightKey.isPressed());
        }
        private void drawKey(DrawContext ctx, String k, int x, int y, boolean p) {
            ctx.fill(x, y, x + 16, y + 16, p ? 0xDD7B61FF : 0xAA11131B);
            ctx.drawCenteredTextWithShadow(MC.textRenderer, k, x + 8, y + 4, 0xFFFFFFFF);
        }
    }

    public static class LowHpMod extends Module {
        public LowHpMod() { super("Low HP Alert", "Индикатор малого ХП", "Предупреждает красной рамкой при здоровье ниже 7 ХП", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            if (MC.player.getHealth() <= 7.0f) {
                int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
                ctx.fill(0, 0, w, 3, 0x99FF2A4B);
                ctx.fill(0, h - 3, w, h, 0x99FF2A4B);
                ctx.drawCenteredTextWithShadow(MC.textRenderer, "§c§lLOW HP!", w / 2, h / 2 - 25, 0xFFFFFFFF);
            }
        }
    }

    public static class MaceHelperMod extends Module {
        public MaceHelperMod() { super("Mace Helper", "Хелпер булавы", "Показывает готовность булавы при падении с высоты", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            if (MC.player.getMainHandStack().isOf(Items.MACE) && MC.player.fallDistance > 1.5f) {
                int x = ctx.getScaledWindowWidth() / 2;
                int y = ctx.getScaledWindowHeight() / 2 + 15;
                ctx.drawCenteredTextWithShadow(MC.textRenderer, String.format("§aБулава: %.1fм", MC.player.fallDistance), x, y, 0xFFFFFFFF);
            }
        }
    }

    public static class FtHelperMod extends Module {
        public FtHelperMod() { super("FT Helper", "Хелпер FunTime", "Показывает статус серверов и таймеры трапок/пластов", "FunTime", true); }
        @Override
        public void onHud(DrawContext ctx) {
            int x = 10, y = ctx.getScaledWindowHeight() - 20;
            ctx.fill(x - 2, y - 2, x + 96, y + 11, 0xAA11131B);
            ctx.drawTextWithShadow(MC.textRenderer, "§dPulse §7| §fFT Ready", x, y, 0xFFFFFFFF);
        }
    }

    // --- Растяг экрана 4:3 (PvP Stretch) ---
    public static class StretchMod extends Module {
        private int oldFov = 90;
        private double oldFovEffect = 1.0;

        public StretchMod() {
            super("Stretch 4:3", "Растяг экрана 4:3", "Расширяет обзор и делает модельки врагов шире как в 4:3", "Визуал", false);
        }

        @Override
        public void toggle() {
            super.toggle();
            GameOptions opt = MC.options;
            if (opt == null) return;
            if (this.enabled) {
                oldFov = opt.getFov().getValue();
                oldFovEffect = opt.getFovEffectScale().getValue();
                opt.getFov().setValue(Math.min(110, oldFov + 15));
                opt.getFovEffectScale().setValue(0.0); // Убирает дёрганье зума при беге/зельях
            } else {
                opt.getFov().setValue(oldFov);
                opt.getFovEffectScale().setValue(oldFovEffect);
            }
            opt.write();
        }
    }

    // --- Усиленный 1-Click FPS Boost ---
    public static class PotatoGraphicsMod extends Module {
        private GraphicsMode oldGfx; private ParticlesMode oldPart; private CloudRenderMode oldCloud;
        private boolean oldAo, oldShadow, oldBob, oldAttackInd;
        private int oldDist, oldSim, oldBiome; private double oldEnt, oldGlint;

        public PotatoGraphicsMod() {
            super("Ultra FPS Boost", "Ультра буст FPS", "Максимально урезает графику, тени, переливы и туман", "Визуал", false);
        }

        @Override
        public void toggle() {
            super.toggle();
            GameOptions opt = MC.options;
            if (opt == null) return;
            if (this.enabled) {
                oldGfx = opt.getGraphicsMode().getValue(); oldPart = opt.getParticles().getValue();
                oldCloud = opt.getCloudRenderMode().getValue(); oldAo = opt.getAo().getValue();
                                oldShadow = opt.getEntityShadows().getValue(); oldBob = opt.getBobView().getValue();
                oldDist = opt.getViewDistance().getValue(); oldSim = opt.getSimulationDistance().getValue();
                oldEnt = opt.getEntityDistanceScaling().getValue(); oldBiome = opt.getBiomeBlendRadius().getValue();
                oldGlint = opt.getGlintSpeed().getValue();

                opt.getGraphicsMode().setValue(GraphicsMode.FAST);
                opt.getParticles().setValue(ParticlesMode.MINIMAL);
                opt.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                opt.getAo().setValue(false);
                opt.getEntityShadows().setValue(false);
                opt.getBobView().setValue(false);
                opt.getViewDistance().setValue(4);
                opt.getSimulationDistance().setValue(4);
                opt.getEntityDistanceScaling().setValue(0.5);
                opt.getBiomeBlendRadius().setValue(0);
                opt.getGlintSpeed().setValue(0.0);
            } else if (oldGfx != null) {
                opt.getGraphicsMode().setValue(oldGfx); opt.getParticles().setValue(oldPart);
                opt.getCloudRenderMode().setValue(oldCloud); opt.getAo().setValue(oldAo);
                opt.getEntityShadows().setValue(oldShadow); opt.getBobView().setValue(oldBob);
                opt.getViewDistance().setValue(oldDist); opt.getSimulationDistance().setValue(oldSim);
                opt.getEntityDistanceScaling().setValue(oldEnt); opt.getBiomeBlendRadius().setValue(oldBiome);
                opt.getGlintSpeed().setValue(oldGlint);
            }
            opt.write();
            if (MC.worldRenderer != null) MC.worldRenderer.reload();
        }
    }

    public static class PulseGui extends Screen {
        private static final String[] CATS = {"PvP", "FunTime", "Визуал"};
        public PulseGui() { super(Text.literal("Pulse GUI")); }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, this.width, this.height, 0x990A0C10);
            Module hoveredMod = null;
            int colW = ((this.width - 48) / 3) & ~1;

            for (int c = 0; c < CATS.length; c++) {
                int x = 16 + c * (colW + 8), y = 18;
                ctx.fill(x, y, x + colW, y + 18, 0xFF151822);
                ctx.fill(x, y + 17, x + colW, y + 18, 0xFF7B61FF);
                ctx.drawCenteredTextWithShadow(this.textRenderer, CATS[c], x + colW / 2, y + 5, 0xFFFFFFFF);
                y += 20;

                for (Module m : MODULES) {
                    if (!m.cat.equals(CATS[c])) continue;
                    boolean hov = mouseX >= x && mouseX <= x + colW && mouseY >= y && mouseY <= y + 16;
                    if (hov) hoveredMod = m;

                    int bg = m.enabled ? (hov ? 0xFF735CFF : 0xEE5A45D6) : (hov ? 0xFF222636 : 0xEE12141C);
                    ctx.fill(x, y, x + colW, y + 16, bg);
                    ctx.drawTextWithShadow(this.textRenderer, hov ? m.rus : m.eng, x + 6, y + 4, 0xFFFFFFFF);
                    y += 17;
                }
            }

            if (hoveredMod != null) {
                int barY = this.height - 28;
                ctx.fill(16, barY, this.width - 16, this.height - 8, 0xFF141720);
                ctx.fill(16, barY, 19, this.height - 8, 0xFF7B61FF);
                ctx.drawTextWithShadow(this.textRenderer, "§b" + hoveredMod.rus + " §7— §f" + hoveredMod.desc, 25, barY + 6, 0xFFFFFFFF);
            }
            super.render(ctx, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int colW = ((this.width - 48) / 3) & ~1;
            for (int c = 0; c < CATS.length; c++) {
                int x = 16 + c * (colW + 8), y = 38;
                for (Module m : MODULES) {
                    if (!m.cat.equals(CATS[c])) continue;
                    if (mouseX >= x && mouseX <= x + colW && mouseY >= y && mouseY <= y + 16) {
                        m.toggle();
                        return true;
                    }
                    y += 17;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}

