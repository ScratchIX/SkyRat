package io.github.scratchix.skyrat.client.feature.qol;

import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ToggleSprintModule extends Module {

    private boolean sprintToggled = false;

    public ToggleSprintModule() {
        super("Toggle Sprint", ModuleCategory.QOL);

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        if (!isEnabled() || client.player == null) {
            sprintToggled = false;
            return;
        }

        while (client.options.sprintKey.wasPressed()) {
            sprintToggled = !sprintToggled;

            client.player.sendMessage(
                    Text.literal("Sprint Toggle " + (sprintToggled ? "ON" : "OFF")),
                    false
            );
        }

        if (sprintToggled) {
            double horizontalSpeed =
                    client.player.getVelocity().x * client.player.getVelocity().x
                    + client.player.getVelocity().z * client.player.getVelocity().z;

            if (horizontalSpeed > 0.0001) {
                client.player.setSprinting(true);
            } else {
                client.player.setSprinting(false);
            }
        }
    }

    @Override
    protected void onDisable() {
        sprintToggled = false;
    }
}
