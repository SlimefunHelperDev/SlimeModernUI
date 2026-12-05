/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.util.Language
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.text.StringVisitable
 *  net.minecraft.text.OrderedText
 */
package me.matl114.slimemodernui.gui;

import me.matl114.slimemodernui.modules.ModernUiModule;
import me.matl114.gui.basic.RenderHandler;
import me.matl114.gui.basic.TextAlign;
import me.matl114.renderer.text.TextDrawer;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import net.minecraft.util.Identifier;

public final class ModernUiDraw {
    public static final int RED = -41620;
    private static final Identifier CORNERS = Identifier.of("slime-modern-ui", "textures/gui/rounded_corners.png");

    private ModernUiDraw() {}

    public static int alpha(int color) {
        return color >>> 24;
    }

    public static int withAlpha(int color, int alpha) {
        return Math.max(0, Math.min(255, alpha)) << 24 | color & 0xFFFFFF;
    }

    public static int scaleAlpha(int color, float factor) {
        return ModernUiDraw.withAlpha(color, Math.round((float) ModernUiDraw.alpha(color) * factor));
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int aa = a >>> 24;
        int ar = a >> 16 & 0xFF;
        int ag = a >> 8 & 0xFF;
        int ab = a & 0xFF;
        int ba = b >>> 24;
        int br = b >> 16 & 0xFF;
        int bg = b >> 8 & 0xFF;
        int bb = b & 0xFF;
        return Math.round((float) aa + (float) (ba - aa) * t) << 24
                | Math.round((float) ar + (float) (br - ar) * t) << 16
                | Math.round((float) ag + (float) (bg - ag) * t) << 8
                | Math.round((float) ab + (float) (bb - ab) * t);
    }

    public static int shade(int color, float t) {
        int target = t >= 0.0f ? 0xFFFFFF : 0;
        return ModernUiDraw.withAlpha(
                ModernUiDraw.mix(color | 0xFF000000, target | 0xFF000000, Math.abs(t)), ModernUiDraw.alpha(color));
    }

    public static int pixelScale() {
        var window = MinecraftClient.getInstance().getWindow();
        // Derive the integer GUI scale from stable dimensions; getScaleFactor changes return type across versions.
        int scaledWidth = window.getScaledWidth();
        int scaledHeight = window.getScaledHeight();
        int framebufferWidth = window.getFramebufferWidth();
        int framebufferHeight = window.getFramebufferHeight();
        double scaleX = scaledWidth > 0 && framebufferWidth > 0
                ? (double) framebufferWidth / scaledWidth
                : 0.0;
        double scaleY = scaledHeight > 0 && framebufferHeight > 0
                ? (double) framebufferHeight / scaledHeight
                : 0.0;
        double scale = Math.max(scaleX, scaleY);
        return scale > 0.0 ? Math.max(1, (int) Math.round(scale)) : 1;
    }

    private static void enterPixels(VDrawContext context, int k) {
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(1.0f / (float) k, 1.0f / (float) k);
    }

    private static void exitPixels(VDrawContext context) {
        context.getMatrices().popMatrix();
    }

    private static float cornerInset(float radius, int row) {
        float dy = radius - ((float) row + 0.5f);
        if (dy <= 0.0f) {
            return 0.0f;
        }
        return radius - (float) Math.sqrt(Math.max(0.0f, radius * radius - dy * dy));
    }

    private static void fillRowAA(VDrawContext context, int left, int right, int y, float inset, int color) {
        int full = (int) Math.ceil(inset);
        if (left + full >= right - full) {
            return;
        }
        context.fill(left + full, y, right - full, y + 1, color);
        float coverage = (float) full - inset;
        if (full > 0 && coverage > 0.03f) {
            int edge = ModernUiDraw.scaleAlpha(color, coverage);
            context.fill(left + full - 1, y, left + full, y + 1, edge);
            context.fill(right - full, y, right - full + 1, y + 1, edge);
        }
    }

