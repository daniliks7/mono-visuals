package dev.monovisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private static final int BG = 0xCC101012, TEXT = 0xFFF2F2F2, DIM = 0xFF8A8A90;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static String death;

    public static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p != null && p.isDeadOrDying()) {
            death = (int) Math.floor(p.getX()) + " " + (int) Math.floor(p.getY()) + " " + (int) Math.floor(p.getZ());
        }
        if (mc.level == null) death = null;
    }

    public static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;
        if (Module.LOW_HEALTH.enabled && p.getHealth() <= 6 && !p.isDeadOrDying()) {
            int w = g.guiWidth(), h = g.guiHeight();
            for (int i = 0; i < 6; i++) {
                int c = (60 - i * 10) << 24 | 0x400000;
                int a = i * 4, b = a + 4;
                g.fill(a, a, w - a, b, c);
                g.fill(a, h - b, w - a, h - a, c);
                g.fill(a, b, b, h - b, c);
                g.fill(w - b, b, w - a, h - b, c);
            }
        }
        for (Module m : Module.values()) {
            if (m.enabled && m.movable()) draw(g, m, lines(mc, p, m));
        }
    }

    private static List<String> lines(Minecraft mc, LocalPlayer p, Module m) {
        List<String> out = new ArrayList<>();
        switch (m) {
            case WATERMARK -> out.add("Mono Visuals");
            case INFO -> {
                out.add("FPS " + mc.getFps());
                out.add((int) Math.floor(p.getX()) + " " + (int) Math.floor(p.getY()) + " " + (int) Math.floor(p.getZ()));
                out.add(p.getDirection().getName());
            }
            case POTIONS -> {
                for (MobEffectInstance e : p.getActiveEffects()) {
                    int s = e.getDuration() / 20;
                    String time = e.getDuration() < 0 ? "∞" : s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
                    out.add(e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
                }
            }
            case ARMOR -> {
                for (EquipmentSlot slot : ARMOR) {
                    ItemStack stack = p.getItemBySlot(slot);
                    if (stack.isEmpty()) continue;
                    String left = stack.isDamageableItem() ? "  " + (stack.getMaxDamage() - stack.getDamageValue()) : "";
                    out.add(stack.getHoverName().getString() + left);
                }
            }
            case DEATH -> {
                if (death != null) out.add("☠ " + death);
            }
            case KEYSTROKES -> {
                if (mc.options.keyUp.isDown()) out.add("W");
                if (mc.options.keyLeft.isDown()) out.add("A");
                if (mc.options.keyDown.isDown()) out.add("S");
                if (mc.options.keyRight.isDown()) out.add("D");
                if (mc.options.keyJump.isDown()) out.add("Space");
                if (mc.options.keyAttack.isDown()) out.add("LMB");
                if (mc.options.keyUse.isDown()) out.add("RMB");
                out = new ArrayList<>(List.of(out.isEmpty() ? "-" : String.join(" ", out)));
            }
            default -> { }
        }
        return out;
    }

    private static void draw(GuiGraphicsExtractor g, Module m, List<String> lines) {
        if (lines.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        int w = 0;
        for (String s : lines) w = Math.max(w, mc.font.width(s));
        g.fill(m.x, m.y, m.x + w + 8, m.y + lines.size() * 10 + 6, BG);
        for (int i = 0; i < lines.size(); i++) {
            g.text(mc.font, lines.get(i), m.x + 4, m.y + 4 + i * 10, i == 0 ? TEXT : DIM);
        }
    }

    public static void crosshair(GuiGraphicsExtractor g) {
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
        g.fill(x - 5, y, x - 2, y + 1, TEXT);
        g.fill(x + 3, y, x + 6, y + 1, TEXT);
        g.fill(x, y - 5, x + 1, y - 2, TEXT);
        g.fill(x, y + 3, x + 1, y + 6, TEXT);
    }
}
