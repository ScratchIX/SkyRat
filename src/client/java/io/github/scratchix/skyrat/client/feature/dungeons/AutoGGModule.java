package io.github.scratchix.skyrat.client.feature.dungeons;

import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockChatData;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockChatParser;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;

public final class AutoGGModule extends Module {

    private static final long DETECTION_TIMEOUT_MS = 15_000L;

    private enum CompletionState {
        WAITING_FOR_DUNGEON,
        WAITING_FOR_SCORE,
        WAITING_FOR_BOSS,
        COMPLETED
    }

    private CompletionState state = CompletionState.WAITING_FOR_DUNGEON;
    private long detectionStartedAt;

    private final Consumer<SkyblockChatParser.Result> chatListener =
            this::onChatMessage;

    public AutoGGModule() {
        super("Auto GG", ModuleCategory.DUNGEONS);
    }

    @Override
    protected void onEnable() {
        resetDetection();
        SkyblockChatData.addListener(chatListener);
    }

    @Override
    protected void onDisable() {
        SkyblockChatData.removeListener(chatListener);
        resetDetection();
    }

    private void onChatMessage(SkyblockChatParser.Result result) {
        if (!isEnabled() || result == null) return;

        String message = result.text();
        long now = result.receivedAt();

        if (state != CompletionState.WAITING_FOR_DUNGEON
                && now - detectionStartedAt > DETECTION_TIMEOUT_MS) {
            resetDetection();
        }

        switch (state) {
            case WAITING_FOR_DUNGEON -> {
                if (message.contains("The Catacombs -")) {
                    detectionStartedAt = now;
                    state = CompletionState.WAITING_FOR_SCORE;
                }
            }

            case WAITING_FOR_SCORE -> {
                if (message.contains("Team Score:")) {
                    state = CompletionState.WAITING_FOR_BOSS;
                } else if (message.startsWith("The Catacombs -")) {
                    detectionStartedAt = now;
                }
            }

            case WAITING_FOR_BOSS -> {
                if (message.contains("Defeated ")
                        && message.contains(" in ")) {
                    state = CompletionState.COMPLETED;
                    sendGG();
                }
            }

            case COMPLETED -> {
                // Ignore further results messages until reset.
            }
        }
    }

    private void sendGG() {
        Minecraft client = Minecraft.getInstance();

        if (client.getConnection() != null) {
            client.getConnection().sendChat("GG");
        }

        resetDetection();
    }

    private void resetDetection() {
        state = CompletionState.WAITING_FOR_DUNGEON;
        detectionStartedAt = 0L;
    }
}