    private static boolean rounded() {
        return ModernUiModule.INSTANCE != null && ModernUiModule.INSTANCE.roundedCorners.get();
    }

    private static int cornerSize(int x1, int y1, int x2, int y2, float radius) {
        return Math.max(0, Math.min(Math.round(radius), Math.min(x2 - x1, y2 - y1) / 2));
    }

    private static void corner(VDrawContext context, int x, int y, int r, int quadrant, boolean ring) {
        float u1 = ring ? 0.5f : 0.0f;
        float u2 = u1 + 0.5f;
        float v1 = 0.0f;
        float v2 = 1.0f;
        if ((quadrant & 1) != 0) { float swap = u1; u1 = u2; u2 = swap; }
        if ((quadrant & 2) != 0) { float swap = v1; v1 = v2; v2 = swap; }
        context.drawTexturedQuad(CORNERS, x, x + r, y, y + r, 0, u1, u2, v1, v2);
    }

    private static void roundedFill(VDrawContext context, int x1, int y1, int x2, int y2,
            float radius, int color, boolean tl, boolean tr, boolean bl, boolean br) {
        int r = cornerSize(x1, y1, x2, y2, radius);
        if (r == 0) { context.fill(x1, y1, x2, y2, color); return; }
        context.fill(x1 + r, y1, x2 - r, y2, color);
        context.fill(x1, y1 + r, x1 + r, y2 - r, color);
        context.fill(x2 - r, y1 + r, x2, y2 - r, color);
        context.setShaderColor(color);
        if (tl) corner(context, x1, y1, r, 0, false); else context.fill(x1, y1, x1 + r, y1 + r, color);
        if (tr) corner(context, x2 - r, y1, r, 1, false); else context.fill(x2 - r, y1, x2, y1 + r, color);
        if (bl) corner(context, x1, y2 - r, r, 2, false); else context.fill(x1, y2 - r, x1 + r, y2, color);
        if (br) corner(context, x2 - r, y2 - r, r, 3, false); else context.fill(x2 - r, y2 - r, x2, y2, color);
        context.setShaderColor(0xFFFFFFFF);
    }

    public static void roundRect(VDrawContext context, int x1, int y1, int x2, int y2, float radius, int color) {
        ModernUiDraw.roundRect(context, x1, y1, x2, y2, radius, color, true, true);
    }

