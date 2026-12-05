package me.matl114.slimemodernui.gui;

import me.matl114.slimemodernui.modules.ModernUiFlavor;
import me.matl114.slimemodernui.modules.ModernUiModule;

public record ModernUiPalette(
        int accent,
        int base,
        int mantle,
        int crust,
        int surface0,
        int surface1,
        int surface2,
        int text,
        int subtext0,
        int subtext1,
        int overlay0,
        int panelAlpha,
        int radius) {

    public static ModernUiPalette current() {
        ModernUiModule config = ModernUiModule.INSTANCE;
        ModernUiFlavor flavor = config == null ? ModernUiFlavor.MOCHA : config.flavor.get();
        int accent = config == null ? 0xFFCBA6F7 : config.accent.get().color(flavor);
        int opacity = config == null ? 246 : (int) Math.round(config.panelOpacity.get() * 255.0);
        int radius = config == null ? 10 : config.cornerRadius.get();
        return new ModernUiPalette(
                accent,
                flavor.base(),
                flavor.mantle(),
                flavor.crust(),
                flavor.surface0(),
                flavor.surface1(),
                flavor.surface2(),
                flavor.text(),
                flavor.subtext0(),
                flavor.subtext1(),
                flavor.overlay0(),
                opacity,
                radius);
    }

    public int panel() {
        return ModernUiDraw.withAlpha(base, panelAlpha);
    }

    public int header() {
        return ModernUiDraw.withAlpha(mantle, panelAlpha);
    }
}
