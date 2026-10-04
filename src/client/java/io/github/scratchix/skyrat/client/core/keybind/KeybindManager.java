package io.github.scratchix.skyrat.client.core.keybind;

import io.github.scratchix.skyrat.client.SkyRatScreen;
import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

public final class KeybindManager {

    public static final String GUI_KEY_ID = "skyrat.open_gui";
    public static final int DEFAULT_GUI_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;

    private static final KeyBinding.Category CATEGORY =
            new KeyBinding.Category(Identifier.of("skyrat", "keybinds"));

    private static final Map<String, KeyBinding> KEYBINDS = new LinkedHashMap<>();

    private static boolean initialized = false;

    private KeybindManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        KeyBinding guiKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        GUI_KEY_ID,
                        InputUtil.Type.KEYSYM,
                        DEFAULT_GUI_KEY,
                        CATEGORY
                )
        );

        KEYBINDS.put(GUI_KEY_ID, guiKey);
        applySavedKeybind(GUI_KEY_ID);

        for (Module module : ModuleManager.getModules()) {
            registerModuleKeybind(module, GLFW.GLFW_KEY_UNKNOWN);
        }

        KeybindPresetManager.initialize();

        ClientTickEvents.END_CLIENT_TICK.register(KeybindManager::onClientTick);

        initialized = true;
    }

    private static void onClientTick(MinecraftClient client) {
        KeyBinding guiKey = KEYBINDS.get(GUI_KEY_ID);

        if (guiKey != null) {
            while (guiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SkyRatScreen());
                }
            }
        }

        for (Module module : ModuleManager.getModules()) {
            KeyBinding keyBinding = KEYBINDS.get(getModuleKeyId(module.getName()));

            if (keyBinding == null) {
                continue;
            }

            while (keyBinding.wasPressed()) {
                module.toggle();
            }
        }
    }

    public static void registerModuleKeybind(Module module, int defaultKey) {
        if (module == null) {
            return;
        }

        String id = getModuleKeyId(module.getName());

        if (KEYBINDS.containsKey(id)) {
            return;
        }

        KeyBinding keyBinding = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        id,
                        InputUtil.Type.KEYSYM,
                        defaultKey,
                        CATEGORY
                )
        );

        KEYBINDS.put(id, keyBinding);
        applySavedKeybind(id);
    }

    public static void bind(String id, int keyCode) {
        KeyBinding keyBinding = KEYBINDS.get(id);

        if (keyBinding == null) {
            return;
        }

        keyBinding.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
        ConfigManager.setKeybind(id, keyCode);
    }

    public static int getKeyCode(String id) {
        KeyBinding keyBinding = KEYBINDS.get(id);

        if (keyBinding == null) {
            return GLFW.GLFW_KEY_UNKNOWN;
        }

        return KeyBindingHelper.getBoundKeyOf(keyBinding).getCode();
    }

    public static KeyBinding getKeyBinding(String id) {
        return KEYBINDS.get(id);
    }

    public static Map<String, Integer> getCurrentKeybinds() {
        Map<String, Integer> result = new LinkedHashMap<>();

        for (Map.Entry<String, KeyBinding> entry : KEYBINDS.entrySet()) {
            result.put(
                    entry.getKey(),
                    KeyBindingHelper.getBoundKeyOf(entry.getValue()).getCode()
            );
        }

        return result;
    }

    public static void applyKeybinds(Map<String, Integer> keybinds) {
        if (keybinds == null) {
            return;
        }

        for (Map.Entry<String, Integer> entry : keybinds.entrySet()) {
            KeyBinding keyBinding = KEYBINDS.get(entry.getKey());

            if (keyBinding != null && entry.getValue() != null) {
                keyBinding.setBoundKey(
                        InputUtil.Type.KEYSYM.createFromCode(entry.getValue())
                );
                ConfigManager.getKeybinds().put(entry.getKey(), entry.getValue());
            }
        }

        ConfigManager.save();
    }

    public static String getModuleKeyId(String moduleName) {
        return "skyrat.module." + moduleName
                .toLowerCase()
                .replace(' ', '_');
    }

    private static void applySavedKeybind(String id) {
        Integer savedKey = ConfigManager.getKeybinds().get(id);

        if (savedKey == null) {
            return;
        }

        KeyBinding keyBinding = KEYBINDS.get(id);

        if (keyBinding != null) {
            keyBinding.setBoundKey(
                    InputUtil.Type.KEYSYM.createFromCode(savedKey)
            );
        }
    }
}
