package io.github.scratchix.skyrat.client.core.chat;

import net.minecraft.ChatFormatting;
import io.github.scratchix.skyrat.client.mixin.ChatComponentAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import io.github.scratchix.skyrat.client.core.chat.GuiMessageDuck;
import java.util.ArrayList;
import java.util.List;

public final class CompactMessage {

    private final boolean divider;

    private GuiMessage lastLine;
    private final List<CompactMessage> dividers = new ArrayList<>();

    private int timesSeen = 0;
    private long lastSeen = System.currentTimeMillis();

    public CompactMessage(Component message) {
        this.divider = isDivider(message);
    }

    public boolean isDivider() {
        return divider;
    }

    public boolean shouldCompact() {
        return timesSeen > 1 && !divider;
    }

    public boolean isOld() {
        return System.currentTimeMillis() - lastSeen >= 60_000L;
    }

    public int getTimesSeen() {
        return timesSeen;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public void increment() {
        timesSeen++;
        lastSeen = System.currentTimeMillis();
    }

    public void setLastLine(GuiMessage message) {
        this.lastLine = message;
    }

    public void addDivider(CompactMessage message) {
        dividers.add(message);
    }

    public void remove() {
        Minecraft client = Minecraft.getInstance();

        if (client.gui == null || client.gui.hud == null) {
            return;
        }

        ChatComponent chat = client.gui.hud.getChat();
        ChatComponentAccessor accessor = (ChatComponentAccessor) chat;

        if (lastLine != null) {
            accessor.skyrat$getAllMessages().remove(lastLine);

            GuiMessageDuck duck = (GuiMessageDuck) (Object) lastLine;

            for (GuiMessage.Line line : duck.skyrat$getLines()) {
                accessor.skyrat$getTrimmedMessages().remove(line);
            }

            duck.skyrat$getLines().clear();
        }

        for (CompactMessage divider : dividers) {
            divider.remove();
        }

        dividers.clear();
    }

    private static boolean isDivider(Component component) {
        String message = ChatFormatting.stripFormatting(
                component.getString()
        );

        if (message == null || message.length() <= 5) {
            return false;
        }

        return message.chars().allMatch(
                character -> character == '-'
                        || character == '='
                        || character == '\u25AC'
        );
    }
}
