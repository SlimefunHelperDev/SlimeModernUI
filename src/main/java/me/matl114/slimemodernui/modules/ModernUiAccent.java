package me.matl114.slimemodernui.modules;

import me.matl114.managers.config.ConfigEnum;

public enum ModernUiAccent implements ConfigEnum {
    ROSEWATER(0xFFDC8A78, 0xFFF2D5CF, 0xFFF4DBD6, 0xFFF5E0DC),
    FLAMINGO(0xFFDD7878, 0xFFEEBEBE, 0xFFF0C6C6, 0xFFF2CDCD),
    PINK(0xFFEA76CB, 0xFFF4B8E4, 0xFFF5BDE6, 0xFFF5C2E7),
    MAUVE(0xFF8839EF, 0xFFCA9EE6, 0xFFC6A0F6, 0xFFCBA6F7),
    MAROON(0xFFE64553, 0xFFEA999C, 0xFFEE99A0, 0xFFEBA0AC),
    PEACH(0xFFFE640B, 0xFFEF9F76, 0xFFF5A97F, 0xFFFAB387),
    TEAL(0xFF179299, 0xFF81C8BE, 0xFF8BD5CA, 0xFF94E2D5),
    SKY(0xFF04A5E5, 0xFF99D1DB, 0xFF91D7E3, 0xFF89DCEB),
    SAPPHIRE(0xFF209FB5, 0xFF85C1DC, 0xFF7DC4E4, 0xFF74C7EC),
    LAVENDER(0xFF7287FD, 0xFFBABBF1, 0xFFB7BDF8, 0xFFB4BEFE),
    RED(0xFFD20F39, 0xFFE78284, 0xFFED8796, 0xFFF38BA8),
    BLUE(0xFF1E66F5, 0xFF8CAAEE, 0xFF8AADF4, 0xFF89B4FA),
    YELLOW(0xFFDF8E1D, 0xFFE5C890, 0xFFEED49F, 0xFFF9E2AF),
    GREEN(0xFF40A02B, 0xFFA6D189, 0xFFA6DA95, 0xFFA6E3A1);

    private final int latte;
    private final int frappe;
    private final int macchiato;
    private final int mocha;

    ModernUiAccent(int latte, int frappe, int macchiato, int mocha) {
        this.latte = latte;
        this.frappe = frappe;
        this.macchiato = macchiato;
        this.mocha = mocha;
    }

    public int color(ModernUiFlavor flavor) {
        return switch (flavor) {
            case LATTE -> latte;
            case FRAPPE -> frappe;
            case MACCHIATO -> macchiato;
            case MOCHA -> mocha;
        };
    }

    @Override
    public String getConfigEnumType() {
        return "modern_ui_accent";
    }
}