    public static void roundRect(
            VDrawContext context,
            int x1,
            int y1,
            int x2,
            int y2,
            float radius,
            int color,
            boolean roundTop,
            boolean roundBottom) {
        if (x2 <= x1 || y2 <= y1 || ModernUiDraw.alpha(color) == 0) {
            return;
        }
        if (rounded()) roundedFill(context, x1, y1, x2, y2, radius, color,
                roundTop, roundTop, roundBottom, roundBottom);
        else context.fill(x1, y1, x2, y2, color);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void roundRectPx(
            VDrawContext context,
            int px1,
            int py1,
            int px2,
            int py2,
            float r,
            int color,
            boolean roundTop,
            boolean roundBottom,
            int k) {
        r = Math.max(0.0f, Math.min(r, (float) Math.min(px2 - px1, py2 - py1) / 2.0f));
        int rows = (int) Math.ceil(r);
        ModernUiDraw.enterPixels(context, k);
        try {
            int bottom;
            int top = roundTop ? py1 + rows : py1;
            int n = bottom = roundBottom ? py2 - rows : py2;
            if (bottom > top) {
                context.fill(px1, top, px2, bottom, color);
            }
            for (int i = 0; i < rows; ++i) {
                float inset = ModernUiDraw.cornerInset(r, i);
                if (roundTop) {
                    ModernUiDraw.fillRowAA(context, px1, px2, py1 + i, inset, color);
                }
                if (!roundBottom) continue;
                ModernUiDraw.fillRowAA(context, px1, px2, py2 - 1 - i, inset, color);
            }
        } finally {
            ModernUiDraw.exitPixels(context);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void roundRectCorners(
            VDrawContext context,
            int x1,
            int y1,
            int x2,
            int y2,
            float radius,
            int color,
            boolean tl,
            boolean tr,
            boolean bl,
            boolean br) {
        if (x2 > x1 && y2 > y1 && ModernUiDraw.alpha(color) != 0) {
            if (rounded()) roundedFill(context, x1, y1, x2, y2, radius, color, tl, tr, bl, br);
            else context.fill(x1, y1, x2, y2, color);
        }
    }

    private static void cornerRow(VDrawContext context, int left, int right, int y, float li, float ri, int color) {
        int fr;
        int fl = (int) Math.ceil(li);
        if (left + fl >= right - (fr = (int) Math.ceil(ri))) {
            return;
        }
        context.fill(left + fl, y, right - fr, y + 1, color);
        float cl = (float) fl - li;
        float cr = (float) fr - ri;
        if (fl > 0 && cl > 0.03f) {
            context.fill(left + fl - 1, y, left + fl, y + 1, ModernUiDraw.scaleAlpha(color, cl));
        }
        if (fr > 0 && cr > 0.03f) {
            context.fill(right - fr, y, right - fr + 1, y + 1, ModernUiDraw.scaleAlpha(color, cr));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void vHairline(VDrawContext context, int x, int y1, int y2, int color) {
        int k = ModernUiDraw.pixelScale();
        ModernUiDraw.enterPixels(context, k);
        try {
            context.fill(x * k, y1 * k, x * k + 1, y2 * k, color);
        } finally {
            ModernUiDraw.exitPixels(context);
        }
    }

    public static void roundRing(VDrawContext context, int x1, int y1, int x2, int y2, float radius, int color) {
        ModernUiDraw.roundRing(context, x1, y1, x2, y2, radius, color, true, true, 1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void roundRing(
            VDrawContext context,
            int x1,
            int y1,
            int x2,
            int y2,
            float radius,
            int color,
            boolean roundTop,
            boolean roundBottom,
            int thicknessPx) {
        if (x2 <= x1 || y2 <= y1 || ModernUiDraw.alpha(color) == 0) return;
        int t = Math.max(1, (thicknessPx + ModernUiDraw.pixelScale() - 1) / ModernUiDraw.pixelScale());
        if (rounded() && roundTop && roundBottom) {
            int r = cornerSize(x1, y1, x2, y2, radius);
            if (r > 0) {
                context.fill(x1 + r, y1, x2 - r, y1 + t, color);
                context.fill(x1 + r, y2 - t, x2 - r, y2, color);
                context.fill(x1, y1 + r, x1 + t, y2 - r, color);
                context.fill(x2 - t, y1 + r, x2, y2 - r, color);
                context.setShaderColor(color);
                corner(context, x1, y1, r, 0, true);
                corner(context, x2 - r, y1, r, 1, true);
                corner(context, x1, y2 - r, r, 2, true);
                corner(context, x2 - r, y2 - r, r, 3, true);
                context.setShaderColor(0xFFFFFFFF);
                return;
            }
        }
        context.fill(x1, y1, x2, Math.min(y2, y1 + t), color);
        context.fill(x1, Math.max(y1, y2 - t), x2, y2, color);
        context.fill(x1, y1 + t, Math.min(x2, x1 + t), y2 - t, color);
        context.fill(Math.max(x1, x2 - t), y1 + t, x2, y2 - t, color);
    }

    private static void ringRow(
            VDrawContext context, int px1, int px2, int y, int i, float r, float ri, int t, boolean round, int color) {
        int outer;
        int n = outer = round ? (int) Math.ceil(ModernUiDraw.cornerInset(r, i)) : 0;
        if (i < t) {
            if (px1 + outer < px2 - outer) {
                context.fill(px1 + outer, y, px2 - outer, y + 1, color);
            }
            return;
        }
        int inner = t + (round ? (int) Math.ceil(ModernUiDraw.cornerInset(ri, i - t)) : 0);
        if (px1 + (inner = Math.max(inner, outer + 1)) > px2 - inner) {
            context.fill(px1 + outer, y, px2 - outer, y + 1, color);
            return;
        }
        context.fill(px1 + outer, y, px1 + inner, y + 1, color);
        context.fill(px2 - inner, y, px2 - outer, y + 1, color);
    }

    public static void shadow(VDrawContext context, int x1, int y1, int x2, int y2, float radius, int strength) {
        int alpha = Math.max(0, Math.min(255, strength / 3));
        for (int i = 3; i >= 1; --i) {
            ModernUiDraw.roundRect(context, x1 - i, y1 - i, x2 + i, y2 + i, radius + i, alpha << 24);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void hairline(VDrawContext context, int x1, int x2, int y, int color) {
        int k = ModernUiDraw.pixelScale();
        ModernUiDraw.enterPixels(context, k);
        try {
            context.fill(x1 * k, y * k, x2 * k, y * k + 1, color);
        } finally {
            ModernUiDraw.exitPixels(context);
        }
    }

    public static void hGradient(VDrawContext context, int x1, int y1, int x2, int y2, int left, int right) {
        context.fillGuiGradient(x1, y1, x2, y2, left, left, right, right, 0);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void chevron(VDrawContext context, float cx, float cy, float size, boolean expanded, int color) {
        int k = ModernUiDraw.pixelScale();
        float arm = Math.max(2.0f, size * (float) k / 2.0f);
        int thick = Math.max(2, Math.round((float) k * 0.6f));
        float px = cx * (float) k;
        float py = cy * (float) k;
        ModernUiDraw.enterPixels(context, k);
        try {
            if (expanded) {
                ModernUiDraw.line(context, px - arm, py - arm / 2.0f, px, py + arm / 2.0f, thick, color);
                ModernUiDraw.line(context, px, py + arm / 2.0f, px + arm, py - arm / 2.0f, thick, color);
            } else {
                ModernUiDraw.line(context, px - arm / 2.0f, py - arm, px + arm / 2.0f, py, thick, color);
                ModernUiDraw.line(context, px + arm / 2.0f, py, px - arm / 2.0f, py + arm, thick, color);
            }
        } finally {
            ModernUiDraw.exitPixels(context);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void check(VDrawContext context, int x1, int y1, int x2, int y2, int color) {
        int k = ModernUiDraw.pixelScale();
        int w = (x2 - x1) * k;
        int h = (y2 - y1) * k;
        int s = Math.min(w, h);
        int ox = x1 * k + (w - s) / 2;
        int oy = y1 * k + (h - s) / 2;
        int thick = Math.max(2, Math.round((float) s * 0.13f));
        ModernUiDraw.enterPixels(context, k);
        try {
            ModernUiDraw.line(
                    context,
                    (float) ox + (float) s * 0.22f,
                    (float) oy + (float) s * 0.5f,
                    (float) ox + (float) s * 0.42f,
                    (float) oy + (float) s * 0.7f,
                    thick,
                    color);
            ModernUiDraw.line(
                    context,
                    (float) ox + (float) s * 0.42f,
                    (float) oy + (float) s * 0.7f,
                    (float) ox + (float) s * 0.8f,
                    (float) oy + (float) s * 0.3f,
                    thick,
                    color);
        } finally {
            ModernUiDraw.exitPixels(context);
        }
    }

    private static void line(VDrawContext context, float x1, float y1, float x2, float y2, int thick, int color) {
        int steps = Math.max(1, Math.round(Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1))));
        int half = thick / 2;
        for (int i = 0; i <= steps; ++i) {
            float t = (float) i / (float) steps;
            int x = Math.round(x1 + (x2 - x1) * t);
            int y = Math.round(y1 + (y2 - y1) * t);
            context.fill(x - half, y - half, x - half + thick, y - half + thick, color);
        }
    }

    public static void toggleSwitch(
            VDrawContext context, int x1, int y1, int w, int h, float t, boolean hover, int accent) {
        float radius = (float) h / 2.0f;
        ModernUiDraw.roundRect(context, x1, y1, x1 + w, y1 + h, radius, hover ? 0x40FFFFFF : 0x2CFFFFFF);
        if (t > 0.0f) {
            ModernUiDraw.roundRect(context, x1, y1, x1 + w, y1 + h, radius, ModernUiDraw.scaleAlpha(accent, t));
        }
        int k = ModernUiDraw.pixelScale();
        float inset = Math.max(1.0f, (float) k * 0.75f);
        float knob = (float) (h * k) - 2.0f * inset;
        float travel = (float) (w * k) - 2.0f * inset - knob;
        int kx = Math.round((float) (x1 * k) + inset + travel * t);
        int ky = Math.round((float) (y1 * k) + inset);
        int size = Math.round(knob);
        int knobColor = ModernUiDraw.mix(-4604471, -1, t);
        ModernUiDraw.enterPixels(context, k);
        try {
            if (rounded()) roundedFill(context, kx, ky, kx + size, ky + size, size / 2.0f,
                    knobColor, true, true, true, true);
            else context.fill(kx, ky, kx + size, ky + size, knobColor);
        } finally {
            ModernUiDraw.exitPixels(context);
        }
    }

    public static float crispScale(float wanted) {
        int k = ModernUiDraw.pixelScale();
        int target = (int) Math.floor((float) k * wanted);
        return (float) Math.max(1, target) / (float) k;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void textScaled(VDrawContext context, Text text, float x, float y, float scale, int color) {
        if (text == null) {
            return;
        }
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate(x, y);
            context.getMatrices().scale(scale, scale);
            context.drawText(context.getTextDrawer(), text.asOrderedText(), 0, 0, color, false);
        } finally {
            context.getMatrices().popMatrix();
        }
    }

    public static float textTop(VDrawContext context, float y1, float y2) {
        return (y1 + y2 - context.getTextDrawer().getTextHeight()) / 2.0f + 0.5f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void text(
            VDrawContext context,
            Text text,
            int x1,
            int y1,
            int x2,
            int y2,
            int color,
            TextAlign align,
            boolean scroll) {
        if (text == null) {
            return;
        }
        TextDrawer drawer = context.getTextDrawer();
        OrderedText ordered = text.asOrderedText();
        int width = drawer.getWidth(ordered);
        int available = x2 - x1;
        if (available <= 0) {
            return;
        }
        if (width > available) {
            if (scroll) {
                RenderHandler.drawScrollingText(
                        context, drawer, ordered, x1 - 2, y1, x2 + 2, y2, color, TextAlign.LEFT);
                return;
            }
            String dots = "..";
            StringVisitable trimmed =
                    drawer.trimToWidth((StringVisitable) text, Math.max(0, available - drawer.getWidth(dots)));
            ordered = Language.getInstance().reorder(StringVisitable.concat((StringVisitable[])
                    new StringVisitable[] {trimmed, StringVisitable.plain((String) dots)}));
            width = drawer.getWidth(ordered);
            align = TextAlign.LEFT;
        }
        float x =
                switch (align == null ? TextAlign.LEFT : align) {
                    default -> throw new MatchException(null, null);
                    case TextAlign.LEFT -> x1;
                    case TextAlign.RIGHT -> x2 - width;
                    case TextAlign.MIDDLE -> (float) (x1 + x2 - width) / 2.0f;
                };
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate(Math.round(x), ModernUiDraw.textTop(context, y1, y2));
            context.drawText(drawer, ordered, 0, 0, color, false);
        } finally {
            context.getMatrices().popMatrix();
        }
    }
}
