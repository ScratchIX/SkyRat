package io.github.scratchix.skyrat.client;

import io.github.scratchix.skyrat.client.core.keybind.KeybindManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import io.github.scratchix.skyrat.client.feature.general.StatsModule;
import io.github.scratchix.skyrat.client.feature.general.StatsSettingsScreen;

import java.util.ArrayList;
import java.util.List;

public class SkyRatScreen extends Screen {

    private static final int BACKGROUND = 0xFF0D0D0F;
    private static final int SIDEBAR = 0xFF111115;
    private static final int PANEL = 0xFF16161B;
    private static final int PANEL_HOVER = 0xFF1B1B22;
    private static final int BORDER = 0xFF292932;
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int TEXT = 0xFFF2F2F5;
    private static final int TEXT_SECONDARY = 0xFF8E8E98;
    private static final int TEXT_MUTED = 0xFF5F5F68;
    private static final int GREEN = 0xFF63D48A;
    private static final int RED = 0xFFE06B75;

    private static final int SIDEBAR_WIDTH = 180;
    private static final int CATEGORY_START_Y = 85;
    private static final int CATEGORY_HEIGHT = 32;
    private static final int CLOSE_SIZE = 24;

    private final String[] categories = {
            "Overview", "General", "Dungeons", "Mining", "Farming",
            "Fishing", "Combat", "QoL", "Settings"
    };

    private final List<ButtonWidget> moduleButtons = new ArrayList<>();
    private final List<ButtonWidget> keybindButtons = new ArrayList<>();
    private final List<ButtonWidget> settingsButtons = new ArrayList<>();

    private Module listeningModule = null;
    private long lastKeybindCheck = 0L;

    private int selectedCategory = 0;

    public SkyRatScreen() {
        this(0);
    }

    public SkyRatScreen(int selectedCategory) {
        super(Text.literal("SkyRat"));

        if (selectedCategory < 0 || selectedCategory >= categories.length) {
            this.selectedCategory = 0;
        } else {
            this.selectedCategory = selectedCategory;
        }
    }

    @Override
    protected void init() {
        super.init();

        ButtonWidget closeButton = ButtonWidget.builder(
                Text.empty(),
                button -> this.close()
        ).dimensions(
                this.width - 38, 19, CLOSE_SIZE, CLOSE_SIZE
        ).build();

        closeButton.setAlpha(0.0F);
        this.addDrawableChild(closeButton);

        for (int i = 0; i < categories.length; i++) {
            final int categoryIndex = i;
            int y = CATEGORY_START_Y + (i * CATEGORY_HEIGHT);

            ButtonWidget categoryButton = ButtonWidget.builder(
                    Text.empty(),
                    button -> selectCategory(categoryIndex)
            ).dimensions(
                    14, y, SIDEBAR_WIDTH - 28, 28
            ).build();

            categoryButton.setAlpha(0.0F);
            this.addDrawableChild(categoryButton);
        }

        rebuildModuleButtons();
    }

    private void selectCategory(int categoryIndex) {
        selectedCategory = categoryIndex;

        for (ButtonWidget button : moduleButtons) {
            this.remove(button);
        }

        moduleButtons.clear();

        for (ButtonWidget button : keybindButtons) {
            this.remove(button);
        }

        for (ButtonWidget button : settingsButtons) {
            this.remove(button);
        }

        settingsButtons.clear();
        keybindButtons.clear();
        listeningModule = null;

        rebuildModuleButtons();
    }

    private void rebuildModuleButtons() {
        if (selectedCategory == 0 || selectedCategory == categories.length - 1) {
            return;
        }

        ModuleCategory category = getSelectedModuleCategory();

        if (category == null) {
            return;
        }

        int contentX = SIDEBAR_WIDTH + 1;
        int panelX = contentX + 28;
        int panelY = 75;
        int panelWidth = this.width - panelX - 28;

        List<Module> modules = ModuleManager.getModules(category);

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);

            int rowY = panelY + 48 + (i * 44);

            ButtonWidget toggleButton = ButtonWidget.builder(
                    Text.empty(),
                    button -> module.toggle()
            ).dimensions(
                    panelX + panelWidth - 82,
                    rowY,
                    64,
                    24
            ).build();

            toggleButton.setAlpha(0.0F);
            moduleButtons.add(toggleButton);
            this.addDrawableChild(toggleButton);

