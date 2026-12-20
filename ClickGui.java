package com.strikecannon.client.gui;

import com.strikecannon.module.Module;
import com.strikecannon.module.Modules;
import com.strikecannon.module.Setting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Panel-style ClickGUI. Left click = toggle module, right click = expand settings, drag header to move. */
public class ClickGui extends Screen {
    private static final int W = 150, HEAD = 22, ROW = 20, SROW = 18;
    private static final int ACCENT = 0xFF8A5CF6, ON = 0xFF5B3BB0, BG = 0xE6141418, BG2 = 0xE61E1E26;
    private static int px = 40, py = 40;
    private static final List<Module> MODULES = List.of(Modules.CANNON);

    private boolean dragPanel; private int dragOx, dragOy;
    private Setting.Number slider;

    public ClickGui() { super(Text.literal("ClickGUI")); }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x66000000);
        int y = py;
        ctx.fill(px, y, px + W, y + HEAD, ACCENT);
        ctx.drawText(textRenderer, "Cannons", px + 8, y + 7, 0xFFFFFFFF, true);
        y += HEAD;
        for (Module m : MODULES) {
            boolean hover = in(mx, my, px, y, W, ROW);
            ctx.fill(px, y, px + W, y + ROW, m.enabled ? ON : (hover ? 0xE6202028 : BG));
            ctx.drawText(textRenderer, m.name, px + 8, y + 6, m.enabled ? 0xFFFFFFFF : 0xFFBBBBBB, true);
            ctx.drawText(textRenderer, m.open ? "-" : "+", px + W - 12, y + 6, 0xFFBBBBBB, true);
            y += ROW;
            if (m.open) {
                for (Setting s : m.settings) {
                    ctx.fill(px, y, px + W, y + SROW, BG2);
                    if (s instanceof Setting.Number n) {
                        ctx.fill(px, y, px + (int) (W * n.fraction()), y + SROW, 0x668A5CF6);
                        ctx.drawText(textRenderer, n.name + ": " + n.asInt(), px + 10, y + 5, 0xFFFFFFFF, true);
                    } else if (s instanceof Setting.Mode md) {
                        ctx.drawText(textRenderer, md.name + ": " + md.get(), px + 10, y + 5, 0xFFFFFFFF, true);
                    }
                    y += SROW;
                }
            }
        }
        ctx.fill(px, y, px + W, y + 2, ACCENT);
        int ty = py + HEAD;
        for (Module m : MODULES) {
            if (in(mx, my, px, ty, W, ROW)) ctx.drawText(textRenderer, m.description, px + W + 6, ty + 6, 0xFFCCCCCC, true);
            ty += ROW + (m.open ? SROW * m.settings.size() : 0);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y(); int button = click.button();
        int y = py;
        if (in(mx, my, px, y, W, HEAD) && button == 0) { dragPanel = true; dragOx = (int) mx - px; dragOy = (int) my - py; return true; }
        y += HEAD;
        for (Module m : MODULES) {
            if (in(mx, my, px, y, W, ROW)) {
                if (button == 0) m.enabled = !m.enabled;
                else if (button == 1) m.open = !m.open;
                return true;
            }
            y += ROW;
            if (m.open) for (Setting s : m.settings) {
                if (in(mx, my, px, y, W, SROW)) {
                    if (s instanceof Setting.Number n) { slider = n; n.setFromFraction((mx - px) / W); }
                    else if (s instanceof Setting.Mode md) md.cycle();
                    return true;
                }
                y += SROW;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragPanel) { px = (int) click.x() - dragOx; py = (int) click.y() - dragOy; return true; }
        if (slider != null) { slider.setFromFraction((click.x() - px) / W); return true; }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragPanel = false; slider = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
}
