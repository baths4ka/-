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

    public static float getStretchMultiplier() {
        for (Module m : MODULES) {
            if (m instanceof StretchMod s && s.enabled) return s.getMultiplier();
        }
        return 1.0f;
    }

    @Override
    public void onInitializeClient() {
        MODULES.add(new TargetHudMod());
        MODULES.add(new SimpleMod("Hit Particles", "Частицы критов", "Золотые и красные частицы при ударах", "PvP", true));
        MODULES.add(new SimpleMod("Damage Numbers", "Числа урона", "Всплывающие цифры урона и хила", "PvP", true));
        MODULES.add(new SimpleMod("Hit Range", "Круг удара", "Радиус удара под ногами (зелёный/красный)", "PvP", false));
        MODULES.add(new SimpleMod("Target ESP", "Подсветка цели", "Неоновые ленты и кольца вокруг врага", "PvP", true));
        MODULES.add(new KeystrokesMod());
        MODULES.add(new LowHpMod());
        MODULES.add(new MaceHelperMod());
        MODULES.add(new FtHelperMod());
        MODULES.add(new SimpleMod("FT Regions", "Регионы FunTime", "Сетка границ привата в руках", "FunTime", false));
        MODULES.add(new SimpleMod("Auc Helper", "Хелпер аукциона", "Подсветка Отдачи и поиск /ah", "FunTime", true));
        MODULES.add(new SimpleMod("Trails", "Шлейф за игроком", "Светящийся хвост при беге", "Визуал", true));
        MODULES.add(new SimpleMod("Jump Circles", "Круги прыжков", "Волны под ногами при прыжке", "Визуал", true));
        MODULES.add(new StretchMod());
        MODULES.add(new PotatoGraphicsMod());

        openGuiKeyM = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Открыть Pulse (M)", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "Pulse Visuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long h = client.getWindow().getHandle();
            if ((GLFW.glfwGetKey(h, GLFW.GLFW_KEY_M) == GLFW.GLFW_PRESS || openGuiKeyM.wasPressed()) && client.currentScreen == null) {
                client.setScreen(new PulseGui());
            }
        });

        HudRenderCallback.EVENT.register((ctx, c) -> {
            if (MC.player != null && !MC.options.hudHidden) {
                for (Module m : MODULES) if (m.enabled) m.onHud(ctx);
            }
        });
    }

    public static abstract class Module {
        public String eng, rus, desc, cat;
        public boolean enabled;
        public Module(String e, String r, String d, String c, boolean def) { eng = e; rus = r; desc = d; cat = c; enabled = def; }
        public void toggle() { enabled = !enabled; }
        public void onHud(DrawContext ctx) {}
    }

    public static class SimpleMod extends Module {
        public SimpleMod(String e, String r, String d, String c, boolean def) { super(e, r, d, c, def); }
    }

    public static class TargetHudMod extends Module {
        private float animHp = 20f;
        public TargetHudMod() { super("Target HUD", "Карточка цели", "Ник, плавное ХП и дистанция", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            if (!(MC.targetedEntity instanceof PlayerEntity t)) return;
            int x = ctx.getScaledWindowWidth() / 2 + 16, y = ctx.getScaledWindowHeight() / 2 + 10, w = 116, h = 34;
            float hp = t.getHealth() + t.getAbsorptionAmount(), max = t.getMaxHealth();
            animHp = MathHelper.lerp(0.15f, animHp, Math.min(hp, max));
            ctx.fill(x, y, x + w, y + h, 0xCC11131B);
            ctx.fill(x, y, x + w, y + 1, 0xFF7B61FF);
            ctx.drawTextWithShadow(MC.textRenderer, t.getName().getString(), x + 6, y + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(MC.textRenderer, String.format("%.1fm", MC.player.distanceTo(t)), x + w - 28, y + 5, 0xFFAAAAAA);
            ctx.fill(x + 6, y + 20, x + w - 6, y + 27, 0xFF232736);
            ctx.fill(x + 6, y + 20, x + 6 + (int)((w - 12) * (animHp / max)), y + 27, 0xFF7B61FF);
            ctx.drawCenteredTextWithShadow(MC.textRenderer, String.format("%.1f HP", hp), x + w / 2, y + 19, 0xFFFFFFFF);
        }
    }
    public static class KeystrokesMod extends Module {
        public KeystrokesMod() { super("Keystrokes", "Кнопки WASD", "Нажатия клавиш движения", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            key(ctx, "W", 28, 10, MC.options.forwardKey.isPressed());
            key(ctx, "A", 10, 28, MC.options.leftKey.isPressed());
            key(ctx, "S", 28, 28, MC.options.backKey.isPressed());
            key(ctx, "D", 46, 28, MC.options.rightKey.isPressed());
        }
        private void key(DrawContext ctx, String k, int x, int y, boolean p) {
            ctx.fill(x, y, x + 16, y + 16, p ? 0xDD7B61FF : 0xAA11131B);
            ctx.drawCenteredTextWithShadow(MC.textRenderer, k, x + 8, y + 4, 0xFFFFFFFF);
        }
    }

    public static class LowHpMod extends Module {
        public LowHpMod() { super("Low HP Alert", "Индикатор малого ХП", "Красная рамка при ХП ниже 7", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            if (MC.player.getHealth() <= 7.0f) {
                int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
                ctx.fill(0, 0, w, 3, 0x99FF2A4B); ctx.fill(0, h - 3, w, h, 0x99FF2A4B);
                ctx.drawCenteredTextWithShadow(MC.textRenderer, "§c§lLOW HP!", w / 2, h / 2 - 25, 0xFFFFFFFF);
            }
        }
    }

    public static class MaceHelperMod extends Module {
        public MaceHelperMod() { super("Mace Helper", "Хелпер булавы", "Высота падения для булавы", "PvP", true); }
        @Override
        public void onHud(DrawContext ctx) {
            if (MC.player.getMainHandStack().isOf(Items.MACE) && MC.player.fallDistance > 1.5f) {
                ctx.drawCenteredTextWithShadow(MC.textRenderer, String.format("§aБулава: %.1fм", MC.player.fallDistance), ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2 + 15, 0xFFFFFFFF);
            }
        }
    }

    public static class FtHelperMod extends Module {
        public FtHelperMod() { super("FT Helper", "Хелпер FunTime", "Статус и таймеры ФТ", "FunTime", true); }
        @Override
        public void onHud(DrawContext ctx) {
            int y = ctx.getScaledWindowHeight() - 20;
            ctx.fill(8, y - 2, 106, y + 11, 0xAA11131B);
            ctx.drawTextWithShadow(MC.textRenderer, "§dPulse §7| §fFT Ready", 10, y, 0xFFFFFFFF);
        }
    }

    public static class StretchMod extends Module {
        private int mode = 0;
        private static final String[] NAMES = {"ВЫКЛ", "4:3", "5:4", "1:1"};
        private static final float[] MULTS = {1.0f, 1.35f, 1.55f, 1.85f};
        public StretchMod() { super("Stretch: ВЫКЛ", "Растяг: ВЫКЛ", "Клики меняют режим: 4:3 -> 5:4 -> 1:1", "Визуал", false); }
        public float getMultiplier() { return MULTS[mode]; }
        @Override
        public void toggle() {
            mode = (mode + 1) % NAMES.length;
            this.enabled = (mode != 0);
            this.eng = "Stretch: " + NAMES[mode];
            this.rus = "Растяг: " + NAMES[mode];
        }
    }

    public static class PotatoGraphicsMod extends Module {
        private GraphicsMode g; private ParticlesMode p; private CloudRenderMode c;
        private boolean ao, sh, bob; private int d, s, b; private double e, gl;
        public PotatoGraphicsMod() { super("Ultra FPS Boost", "Ультра буст FPS", "Максимально урезает графику в 1 клик", "Визуал", false); }
        @Override
        public void toggle() {
            super.toggle();
            GameOptions o = MC.options;
            if (o == null) return;
            if (enabled) {
                g = o.getGraphicsMode().getValue(); p = o.getParticles().getValue(); c = o.getCloudRenderMode().getValue();
                ao = o.getAo().getValue(); sh = o.getEntityShadows().getValue(); bob = o.getBobView().getValue();
                d = o.getViewDistance().getValue(); s = o.getSimulationDistance().getValue();
                e = o.getEntityDistanceScaling().getValue(); b = o.getBiomeBlendRadius().getValue(); gl = o.getGlintSpeed().getValue();
                o.getGraphicsMode().setValue(GraphicsMode.FAST); o.getParticles().setValue(ParticlesMode.MINIMAL);
                o.getCloudRenderMode().setValue(CloudRenderMode.OFF); o.getAo().setValue(false);
                o.getEntityShadows().setValue(false); o.getBobView().setValue(false);
                o.getViewDistance().setValue(4); o.getSimulationDistance().setValue(4);
                o.getEntityDistanceScaling().setValue(0.5); o.getBiomeBlendRadius().setValue(0); o.getGlintSpeed().setValue(0.0);
            } else if (g != null) {
                o.getGraphicsMode().setValue(g); o.getParticles().setValue(p); o.getCloudRenderMode().setValue(c);
                o.getAo().setValue(ao); o.getEntityShadows().setValue(sh); o.getBobView().setValue(bob);
                o.getViewDistance().setValue(d); o.getSimulationDistance().setValue(s);
                o.getEntityDistanceScaling().setValue(e); o.getBiomeBlendRadius().setValue(b); o.getGlintSpeed().setValue(gl);
            }
            o.write();
            if (MC.worldRenderer != null) MC.worldRenderer.reload();
        }
    }

    public static class PulseGui extends Screen {
        private static final String[] CATS = {"PvP", "FunTime", "Визуал"};
        public PulseGui() { super(Text.literal("Pulse GUI")); }

        @Override
        public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, this.width, this.height, 0x880A0C10);
        }

        @Override
        public void render(DrawContext ctx, int mx, int my, float delta) {
            this.renderBackground(ctx, mx, my, delta);
            Module hovMod = null;
            int colW = ((width - 48) / 3) & ~1;
            for (int c = 0; c < CATS.length; c++) {
                int x = 16 + c * (colW + 8), y = 18;
                ctx.fill(x, y, x + colW, y + 18, 0xFF151822);
                ctx.fill(x, y + 17, x + colW, y + 18, 0xFF7B61FF);
                ctx.drawCenteredTextWithShadow(textRenderer, CATS[c], x + colW / 2, y + 5, 0xFFFFFFFF);
                y += 20;
                for (Module m : MODULES) {
                    if (!m.cat.equals(CATS[c])) continue;
                    boolean hov = mx >= x && mx <= x + colW && my >= y && my <= y + 16;
                    if (hov) hovMod = m;
                    ctx.fill(x, y, x + colW, y + 16, m.enabled ? (hov ? 0xFF735CFF : 0xEE5A45D6) : (hov ? 0xFF222636 : 0xEE12141C));
                    ctx.drawTextWithShadow(textRenderer, hov ? m.rus : m.eng, x + 6, y + 4, 0xFFFFFFFF);
                    y += 17;
                }
            }
            if (hovMod != null) {
                int barY = height - 28;
                ctx.fill(16, barY, width - 16, height - 8, 0xFF141720);
                ctx.fill(16, barY, 19, height - 8, 0xFF7B61FF);
                ctx.drawTextWithShadow(textRenderer, "§b" + hovMod.rus + " §7— §f" + hovMod.desc, 25, barY + 6, 0xFFFFFFFF);
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int btn) {
            int colW = ((width - 48) / 3) & ~1;
            for (int c = 0; c < CATS.length; c++) {
                int x = 16 + c * (colW + 8), y = 38;
                for (Module m : MODULES) {
                    if (!m.cat.equals(CATS[c])) continue;
                    if (mx >= x && mx <= x + colW && my >= y && my <= y + 16) { m.toggle(); return true; }
                    y += 17;
                }
            }
            return super.mouseClicked(mx, my, btn);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}
