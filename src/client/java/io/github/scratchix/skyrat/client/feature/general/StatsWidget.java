package io.github.scratchix.skyrat.client.feature.general;

import io.github.scratchix.skyrat.client.core.widget.Widget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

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
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getWindow() == null) {
            return 400;
        }

        return client.getWindow().getScaledWidth() / 2 - 50;
    }

    @Override
    public int getDefaultY() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getWindow() == null) {
            return 300;
        }

        return client.getWindow().getScaledHeight() / 2;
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
    public boolean isVisible() {
        StatsModule module =
                StatsModule.getInstance();

        return module != null
                && module.isEnabled()
                && StatsManager.isEnabled(stat);
    }

    @Override
    public void render(
            DrawContext context,
            RenderTickCounter tickCounter,
            int x,
            int y
    ) {
        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.textRenderer == null) {
            return;
        }

        int background = 0xCC101014;
        int border = 0xFF292932;
        int accent = 0xFF9B5CFF;
        int text = 0xFFF2F2F5;
        int secondary = 0xFF8E8E98;

        context.fill(
                x,
                y,
                x + getWidth(),
                y + getHeight(),
                background
        );

        context.fill(
                x,
                y,
                x + 2,
                y + getHeight(),
                accent
        );

        context.fill(
                x + 2,
                y,
                x + getWidth(),
                y + 1,
                border
        );

        context.drawText(
                client.textRenderer,
                stat.getIcon(),
                x + 8,
                y + 7,
                accent,
                false
        );

        context.drawText(
                client.textRenderer,
                stat.getDisplayName(),
                x + 24,
                y + 4,
                text,
                false
        );

        String value =
                StatsManager.getValue(stat);

        int valueWidth =
                client.textRenderer.getWidth(value);

        context.drawText(
                client.textRenderer,
                value,
                x + getWidth() - valueWidth - 8,
                y + 4,
                secondary,
                false
        );
    }
}