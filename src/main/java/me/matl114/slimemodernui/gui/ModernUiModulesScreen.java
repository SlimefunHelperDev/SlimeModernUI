package me.matl114.slimemodernui.gui;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import me.matl114.accessors.gui.ScreenAccess;
import me.matl114.gui.GenericScreen;
import me.matl114.gui.basic.AbstractElement;
import me.matl114.gui.basic.ButtonAction;
import me.matl114.gui.basic.ContentDelegateWidget;
import me.matl114.gui.basic.DrawableWidget;
import me.matl114.gui.basic.ExecutableWidget;
import me.matl114.gui.basic.InputHandler;
import me.matl114.gui.basic.TextAlign;
import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.api.ModuleGroup;
import me.matl114.hacks.modules.HackModules;
import me.matl114.hacks.modules.task.ClickGui;
import me.matl114.managers.config.FlagRef;
import me.matl114.slimemodernui.modules.ModernUiModule;
import me.matl114.utils.ChatUtils;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModernUiModulesScreen extends GenericScreen {
    private static final Identifier WINDOW_POSITIONS = Identifier.of(ModernUiModule.STYLE_ID.getNamespace(), "window_positions");
    private static final Codec<WindowPosition> POSITION_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.INT.fieldOf("x").forGetter(WindowPosition::x),
                    Codec.INT.fieldOf("y").forGetter(WindowPosition::y))
            .apply(instance, WindowPosition::new));
    private static final Codec<Map<String, WindowPosition>> POSITIONS_CODEC =
            Codec.unboundedMap(Codec.STRING, POSITION_CODEC);
    private static final Identifier LIST_SCROLL_POSITIONS = Identifier.of(ModernUiModule.STYLE_ID.getNamespace(), "category_scroll_positions");
    private static final Codec<Map<String, Integer>> SCROLL_CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT);
    private static final int HEADER_HEIGHT = 22;
    private static final int ROW_HEIGHT = 15;
    private static final int TOP_BAR_HEIGHT = 30;

    private final ClickGui clickGui;
    private final ClickGui.ClickGuiMetaData meta;
    private final ModernUiModule theme;
    private final List<CategoryWindow> windows = new ArrayList<>();
    private CategoryWindow draggingWindow;
    private CategoryWindow draggingScrollbar;
    private double scrollbarGrabY;
    private boolean movedWindow;
    private String selectedExtra;
    private ContentDelegateWidget<DrawableWidget> extraContent;
    private double lastDragX;
    private double lastDragY;

    public ModernUiModulesScreen(ClickGui clickGui, ClickGui.ClickGuiMetaData meta) {
        super(Text.literal("ModernUI"), 0, 0);
        this.clickGui = clickGui;
        this.meta = meta;
        this.theme = ModernUiModule.INSTANCE;
    }

    @Override
    protected void init0() {
        super.init0();
        this.x = 0;
        this.y = 0;
    }

    @Override
    protected void refreshWidgets() {
        this.windows.clear();
        Map<String, WindowPosition> storedPositions = POSITIONS_CODEC.parse(NbtOps.INSTANCE,
                this.meta.getExtraData(WINDOW_POSITIONS)).result().orElse(Map.of());
        Map<String, Integer> storedScroll = SCROLL_CODEC.parse(NbtOps.INSTANCE,
                this.meta.getExtraData(LIST_SCROLL_POSITIONS)).result().orElse(Map.of());
        int windowWidth = this.theme == null ? 115 : this.theme.windowWidth.get();
        int gap = this.theme == null ? 12 : this.theme.windowGap.get();
        int configuredHeight = this.theme == null ? 220 : this.theme.windowMaxHeight.get();
        int maxWindowHeight = Math.max(HEADER_HEIGHT + ROW_HEIGHT,
                Math.min(configuredHeight, this.getHeight() - TOP_BAR_HEIGHT - gap * 2));
        int nextX = gap;
        int nextY = TOP_BAR_HEIGHT;
        int rowHeight = 0;

        for (String groupId : this.clickGui.getModules()) {
            ModuleGroup group = HackModules.getModuleGroup(groupId);
            if (group == null) continue;

            List<BaseModule> modules = this.clickGui.getShowModuleList(group).toList();
            if (modules.isEmpty()) continue;

            int visibleRowCount = Math.max(1, Math.min(modules.size(), (maxWindowHeight - HEADER_HEIGHT) / ROW_HEIGHT));
            int height = HEADER_HEIGHT + visibleRowCount * ROW_HEIGHT;
            if (nextX + windowWidth > this.getWidth() - gap && nextX > gap) {
                nextX = gap;
                nextY += rowHeight + gap;
                rowHeight = 0;
            }

            WindowPosition position = storedPositions.get(groupId);
            int x = clamp(position == null ? nextX : position.x(), 0, Math.max(0, this.getWidth() - windowWidth));
            int y = clamp(position == null ? nextY : position.y(), TOP_BAR_HEIGHT,
                    Math.max(TOP_BAR_HEIGHT, this.getHeight() - HEADER_HEIGHT));
            CategoryWindow window = new CategoryWindow(groupId, group.getName(), modules, x, y, windowWidth, height);
            window.scroll = storedScroll.getOrDefault(groupId, 0);
            this.windows.add(window);
            nextX = x + windowWidth + gap;
            rowHeight = Math.max(rowHeight, HEADER_HEIGHT);
        }

        new CanvasWidget(this.getWidth(), this.getHeight()).addTo(this);
        this.extraContent = new ContentDelegateWidget<DrawableWidget>(0, TOP_BAR_HEIGHT, this.getWidth(), this.getHeight() - TOP_BAR_HEIGHT)
                .setContentDelegate(this.selectedExtra == null ? null : this.clickGui.getExtraSelections(this.meta)
                        .get(this.selectedExtra).apply(this.getWidth(), this.getHeight() - TOP_BAR_HEIGHT))
                .addTo(this);
    }

    public void saveWindowPositions() {
        Map<String, Integer> scrollPositions = new HashMap<>();
        Map<String, WindowPosition> positions = new HashMap<>();
        for (CategoryWindow window : this.windows) {
            positions.put(window.id, new WindowPosition(window.x, window.y));
            scrollPositions.put(window.id, window.scroll);
        }
        NbtCompound positionData = (NbtCompound) POSITIONS_CODEC.encodeStart(NbtOps.INSTANCE, positions).getOrThrow();
        this.meta.getExtraDatas().put(WINDOW_POSITIONS, positionData);
        NbtCompound scrollData = (NbtCompound) SCROLL_CODEC.encodeStart(NbtOps.INSTANCE, scrollPositions).getOrThrow();
        this.meta.getExtraDatas().put(LIST_SCROLL_POSITIONS, scrollData);
        this.clickGui.setClickGuiMeta(this.meta);
    }

    private void openModule(BaseModule module) {
        this.saveWindowPositions();
        ModernUiModuleScreen screen = new ModernUiModuleScreen(this.clickGui, this.meta, module);
        ScreenAccess.of(screen).addCloseFuture(screen::saveScrollPosition);
        ScreenAccess.of(screen).openFromCurrent();
    }

    private CategoryWindow windowAt(double mouseX, double mouseY) {
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            CategoryWindow window = this.windows.get(i);
            if (mouseX >= window.x && mouseX < window.x + window.width
                    && mouseY >= window.y && mouseY < window.y + (this.meta.isSubGroupExpanded(window.id) ? window.height : HEADER_HEIGHT)) {
                return window;
            }
        }
        return null;
    }

    private void bringToFront(CategoryWindow window) {
        if (this.windows.remove(window)) this.windows.add(window);
    }

    private int maxScroll(CategoryWindow window) {
        return Math.max(0, window.modules.size() - (window.height - HEADER_HEIGHT) / ROW_HEIGHT);
    }

    private boolean overScrollbar(CategoryWindow window, double mouseX, double mouseY) {
        return this.meta.isSubGroupExpanded(window.id) && this.maxScroll(window) > 0
                && mouseX >= window.x + window.width - 9 && mouseX < window.x + window.width
                && mouseY >= window.y + HEADER_HEIGHT && mouseY < window.y + window.height;
    }

    private void scrollTo(CategoryWindow window, double mouseY, double grabY) {
        int trackHeight = window.height - HEADER_HEIGHT;
        int visibleRows = trackHeight / ROW_HEIGHT;
        int thumbHeight = Math.max(18, trackHeight * visibleRows / window.modules.size());
        int travel = Math.max(1, trackHeight - thumbHeight);
        int thumbTop = (int) Math.round(mouseY - grabY - window.y - HEADER_HEIGHT);
        window.scroll = clamp((int) Math.round((double) thumbTop * this.maxScroll(window) / travel),
                0, this.maxScroll(window));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private final class CanvasWidget extends ExecutableWidget {
        private final class CanvasHandler extends AbstractElement {
            @Override
            public void renderCentered0(
                    DrawableWidget element,
                    VDrawContext context,
                    int mouseX,
                    int mouseY,
                    float delta,
                    float alpha,
                    boolean shouldHighlight) {
                ModernUiPalette palette = ModernUiPalette.current();
                ModernUiDraw.roundRect(
                        context, 0, 0, element.getTextureWidth(), TOP_BAR_HEIGHT, 0, palette.mantle());
                ModernUiDraw.text(
                        context,
                        Text.literal("ModernUI").withColor(palette.accent() & 0xFFFFFF),
                        10,
                        7,
                        75,
                        23,
                        palette.text(),
                        TextAlign.LEFT,
                        false);
                ModernUiDraw.text(
                        context,
                        Text.literal("ESC  ·  Close"),
                        element.getTextureWidth() - 82,
                        8,
                        element.getTextureWidth() - 12,
                        22,
                        palette.subtext0(),
                        TextAlign.RIGHT,
                        false);

                int buttonX = 78;
                Map<String, BiFunction<Integer, Integer, DrawableWidget>> selections = clickGui.getExtraSelections(meta);
                int buttonWidth = Math.min(100, Math.max(1, (element.getTextureWidth() - 172) / Math.max(1, selections.size() + 1)));
                context.fill(buttonX, 4, buttonX + buttonWidth, 5, palette.surface2());
                context.fill(buttonX, 25, buttonX + buttonWidth, 26, palette.surface2());
                context.fill(buttonX, 4, buttonX + 1, 26, palette.surface2());
                context.fill(buttonX + buttonWidth - 1, 4, buttonX + buttonWidth, 26, palette.surface2());
                ModernUiDraw.text(context,
                        Text.translatableWithFallback("widget.click-gui.selection.Module", "Module"),
                        buttonX, 7, buttonX + buttonWidth, 23,
                        palette.text(), TextAlign.MIDDLE, false);
                buttonX += buttonWidth;
                for (String selection : selections.keySet()) {
                    context.fill(buttonX, 4, buttonX + buttonWidth, 5, palette.surface2());
                    context.fill(buttonX, 25, buttonX + buttonWidth, 26, palette.surface2());
                    context.fill(buttonX, 4, buttonX + 1, 26, palette.surface2());
                    context.fill(buttonX + buttonWidth - 1, 4, buttonX + buttonWidth, 26, palette.surface2());
                    ModernUiDraw.text(context,
                            Text.translatableWithFallback("widget.click-gui.selection." + selection, selection),
                            buttonX, 7, buttonX + buttonWidth, 23,
                            palette.text(), TextAlign.MIDDLE, false);
                    buttonX += buttonWidth;
                }
                if (selectedExtra == null) {
                    for (CategoryWindow window : windows) this.drawWindow(context, window, mouseX, mouseY, palette);
                }
            }

            private void drawWindow(
                    VDrawContext context, CategoryWindow window, int mouseX, int mouseY, ModernUiPalette palette) {
                int radius = palette.radius();
                int x = window.x;
                int y = window.y;
                int displayHeight = meta.isSubGroupExpanded(window.id) ? window.height : HEADER_HEIGHT;
                ModernUiDraw.shadow(context, x, y, x + window.width, y + displayHeight, radius, 120);
                ModernUiDraw.roundRect(
                        context, x, y, x + window.width, y + displayHeight, radius, palette.panel());
                ModernUiDraw.roundRect(
                        context, x + 1, y + 1, x + window.width - 1, y + HEADER_HEIGHT + 2,
                        Math.max(2, radius - 1), ModernUiDraw.withAlpha(palette.header(), palette.panelAlpha()));
                ModernUiDraw.roundRing(
                        context, x, y, x + window.width, y + displayHeight, radius, palette.surface1());
                ModernUiDraw.roundRect(
                        context, x + 6, y + 9, x + 10, y + 13, 2, palette.accent());
                Text countText = Text.literal(Integer.toString(window.modules.size()));
                int countRight = x + window.width - 4;
                int countLeft = countRight - context.getTextDrawer().getWidth(countText.asOrderedText());
                ModernUiDraw.text(
                        context,
                        Text.literal(window.title),
                        x + 14,
                        y + 4,
                        countLeft - 2,
                        y + 18,
                        palette.text(),
                        TextAlign.LEFT,
                        true);
                ModernUiDraw.text(
                        context,
                        countText,
                        countLeft,
                        y + 4,
                        countRight,
                        y + 18,
                        palette.subtext0(),
                        TextAlign.RIGHT,
                        false);

                if (!meta.isSubGroupExpanded(window.id)) return;
                int visibleRows = Math.max(0, (window.height - HEADER_HEIGHT) / ROW_HEIGHT);
                int maxScroll = Math.max(0, window.modules.size() - visibleRows);
                window.scroll = clamp(window.scroll, 0, maxScroll);
                for (int row = 0; row < visibleRows; row++) {
                    int moduleIndex = window.scroll + row;
                    if (moduleIndex >= window.modules.size()) break;
                    BaseModule module = window.modules.get(moduleIndex);
                    int rowY = y + HEADER_HEIGHT + row * ROW_HEIGHT;
                    boolean hovered = mouseX >= x + 4 && mouseX < x + window.width - (maxScroll > 0 ? 9 : 4)
                            && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
                    if (hovered) {
                        ModernUiDraw.roundRect(
                                context, x + 5, rowY, x + window.width - (maxScroll > 0 ? 9 : 5), rowY + ROW_HEIGHT,
                                5, ModernUiDraw.withAlpha(palette.surface0(), 230));
                    }

                    FlagRef enabled = module.getBindFlag();
                    boolean active = enabled != null && enabled.get();
                    int marker = active ? palette.accent() : palette.surface2();
                    ModernUiDraw.roundRect(context, x + 4, rowY + 6, x + 10, rowY + 12, 3, marker);
                    Text moduleName = thisModuleName(module);
                    ModernUiDraw.text(
                            context,
                            moduleName,
                            x + 14,
                            rowY,
                            x + window.width - (maxScroll > 0 ? 9 : 4),
                            rowY + ROW_HEIGHT,
                            active ? palette.text() : palette.subtext1(),
                            TextAlign.LEFT,
                            hovered);
                }
                if (maxScroll > 0) {
                    int trackY = y + HEADER_HEIGHT;
                    int trackHeight = window.height - HEADER_HEIGHT;
                    int thumbHeight = Math.max(18, trackHeight * visibleRows / window.modules.size());
                    int thumbTravel = Math.max(0, trackHeight - thumbHeight);
                    int thumbY = trackY + (maxScroll == 0 ? 0 : thumbTravel * window.scroll / maxScroll);
                    ModernUiDraw.roundRect(
                            context,
                            x + window.width - 5,
                            thumbY,
                            x + window.width - 3,
                            thumbY + thumbHeight,
                            1,
                            palette.overlay0());
                }
            }

            private Text thisModuleName(BaseModule module) {
                return clickGui.getModuleName(module);
            }

            @Override
            public boolean onAction(
                    ExecutableWidget widget, double mouseX, double mouseY, int button, InputHandler.Type type) {
                if (type == InputHandler.Type.MOUSE_START_DRAG) {
                    if (selectedExtra != null) return false;
                    CategoryWindow hit = windowAt(mouseX, mouseY);
                    if (hit != null && overScrollbar(hit, mouseX, mouseY)) {
                        draggingScrollbar = hit;
                        int trackHeight = hit.height - HEADER_HEIGHT;
                        int visibleRows = trackHeight / ROW_HEIGHT;
                        int thumbHeight = Math.max(18, trackHeight * visibleRows / hit.modules.size());
                        int travel = Math.max(0, trackHeight - thumbHeight);
                        int thumbY = hit.y + HEADER_HEIGHT + travel * hit.scroll / maxScroll(hit);
                        scrollbarGrabY = mouseY >= thumbY && mouseY < thumbY + thumbHeight
                                ? mouseY - thumbY : thumbHeight / 2.0;
                        scrollTo(hit, mouseY, scrollbarGrabY);
                        return true;
                    }
                    if (hit != null && mouseY < hit.y + HEADER_HEIGHT) {
                        draggingWindow = hit;
                        movedWindow = false;
                        lastDragX = mouseX;
                        lastDragY = mouseY;
                        bringToFront(hit);
                        return true;
                    }
                    return false;
                }
                if (type == InputHandler.Type.MOUSE_DRAG && draggingWindow != null) {
                    CategoryWindow current = draggingWindow;
                    int oldX = current.x;
                    int oldY = current.y;
                    current.x = clamp(
                            current.x + (int) Math.round(mouseX - lastDragX),
                            0,
                            Math.max(0, width() - current.width));
                    current.y = clamp(
                            current.y + (int) Math.round(mouseY - lastDragY),
                            TOP_BAR_HEIGHT,
                            Math.max(TOP_BAR_HEIGHT, widget.height() - HEADER_HEIGHT));
                    movedWindow |= current.x != oldX || current.y != oldY;
                    lastDragX = mouseX;
                    lastDragY = mouseY;
                    return true;
                }
                if (type == InputHandler.Type.MOUSE_DRAG && draggingScrollbar != null) {
                    scrollTo(draggingScrollbar, mouseY, scrollbarGrabY);
                    return true;
                }
                if (type == InputHandler.Type.MOUSE_RELEASE) {
                    if (draggingScrollbar != null) {
                        draggingScrollbar = null;
                        saveWindowPositions();
                        return true;
                    }
                    if (draggingWindow != null && button == 0) {
                        if (!movedWindow && windowAt(mouseX, mouseY) == draggingWindow
                                && mouseY < draggingWindow.y + HEADER_HEIGHT) {
                            meta.setSubGroupExpanded(draggingWindow.id,
                                    !meta.isSubGroupExpanded(draggingWindow.id));
                        }
                        draggingWindow = null;
                        movedWindow = false;
                        return true;
                    }
                    draggingWindow = null;
                    return false;
                }
                return super.onAction(widget, mouseX, mouseY, button, type);
            }

            @Override
            public boolean onClick(ExecutableWidget widget, double mouseX, double mouseY, int button) {
                if (mouseY < TOP_BAR_HEIGHT && mouseX >= 78 && mouseX < widget.width() - 94) {
                    int buttonX = 78;
                    Map<String, BiFunction<Integer, Integer, DrawableWidget>> selections = clickGui.getExtraSelections(meta);
                    int buttonWidth = Math.min(100, Math.max(1, (widget.width() - 172) / Math.max(1, selections.size() + 1)));
                    if (mouseX < buttonX + buttonWidth) {
                        saveWindowPositions();
                        selectedExtra = null;
                        extraContent.setContentDelegate(null);
                        return true;
                    }
                    buttonX += buttonWidth;
                    for (Map.Entry<String, BiFunction<Integer, Integer, DrawableWidget>> entry : selections.entrySet()) {
                        if (mouseX >= buttonX && mouseX < buttonX + buttonWidth) {
                            saveWindowPositions();
                            selectedExtra = entry.getKey();
                            extraContent.setContentDelegate(entry.getValue().apply(widget.width(), widget.height() - TOP_BAR_HEIGHT));
                            return true;
                        }
                        buttonX += buttonWidth;
                    }
                }
                if (mouseY < TOP_BAR_HEIGHT && mouseX > widget.width() - 94) {
                    close();
                    return true;
                }
                if (selectedExtra != null) return false;
                CategoryWindow window = windowAt(mouseX, mouseY);
                if (window == null) return false;
                bringToFront(window);
                if (overScrollbar(window, mouseX, mouseY)) {
                    scrollTo(window, mouseY, (double) Math.max(18,
                            (window.height - HEADER_HEIGHT) * ((window.height - HEADER_HEIGHT) / ROW_HEIGHT)
                                    / window.modules.size()) / 2.0);
                    return true;
                }
                if (mouseY < window.y + HEADER_HEIGHT) {
                    return true;
                }

                int row = (int) ((mouseY - window.y - HEADER_HEIGHT) / ROW_HEIGHT) + window.scroll;
                if (row < 0 || row >= window.modules.size()) return true;
                BaseModule module = window.modules.get(row);
                if (button == 1) {
                    openModule(module);
                    return true;
                }
                if (button == 0) {
                    FlagRef enabled = module.getBindFlag();
                    if (enabled != null) enabled.toggle();
                    return true;
                }
                return true;
            }

            @Override
            public boolean onScroll(
                    ExecutableWidget widget,
                    double mouseX,
                    double mouseY,
                    double horizontalAmount,
                    double verticalAmount) {
                CategoryWindow window = windowAt(mouseX, mouseY);
                if (window == null || mouseY < window.y + HEADER_HEIGHT) return false;
                int visibleRows = Math.max(0, (window.height - HEADER_HEIGHT) / ROW_HEIGHT);
                int maxScroll = Math.max(0, window.modules.size() - visibleRows);
                window.scroll = clamp(window.scroll - (int) Math.signum(verticalAmount), 0, maxScroll);
                saveWindowPositions();
                return true;
            }
        }

        CanvasWidget(int width, int height) {
            super(0, 0, width, height);
            this.setElementHandler(new CanvasHandler());
        }
    }

    private record WindowPosition(int x, int y) {}

    private static final class CategoryWindow {
        private final String id;
        private final String title;
        private final List<BaseModule> modules;
        private int x;
        private int y;
        private final int width;
        private final int height;
        private int scroll;

        private CategoryWindow(String id, String title, List<BaseModule> modules, int x, int y, int width, int height) {
            this.id = id;
            this.title = title;
            this.modules = modules;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }


}
