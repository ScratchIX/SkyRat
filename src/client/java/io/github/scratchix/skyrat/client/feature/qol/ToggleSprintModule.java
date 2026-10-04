package io.github.scratchix.skyrat.client.feature.qol;

import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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

        ClientTickEvents.END_CLIENT_TICK.register(
                this::onClientTick
        );
    }

    private void onClientTick(MinecraftClient client) {

        /*
         * Module disabled:
         * Do nothing and let vanilla handle sprinting.
         */
        if (!isEnabled() || client.player == null) {
            return;
        }

        /*
         * Only auto-sprint while moving FORWARD.
         *
         * This prevents sprinting backwards or sideways.
         */
        boolean movingForward =
                client.options.forwardKey.isPressed();

        boolean shouldSprint =
                sprintToggled && movingForward;

        /*
         * Only change the sprint state when necessary.
         *
         * This prevents repeated setSprinting() calls
         * from causing the FOV to pulse multiple times.
         */
        if (client.player.isSprinting() != shouldSprint) {
            client.player.setSprinting(shouldSprint);
        }
    }

    @Override
    protected void onEnable() {
        sprintToggled = true;

        MinecraftClient client =
                MinecraftClient.getInstance();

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

        MinecraftClient client =
                MinecraftClient.getInstance();

        /*
         * Only reset sprint if we're actually sprinting.
         * This lets vanilla immediately regain control.
         */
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
