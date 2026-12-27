package dev.monovisuals;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Список модулей по центру; блоки HUD перетаскиваются мышью. */
public final class MenuScreen extends Screen {
    private static final int W = 180, ROW = 16;
    private Module dragged;
    private int mouseX, mouseY, dx, dy;

    public MenuScreen() {
        super(Component.literal("Mono Visuals"));
    }

    private int left() { return (width - W) / 2; }

    private int top() { return (height - Module.values().length * ROW) / 2; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        mouseX = mx;
        mouseY = my;
        if (dragged != null) {
            dragged.x = Math.max(0, Math.min(width - 20, mx - dx));
            dragged.y = Math.max(0, Math.min(height - 16, my - dy));
        }
        int x = left(), y = top();
        g.fill(x, y - 20, x + W, y + Module.values().length * ROW + 4, 0xCC101012);
        g.centeredText(font, "Mono Visuals", width / 2, y - 14, 0xFFF2F2F2);
        for (Module m : Module.values()) {
            g.text(font, Component.translatable("monovisuals.module." + m.id), x + 8, y + 4, m.enabled ? 0xFFF2F2F2 : 0xFF8A8A90);
            g.fill(x + W - 16, y + 4, x + W - 8, y + 12, m.enabled ? 0xFFFFFFFF : 0xFF3A3A40);
            y += ROW;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() != 0) return super.mouseClicked(event, doubled);
        int x = left(), row = Math.floorDiv(mouseY - top(), ROW);
        if (mouseX >= x && mouseX < x + W && row >= 0 && row < Module.values().length) {
            Module m = Module.values()[row];
            m.enabled = !m.enabled;
            Config.save();
            return true;
        }
        for (Module m : Module.values()) {
            if (m.enabled && m.movable() && mouseX >= m.x && mouseX < m.x + 80 && mouseY >= m.y && mouseY < m.y + 16) {
                dragged = m;
                dx = mouseX - m.x;
                dy = mouseY - m.y;
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged != null) {
            dragged = null;
            Config.save();
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
