package io.github.scratchix.skyrat.client.core.chat;

import net.minecraft.client.multiplayer.chat.GuiMessage;

import java.util.List;

public interface GuiMessageDuck {

    default List<GuiMessage.Line> skyrat$getLines() {
        throw new UnsupportedOperationException(
                "This method must be implemented by GuiMessageMixin."
        );
    }
}
