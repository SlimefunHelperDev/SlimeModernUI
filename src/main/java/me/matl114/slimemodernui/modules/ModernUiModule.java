package me.matl114.slimemodernui.modules;

import me.matl114.accessors.gui.ScreenAccess;
import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.api.ModulePath;
import me.matl114.hacks.modules.task.ClickGui;
import me.matl114.hacks.utils.clickgui.ClickGuiStyle;
import me.matl114.hacks.utils.clickgui.ClickGuiStyles;
import me.matl114.managers.Configs;
import me.matl114.managers.config.DoubleRef;
import me.matl114.managers.config.EnumRef;
import me.matl114.managers.config.FlagRef;
import me.matl114.managers.config.IntRef;
import me.matl114.slimemodernui.SlimePlugin;
import me.matl114.slimemodernui.gui.ModernUiModulesScreen;
import net.minecraft.util.Identifier;

public final class ModernUiModule extends BaseModule {
    public static final Identifier STYLE_ID = Identifier.of(SlimePlugin.MOD_ID, "modernui");
    public static ModernUiModule INSTANCE;

    private final ModulePath settings = makePath(Configs.MISC_CONFIG, "modern-ui");
    public final EnumRef<ModernUiFlavor> flavor = builder(settings.add("flavor"), ModernUiFlavor.class)
            .defaultValue(ModernUiFlavor.MOCHA)
            .build();
    public final EnumRef<ModernUiAccent> accent = builder(settings.add("accent"), ModernUiAccent.class)
            .defaultValue(ModernUiAccent.MAUVE)
            .build();
    public final IntRef cornerRadius = intBuilder(settings.add("corner-radius"))
            .defaultValue(10)
            .validator(value -> value >= 4 && value <= 18)
            .build();
    public final FlagRef roundedCorners = builder(settings.add("rounded-corners"), Boolean.class)
            .defaultValue(false)
            .build();
    public final DoubleRef panelOpacity = doubleBuilder(settings.add("panel-opacity"))
            .defaultValue(0.96)
            .validator(value -> Double.isFinite(value) && value >= 0.65 && value <= 1.0)
            .build();
    public final IntRef windowWidth = intBuilder(settings.add("window-width"))
            .defaultValue(80)
            .validator(value -> value > 10)
            .build();
    public final IntRef windowGap = intBuilder(settings.add("window-gap"))
            .defaultValue(12)
            .validator(value -> value >= 4 && value <= 28)
            .build();
    public final IntRef windowMaxHeight = intBuilder(settings.add("window-max-height"))
            .defaultValue(160)
            .validator(value -> value >= 60 && value <= 1000)
            .build();

    private ClickGuiStyle style;

    public ModernUiModule() {
        super("ModernUI");
        INSTANCE = this;
    }

    @Override
    public void registerAll() {
        super.registerAll();
        style = ClickGuiStyles.register(new ClickGuiStyle(STYLE_ID, ModernUiModule::open));
    }

    @Override
    public <W> void unregisterAll() {
        if (style != null) {
            ClickGuiStyles.unregister(style);
            style = null;
        }
        super.unregisterAll();
    }

    private static void open(ClickGui clickGui, ClickGui.ClickGuiMetaData meta) {
        ModernUiModulesScreen screen = new ModernUiModulesScreen(clickGui, meta);
        ScreenAccess.of(screen).addCloseFuture(screen::saveWindowPositions);
        ScreenAccess.of(screen).openFromCurrent();
    }
}
