package io.github.scratchix.skyrat.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class guiScreen extends Screen {

    public guiScreen() {
        super(Text.literal("SkyRat"));
    }

    @Override
    protected void init() {
        // Close button (top-right)
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("X").formatted(Formatting.RED), b -> this.close())
                        .dimensions(this.width - 25, 5, 20, 20)
                        .position(220, 140)
                        .build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Test").formatted(Formatting.RED), b -> this.close())
                        .dimensions(this.width - 25, 5, 35, 20)
                        .position(150, 120)
                        .build()
        );

    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {

        // Center gray box
        int w = (int)(width * 0.7);
        int h = (int)(height * 0.7);
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        context.fill(x, y, x + w, y + h, 0xFF2B2828);


        super.render(context, mouseX, mouseY, delta);
    }


    @Override
    public boolean shouldPause() {
        return false;
    }
}