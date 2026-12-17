package io.github.scratchix.skyrat.client.feature.general;

import io.github.scratchix.skyrat.client.core.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class StatsWidget implements Widget {

    private final StatsStat stat;

    public StatsWidget(StatsStat stat) {
        this.stat = stat;
    }

    @Override
    public String getId() {
        return "stats." + stat.name().toLowerCase();
    }

    @Override
    public int getDefaultX() {
        Minecraft client = Minecraft.getInstance();

        if (client.getWindow() == null) {
            return 400;
        }

        return client.getWindow().getGuiScaledWidth() / 2 - 50;
    }

    @Override
    public int getDefaultY() {
        Minecraft client = Minecraft.getInstance();

        if (client.getWindow() == null) {
            return 300;
        }

        return client.getWindow().getGuiScaledHeight() / 2;
    }

    @Override
    public int getWidth() {
        return 110;
    }

    @Override
    public int getHeight() {
        return 22;
    }

    @Override
    public boolean isEnabled() {
        StatsModule module = StatsModule.getInstance();

        return module != null
                && module.isEnabled()
                && StatsManager.isEnabled(stat);
    }

    @Override
    public boolean isVisible() {
        return isEnabled();
    }

    @Override
    public void render(
            GuiGraphicsExtractor extractor,
            int x,
            int y
    ) {
        Minecraft client = Minecraft.getInstance();

        int background = 0xCC101014;
        int border = 0xFF292932;
        int accent = 0xFF9B5CFF;
        int text = 0xFFF2F2F5;
        int secondary = 0xFF8E8E98;

        extractor.fill(
                x,
                y,
                x + getWidth(),
                y + getHeight(),
                background
        );

        extractor.fill(
                x,
                y,
                x + 2,
                y + getHeight(),
                accent
        );

        extractor.fill(
                x + 2,
                y,
                x + getWidth(),
                y + 1,
                border
        );

        extractor.text(
                client.font,
                stat.getIcon(),
                x + 8,
                y + 7,
                accent,
                false
        );

        extractor.text(
                client.font,
                stat.getDisplayName(),
                x + 24,
                y + 4,
                text,
                false
        );

        String value = StatsManager.getValue(stat);

        int valueWidth = client.font.width(value);

        extractor.text(
                client.font,
                value,
                x + getWidth() - valueWidth - 8,
                y + 4,
                secondary,
                false
        );
    }
}
