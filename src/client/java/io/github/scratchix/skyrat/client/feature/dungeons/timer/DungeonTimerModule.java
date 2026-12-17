package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockChatData;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockChatParser;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockDataManager;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockDungeonData;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DungeonTimerModule extends Module {

    private static final String RUN_START_MESSAGE =
            "Starting in 1 second.";

    private static final Pattern DEATH_MESSAGE = Pattern.compile(
            "☠ (\\w{1,16}) .* and became a ghost\\."
    );

    private final DungeonRecordsManager recordsManager =
            new DungeonRecordsManager();

    private final DungeonTimer timer =
            new DungeonTimer(recordsManager);

    private final Consumer<SkyblockChatParser.Result> chatListener =
            this::onChatMessage;

    private final Consumer<Minecraft> tickListener =
            this::onClientTick;

    public DungeonTimerModule() {
        super("Dungeon Timer", ModuleCategory.DUNGEONS);
    }

    @Override
    protected void onEnable() {
        SkyblockChatData.addListener(chatListener);
        EventManager.onClientTick(tickListener);
    }

    @Override
    protected void onDisable() {
        SkyblockChatData.removeListener(chatListener);
        EventManager.removeClientTickListener(tickListener);

        timer.cancelRun();
    }

    private void onChatMessage(SkyblockChatParser.Result result) {
        if (!isEnabled() || result == null) {
            return;
        }

        if (!SkyblockDataManager.isOnHypixel()) {
            return;
        }

        String message = result.text();

        if (isLocalPlayerDeath(message)) {
            timer.cancelRun();
            return;
        }

        if (RUN_START_MESSAGE.equals(message)) {
            DungeonFloor floor =
                    SkyblockDungeonData.getCurrentFloor();

            if (floor != null) {
                timer.startRun(floor);
            }

            return;
        }

        timer.onChatMessage(message);
    }

    private boolean isLocalPlayerDeath(String message) {
        if (message == null || message.isBlank()) {
            return false;
        }

        Matcher matcher = DEATH_MESSAGE.matcher(message);

        if (!matcher.find()) {
            return false;
        }

        String deadPlayer = matcher.group(1);

        if ("You".equalsIgnoreCase(deadPlayer)) {
            return true;
        }

        Minecraft client = Minecraft.getInstance();

        return client.player != null
                && client.player.getName().getString()
                .equalsIgnoreCase(deadPlayer);
    }

    private void onClientTick(Minecraft client) {
        if (!isEnabled()) {
            return;
        }

        if (client.level == null
                || client.player == null
                || client.getConnection() == null
                || !SkyblockDataManager.isOnHypixel()) {
            timer.cancelRun();
            return;
        }

        if (!timer.isRunning()) {
            return;
        }

        DungeonFloor currentFloor =
                SkyblockDungeonData.getCurrentFloor();

        // Leaving the dungeon or changing floors invalidates the run.
        if (currentFloor == null
                || currentFloor != timer.getActiveFloor()) {
            timer.cancelRun();
        }
    }

    public DungeonTimer getTimer() {
        return timer;
    }

    public DungeonRecordsManager getRecordsManager() {
        return recordsManager;
    }
}
