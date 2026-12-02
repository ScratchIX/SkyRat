package io.github.scratchix.skyrat.client.feature.qol;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ToggleSprintModule extends Module {

    private boolean sprintToggled = false;

    public ToggleSprintModule() {
        super(
                "Toggle Sprint",
                ModuleCategory.QOL,
                true,
                InputConstants.UNKNOWN.getValue()
        );

        EventManager.onClientTick(this::onClientTick);
    }

    private void onClientTick(Minecraft client) {
        if (!isEnabled() || client.player == null) {
            return;
        }

        boolean movingForward = client.options.keyUp.isDown();
        boolean shouldSprint = sprintToggled && movingForward;

        if (client.player.isSprinting() != shouldSprint) {
            client.player.setSprinting(shouldSprint);
        }
    }

    @Override
    protected void onEnable() {
        sprintToggled = true;

        Minecraft client = Minecraft.getInstance();

        if (client.player != null) {
            client.player.sendSystemMessage(
                    Component.literal("Sprint Toggle ON")
            );
        }
    }

    @Override
    protected void onDisable() {
        sprintToggled = false;

        Minecraft client = Minecraft.getInstance();

        if (client.player != null && client.player.isSprinting()) {
            client.player.setSprinting(false);
        }

        if (client.player != null) {
            client.player.sendSystemMessage(
                    Component.literal("Sprint Toggle OFF")
            );
        }
    }
}
