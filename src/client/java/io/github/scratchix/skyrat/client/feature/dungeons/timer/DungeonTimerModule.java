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

public final class DungeonTimerModule extends Module {

    private static final String RUN_START_MESSAGE =
            "Starting in 1 second.";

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

        if (RUN_START_MESSAGE.equals(message)) {
            DungeonFloor floor = SkyblockDungeonData.getCurrentFloor();

            if (floor != null) {
                timer.startRun(floor);
            }

            return;
        }

        timer.onChatMessage(message);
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
        }
    }

    public DungeonTimer getTimer() {
        return timer;
    }

    public DungeonRecordsManager getRecordsManager() {
        return recordsManager;
    }
}
