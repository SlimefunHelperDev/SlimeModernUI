package me.matl114.slimemodernui.modules;

import me.matl114.managers.config.ConfigEnum;

public enum ModernUiFlavor implements ConfigEnum {
    LATTE(0xFFEFF1F5, 0xFFE6E9EF, 0xFFDCE0E8, 0xFFCCD0DA, 0xFFBCC0CC, 0xFFACB0BE,
            0xFF4C4F69, 0xFF6C6F85, 0xFF5C5F77, 0xFF9CA0B0),
    FRAPPE(0xFF303446, 0xFF292C3C, 0xFF232634, 0xFF414559, 0xFF51576D, 0xFF626880,
            0xFFC6D0F5, 0xFFA5ADCE, 0xFFB5BFE2, 0xFF737994),
    MACCHIATO(0xFF24273A, 0xFF1E2030, 0xFF181926, 0xFF363A4F, 0xFF494D64, 0xFF5B6078,
            0xFFCAD3F5, 0xFFA5ADCB, 0xFFB8C0E0, 0xFF6E738D),
    MOCHA(0xFF1E1E2E, 0xFF181825, 0xFF11111B, 0xFF313244, 0xFF45475A, 0xFF585B70,
            0xFFCDD6F4, 0xFFA6ADC8, 0xFFBAC2DE, 0xFF6C7086);

    private final int base;
    private final int mantle;
    private final int crust;
    private final int surface0;
    private final int surface1;
    private final int surface2;
    private final int text;
    private final int subtext0;
    private final int subtext1;
    private final int overlay0;

    ModernUiFlavor(
            int base,
            int mantle,
            int crust,
            int surface0,
            int surface1,
            int surface2,
            int text,
            int subtext0,
            int subtext1,
            int overlay0) {
        this.base = base;
        this.mantle = mantle;
        this.crust = crust;
        this.surface0 = surface0;
        this.surface1 = surface1;
        this.surface2 = surface2;
        this.text = text;
        this.subtext0 = subtext0;
        this.subtext1 = subtext1;
        this.overlay0 = overlay0;
    }

    public int base() { return base; }
    public int mantle() { return mantle; }
    public int crust() { return crust; }
    public int surface0() { return surface0; }
    public int surface1() { return surface1; }
    public int surface2() { return surface2; }
    public int text() { return text; }
    public int subtext0() { return subtext0; }
    public int subtext1() { return subtext1; }
    public int overlay0() { return overlay0; }

    @Override
    public String getConfigEnumType() {
        return "modern_ui_flavor";
    }
}
