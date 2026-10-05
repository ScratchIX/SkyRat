package io.github.scratchix.skyrat.client.feature.qol;

import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class ToggleSprintModule extends Module {

    private boolean sprintToggled = false;

    public ToggleSprintModule() {
        super(
                "Toggle Sprint",
                ModuleCategory.QOL,
                true,
                GLFW.GLFW_KEY_UNKNOWN
        );

        EventManager.onClientTick(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        if (!isEnabled() || client.player == null) {
            return;
        }

        boolean movingForward = client.options.forwardKey.isPressed();
        boolean shouldSprint = sprintToggled && movingForward;

        if (client.player.isSprinting() != shouldSprint) {
            client.player.setSprinting(shouldSprint);
        }
    }

    @Override
    protected void onEnable() {
        sprintToggled = true;

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("Sprint Toggle ON"),
                    false
            );
        }
    }

    @Override
    protected void onDisable() {
        sprintToggled = false;

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null && client.player.isSprinting()) {
            client.player.setSprinting(false);
        }

        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("Sprint Toggle OFF"),
                    false
            );
        }
    }
}
