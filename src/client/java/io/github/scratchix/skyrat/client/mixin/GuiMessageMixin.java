package io.github.scratchix.skyrat.client.mixin;

import io.github.scratchix.skyrat.client.core.chat.GuiMessageDuck;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@Mixin(GuiMessage.class)
abstract class GuiMessageMixin implements GuiMessageDuck {

    @Unique
    private final List<GuiMessage.Line> skyrat$lines = new ArrayList<>();

    @Override
    public List<GuiMessage.Line> skyrat$getLines() {
        return skyrat$lines;
    }
}