            if (module instanceof StatsModule) {
                ButtonWidget settingsButton = ButtonWidget.builder(
                        Text.empty(),
                        button -> this.client.setScreen(
                                new StatsSettingsScreen(this)
                        )
                ).dimensions(
                        panelX + panelWidth - 112,
                        rowY,
                        24,
                        24
                ).build();

                settingsButton.setAlpha(0.0F);

                settingsButtons.add(settingsButton);
                this.addDrawableChild(settingsButton);
            }

            if (KeybindManager.hasKeybind(module)) {
                ButtonWidget keybindButton = ButtonWidget.builder(
                        Text.empty(),
                        button -> startKeybindListening(module)
                ).dimensions(
                        panelX + panelWidth - 175,
                        rowY,
                        82,
                        24
                ).build();

                keybindButton.setAlpha(0.0F);
                keybindButtons.add(keybindButton);
                this.addDrawableChild(keybindButton);
            }
        }
    }

    private ModuleCategory getSelectedModuleCategory() {
        return switch (selectedCategory) {
            case 1 -> ModuleCategory.GENERAL;
            case 2 -> ModuleCategory.DUNGEONS;
            case 3 -> ModuleCategory.MINING;
            case 4 -> ModuleCategory.FARMING;
            case 5 -> ModuleCategory.FISHING;
            case 6 -> ModuleCategory.COMBAT;
            case 7 -> ModuleCategory.QOL;
            default -> null;
        };
    }

    private void startKeybindListening(Module module) {
        listeningModule = module;
        lastKeybindCheck = System.currentTimeMillis();
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        checkForKeybindInput();

        context.fill(
                0,
                0,
                this.width,
                this.height,
                BACKGROUND
        );

        context.fill(
                0,
                0,
                SIDEBAR_WIDTH,
                this.height,
                SIDEBAR
        );

        context.fill(
                SIDEBAR_WIDTH,
                0,
                SIDEBAR_WIDTH + 1,
                this.height,
                BORDER
        );

        context.drawText(
                this.textRenderer,
                "SkyRat",
                18,
                22,
                PURPLE,
                true
        );

        context.drawText(
                this.textRenderer,
                "SKYBLOCK CLIENT",
                18,
                40,
                TEXT_MUTED,
                false
        );

        for (int i = 0; i < categories.length; i++) {
            int y = CATEGORY_START_Y + (i * CATEGORY_HEIGHT);

            boolean selected = selectedCategory == i;

            boolean hovered =
                    mouseX >= 14
                            && mouseX <= SIDEBAR_WIDTH - 14
                            && mouseY >= y
                            && mouseY <= y + 28;

            if (selected) {
                context.fill(
                        14,
                        y,
                        SIDEBAR_WIDTH - 14,
                        y + 28,
                        PANEL
                );

                context.fill(
                        14,
                        y,
                        17,
                        y + 28,
                        PURPLE
                );
            } else if (hovered) {
                context.fill(
                        14,
                        y,
                        SIDEBAR_WIDTH - 14,
                        y + 28,
                        PANEL_HOVER
                );
            }

            int textColor =
                    selected
                            ? TEXT
                            : hovered
                              ? TEXT_SECONDARY
                              : TEXT_MUTED;

            context.drawText(
                    this.textRenderer,
                    categories[i],
                    28,
                    y + 9,
                    textColor,
                    false
            );
        }

        int contentX = SIDEBAR_WIDTH + 1;

        context.drawText(
                this.textRenderer,
                categories[selectedCategory],
                contentX + 28,
                24,
                TEXT,
                true
        );

        context.drawText(
                this.textRenderer,
                "SkyRat Client",
                contentX + 28,
                43,
                TEXT_MUTED,
                false
        );

        int closeLeft = this.width - 38;
        int closeTop = 19;
        int closeRight = closeLeft + CLOSE_SIZE;
        int closeBottom = closeTop + CLOSE_SIZE;

        boolean closeHovered =
                mouseX >= closeLeft
                        && mouseX <= closeRight
                        && mouseY >= closeTop
                        && mouseY <= closeBottom;

        if (closeHovered) {
            context.fill(
                    closeLeft,
                    closeTop,
                    closeRight,
                    closeBottom,
                    PANEL_HOVER
            );
        }

        int xColor =
                closeHovered
                        ? TEXT
                        : TEXT_SECONDARY;

        context.fill(
                closeLeft + 7,
                closeTop + 6,
                closeLeft + 9,
                closeTop + 8,
                xColor
        );

        context.fill(
                closeLeft + 9,
                closeTop + 8,
                closeLeft + 11,
                closeTop + 10,
                xColor
        );

        context.fill(
                closeLeft + 11,
                closeTop + 10,
                closeLeft + 13,
                closeTop + 12,
                xColor
        );

        context.fill(
                closeLeft + 13,
                closeTop + 12,
                closeLeft + 15,
                closeTop + 14,
                xColor
        );

        context.fill(
                closeLeft + 15,
                closeTop + 14,
                closeLeft + 17,
                closeTop + 16,
                xColor
        );

        context.fill(
                closeLeft + 15,
                closeTop + 6,
                closeLeft + 17,
                closeTop + 8,
                xColor
        );

        context.fill(
                closeLeft + 13,
                closeTop + 8,
                closeLeft + 15,
                closeTop + 10,
                xColor
        );

        context.fill(
                closeLeft + 11,
                closeTop + 10,
                closeLeft + 13,
                closeTop + 12,
                xColor
        );

        context.fill(
                closeLeft + 9,
                closeTop + 12,
                closeLeft + 11,
                closeTop + 14,
                xColor
        );

        context.fill(
                closeLeft + 7,
                closeTop + 14,
                closeLeft + 9,
                closeTop + 16,
                xColor
        );

        drawCategoryContent(
                context,
                contentX,
                mouseX,
                mouseY
        );
    }

    private void drawCategoryContent(
            DrawContext context,
            int contentX,
            int mouseX,
            int mouseY
    ) {
        int panelX = contentX + 28;
        int panelY = 75;
        int panelWidth = this.width - panelX - 28;

        if (selectedCategory == 0) {
            drawPanel(
                    context,
                    panelX,
                    panelY,
                    panelWidth,
                    100
            );

            context.drawText(
                    this.textRenderer,
                    "Welcome to SkyRat",
                    panelX + 18,
                    panelY + 18,
                    TEXT,
                    true
            );

            context.drawText(
                    this.textRenderer,
                    "Your all-in-one Hypixel SkyBlock client.",
                    panelX + 18,
                    panelY + 40,
                    TEXT_SECONDARY,
                    false
            );

            context.drawText(
                    this.textRenderer,
                    "Modules and features will appear here.",
                    panelX + 18,
                    panelY + 58,
                    TEXT_MUTED,
                    false
            );

            return;
        }

        ModuleCategory category = getSelectedModuleCategory();

        if (category == null) {
            drawPanel(
                    context,
                    panelX,
                    panelY,
                    panelWidth,
                    100
            );

            context.drawText(
                    this.textRenderer,
                    "Work In Progress",
                    panelX + 18,
                    panelY + 18,
                    TEXT,
                    true
            );

            context.drawText(
                    this.textRenderer,
                    "Features for this category will be added here.",
                    panelX + 18,
                    panelY + 40,
                    TEXT_SECONDARY,
                    false
            );

            context.drawText(
                    this.textRenderer,
                    "Category: " + categories[selectedCategory],
                    panelX + 18,
                    panelY + 61,
                    TEXT_MUTED,
                    false
            );

            return;
        }

        List<Module> modules =
                ModuleManager.getModules(category);

        int panelHeight =
                Math.max(
                        72,
                        48 + (modules.size() * 44)
                );

        drawPanel(
                context,
                panelX,
                panelY,
                panelWidth,
                panelHeight
        );

        context.drawText(
                this.textRenderer,
                modules.isEmpty()
                        ? "No features yet"
                        : "Features",
                panelX + 18,
                panelY + 18,
                TEXT,
                true
        );

        if (modules.isEmpty()) {
            context.drawText(
                    this.textRenderer,
                    "Features for this category will be added here.",
                    panelX + 18,
                    panelY + 40,
                    TEXT_MUTED,
                    false
            );

            return;
        }

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);

            int rowY =
                    panelY + 48 + (i * 44);

            boolean hovered =
                    mouseX >= panelX + 12
                            && mouseX <= panelX + panelWidth - 12
                            && mouseY >= rowY - 4
                            && mouseY <= rowY + 32;

            if (hovered) {
                context.fill(
                        panelX + 12,
                        rowY - 4,
                        panelX + panelWidth - 12,
                        rowY + 32,
                        PANEL_HOVER
                );
            }

            context.drawText(
                    this.textRenderer,
                    module.getName(),
                    panelX + 22,
                    rowY + 4,
                    TEXT,
                    false
            );

            int statusColor =
                    module.isEnabled()
                            ? GREEN
                            : RED;

            String status =
                    module.isEnabled()
                            ? "ON"
                            : "OFF";

            if (KeybindManager.hasKeybind(module)) {
                String keyName =
                        getKeyName(
                                KeybindManager.getKeyCode(
                                        KeybindManager.getModuleKeyId(
                                                module.getName()
                                        )
                                )
                        );

                context.drawText(
                        this.textRenderer,
                        keyName,
                        panelX + panelWidth - 153,
                        rowY + 4,
                        TEXT_SECONDARY,
                        false
                );
            }

            context.drawText(
                    this.textRenderer,
                    status,
                    panelX + panelWidth - 58,
                    rowY + 4,
                    statusColor,
                    true
            );

            if (module instanceof StatsModule) {
                int gearX =
                        panelX + panelWidth - 105;

                int gearY =
                        rowY + 7;

                context.drawText(
                        this.textRenderer,
                        "⚙",
                        gearX,
                        gearY,
                        TEXT_SECONDARY,
                        false
                );
            }
        }

        if (listeningModule != null) {
            drawKeybindListeningOverlay(context);
        }
    }

    private String getKeyName(int keyCode) {
        if (keyCode == GLFW.GLFW_KEY_UNKNOWN) {
            return "NONE";
        }

        String name =
                GLFW.glfwGetKeyName(
                        keyCode,
                        GLFW.glfwGetKeyScancode(keyCode)
                );

        if (name != null && !name.isBlank()) {
            return name.toUpperCase();
        }

        return switch (keyCode) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "L-SHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "R-SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "L-CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "R-CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "L-ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "R-ALT";
            default -> "KEY";
        };
    }

    private void drawKeybindListeningOverlay(
            DrawContext context
    ) {
        context.fill(
                0,
                0,
                this.width,
                this.height,
                0xAA000000
        );

        int boxWidth = 280;
        int boxHeight = 90;
        int boxX = (this.width - boxWidth) / 2;
        int boxY = (this.height - boxHeight) / 2;

        drawPanel(
                context,
                boxX,
                boxY,
                boxWidth,
                boxHeight
        );

        context.drawText(
                this.textRenderer,
                "Set Keybind",
                boxX + 18,
                boxY + 18,
                TEXT,
                true
        );

        context.drawText(
                this.textRenderer,
                listeningModule.getName(),
                boxX + 18,
                boxY + 38,
                TEXT_SECONDARY,
                false
        );

        context.drawText(
                this.textRenderer,
                "Press a key • Backspace = NONE • Esc = Cancel",
                boxX + 18,
                boxY + 58,
                TEXT_MUTED,
                false
        );
    }

    private void checkForKeybindInput() {
        if (listeningModule == null) {
            return;
        }

        if (System.currentTimeMillis() - lastKeybindCheck < 150) {
            return;
        }

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.getWindow() == null) {
            return;
        }

        long window =
                client.getWindow().getHandle();

        if (GLFW.glfwGetKey(
                window,
                GLFW.GLFW_KEY_ESCAPE
        ) == GLFW.GLFW_PRESS) {
            listeningModule = null;
            return;
        }

        if (GLFW.glfwGetKey(
                window,
                GLFW.GLFW_KEY_BACKSPACE
        ) == GLFW.GLFW_PRESS) {
            KeybindManager.bind(
                    KeybindManager.getModuleKeyId(
                            listeningModule.getName()
                    ),
                    GLFW.GLFW_KEY_UNKNOWN
            );

            listeningModule = null;
            return;
        }

        for (
                int key = GLFW.GLFW_KEY_SPACE;
                key <= GLFW.GLFW_KEY_LAST;
                key++
        ) {
            if (
                    key == GLFW.GLFW_KEY_ESCAPE
                            || key == GLFW.GLFW_KEY_BACKSPACE
            ) {
                continue;
            }

            if (GLFW.glfwGetKey(
                    window,
                    key
            ) == GLFW.GLFW_PRESS) {
                KeybindManager.bind(
                        KeybindManager.getModuleKeyId(
                                listeningModule.getName()
                        ),
                        key
                );

                listeningModule = null;
                return;
            }
        }
    }

    private void drawPanel(
            DrawContext context,
            int x,
            int y,
            int width,
            int height
    ) {
        context.fill(
                x,
                y,
                x + width,
                y + height,
                PANEL
        );

        context.fill(
                x,
                y,
                x + width,
                y + 1,
                BORDER
        );

        context.fill(
                x,
                y + height - 1,
                x + width,
                y + height,
                BORDER
        );

        context.fill(
                x,
                y,
                x + 1,
                y + height,
                BORDER
        );

        context.fill(
                x + width - 1,
                y,
                x + width,
                y + height,
                BORDER
        );
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}