package me.matl114.slimemodernui.gui;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.matl114.gui.GenericScreen;
import me.matl114.gui.basic.AbstractElement;
import me.matl114.gui.basic.BoundedScrollListWidget;
import me.matl114.gui.basic.DrawableWidget;
import me.matl114.gui.basic.ExecutableWidget;
import me.matl114.gui.basic.HeaderListWidget;
import me.matl114.gui.basic.TextAlign;
import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.modules.task.ClickGui;
import me.matl114.managers.config.FlagRef;
import me.matl114.slimemodernui.modules.ModernUiModule;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModernUiModuleScreen extends GenericScreen {
    private static final int MAX_PANEL_WIDTH = 520;
    private static final int MAX_PANEL_HEIGHT = 440;
    private static final Identifier SCROLL_POSITIONS = Identifier.of(ModernUiModule.STYLE_ID.getNamespace(), "module_scroll_positions");
    private static final Codec<Map<String, Integer>> SCROLL_CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT);
    private final ClickGui clickGui;
    private final ClickGui.ClickGuiMetaData meta;
    private final BaseModule module;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private BoundedScrollListWidget settingsList;

    public ModernUiModuleScreen(ClickGui clickGui, ClickGui.ClickGuiMetaData meta, BaseModule module) {
        super(Text.literal("ModernUI module"), 0, 0);
        this.clickGui = clickGui;
        this.meta = meta;
        this.module = module;
    }

    @Override
    protected void init0() {
        super.init0();
        this.x = 0;
        this.y = 0;
    }

    @Override
    protected void refreshWidgets() {
        super.refreshWidgets();
        HeaderListWidget config = (HeaderListWidget) this.clickGui.createBaseModuleConfigurateScreen(this.module, this.meta);
        this.panelWidth = Math.min(Math.max(280, this.getWidth() - 24),
                Math.max(360, Math.min(MAX_PANEL_WIDTH, config.width() + 28)));
        this.panelHeight = Math.max(180, Math.min(MAX_PANEL_HEIGHT, this.getHeight() - 24));
        this.panelX = (this.getWidth() - this.panelWidth) / 2;
        this.panelY = (this.getHeight() - this.panelHeight) / 2;
        new DetailCanvas(this.getWidth(), this.getHeight()).addTo(this);
        config.setMaxHeight(this.panelHeight - 72);
        this.settingsList = config.getList();
        this.settingsList.x(this.panelX + 12);
        this.settingsList.y(this.panelY + 58);
        this.settingsList.setYOffset(this.loadScrollPosition());
        this.settingsList.addTo(this);
    }

    private String scrollKey() {
        return this.module.getModuleManager().getName() + ":" + this.module.getName();
    }

    private Map<String, Integer> scrollPositions() {
        NbtCompound data = this.meta.getExtraData(SCROLL_POSITIONS);
        return SCROLL_CODEC.parse(NbtOps.INSTANCE, data).result().orElse(Map.of());
    }

    private int loadScrollPosition() {
        return this.scrollPositions().getOrDefault(this.scrollKey(), 0);
    }

    public void saveScrollPosition() {
        if (this.settingsList != null) {
            Map<String, Integer> positions = new HashMap<>(this.scrollPositions());
            positions.put(this.scrollKey(), this.settingsList.getYOffset());
            NbtCompound data = (NbtCompound) SCROLL_CODEC.encodeStart(NbtOps.INSTANCE, positions).getOrThrow();
            this.meta.getExtraDatas().put(SCROLL_POSITIONS, data);
        }
        this.clickGui.setClickGuiMeta(this.meta);
    }

    private final class DetailCanvas extends ExecutableWidget {
        private final class DetailHandler extends AbstractElement {
            @Override
            public void renderCentered0(DrawableWidget element, VDrawContext context, int mouseX, int mouseY,
                    float delta, float alpha, boolean shouldHighlight) {
                ModernUiPalette palette = ModernUiPalette.current();
                ModernUiDraw.shadow(context, panelX, panelY, panelX + panelWidth, panelY + panelHeight,
                        palette.radius(), 156);
                ModernUiDraw.roundRect(context, panelX, panelY, panelX + panelWidth, panelY + panelHeight,
                        palette.radius(), palette.panel());
                ModernUiDraw.roundRect(context, panelX + 1, panelY + 1, panelX + panelWidth - 1,
                        panelY + 48, Math.max(2, palette.radius() - 1), palette.header());
                ModernUiDraw.roundRing(context, panelX, panelY, panelX + panelWidth, panelY + panelHeight,
                        palette.radius(), palette.surface1());
                ModernUiDraw.text(context, clickGui.getModuleName(module), panelX + 14, panelY + 9,
                        panelX + panelWidth - 60, panelY + 28, palette.text(), TextAlign.LEFT, false);
                List<Text> descriptions = clickGui.getModuleDescriptionTooltips(module);
                Text description = descriptions.isEmpty() ? Text.literal("Module settings") : descriptions.get(0);
                ModernUiDraw.text(context, description, panelX + 14, panelY + 32,
                        panelX + panelWidth - 92, panelY + 47, palette.subtext0(), TextAlign.LEFT, false);
                int closeX = panelX + panelWidth - 28;
                int closeY = panelY + 10;
                ModernUiDraw.roundRect(context, closeX, closeY, closeX + 16, closeY + 16, 5,
                        ModernUiDraw.withAlpha(palette.surface0(), mouseX >= closeX && mouseX <= closeX + 16
                                && mouseY >= closeY && mouseY <= closeY + 16 ? 255 : 180));
                ModernUiDraw.text(context, Text.literal("×"), closeX, closeY - 1, closeX + 16,
                        closeY + 17, palette.text(), TextAlign.MIDDLE, true);
                FlagRef enabled = module.getBindFlag();
                if (enabled != null) {
                    int toggleX = panelX + panelWidth - 82;
                    int toggleY = panelY + 34;
                    int toggleColor = enabled.get() ? palette.accent() : palette.surface2();
                    ModernUiDraw.roundRect(context, toggleX, toggleY, toggleX + 54, toggleY + 12, 6, toggleColor);
                    ModernUiDraw.text(context, Text.literal(enabled.get() ? "ON" : "OFF"), toggleX, toggleY - 1,
                            toggleX + 54, toggleY + 13, enabled.get() ? palette.crust() : palette.text(),
                            TextAlign.MIDDLE, false);
                }
            }

            @Override
            public boolean onClick(ExecutableWidget widget, double mouseX, double mouseY, int button) {
                int closeX = panelX + panelWidth - 28;
                if (mouseX >= closeX && mouseX <= closeX + 16
                        && mouseY >= panelY + 10 && mouseY <= panelY + 26) {
                    close();
                    return true;
                }
                FlagRef enabled = module.getBindFlag();
                if (enabled != null && mouseX >= panelX + panelWidth - 84
                        && mouseX <= panelX + panelWidth - 26
                        && mouseY >= panelY + 30 && mouseY <= panelY + 50) {
                    enabled.toggle();
                    return true;
                }
                return false;
            }
        }

        DetailCanvas(int width, int height) {
            super(0, 0, width, height);
            this.setElementHandler(new DetailHandler());
        }
    }
}
