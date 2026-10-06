package io.github.scratchix.skyrat.client.core.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.scratchix.skyrat.client.SkyRatScreen;
import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public final class KeybindManager {

    public static final String GUI_KEY_ID = "skyrat.open_gui";
    public static final int DEFAULT_GUI_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("skyrat", "keybinds")
            );

    private static final Map<String, KeyMapping> KEYBINDS = new LinkedHashMap<>();
    private static final Map<String, Integer> SKYRAT_KEYBINDS = new LinkedHashMap<>();
    private static final Map<String, Boolean> PREVIOUS_KEY_STATE = new LinkedHashMap<>();

    private static boolean initialized = false;

    private KeybindManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        KeyMapping guiKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        GUI_KEY_ID,
                        InputConstants.Type.KEYSYM,
                        DEFAULT_GUI_KEY,
                        CATEGORY
                )
        );

        KEYBINDS.put(GUI_KEY_ID, guiKey);
        applySavedKeybind(GUI_KEY_ID);

        for (Module module : ModuleManager.getModules()) {
            if (module.hasKeybind()) {
                registerModuleKeybind(module);
            }
        }

        KeybindPresetManager.initialize();

        EventManager.onClientTick(KeybindManager::onClientTick);
        initialized = true;
    }

    private static void onClientTick(Minecraft client) {
        if (client.getWindow() == null) {
            return;
        }

        KeyMapping guiKey = KEYBINDS.get(GUI_KEY_ID);

        if (guiKey != null) {
            while (guiKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new SkyRatScreen());
                }
            }
        }

        for (Module module : ModuleManager.getModules()) {
            if (!module.hasKeybind()) {
                continue;
            }

            String id = getModuleKeyId(module.getName());

            int keyCode = SKYRAT_KEYBINDS.getOrDefault(
                    id,
                    GLFW.GLFW_KEY_UNKNOWN
            );

            if (keyCode == GLFW.GLFW_KEY_UNKNOWN) {
                PREVIOUS_KEY_STATE.put(id, false);
                continue;
            }

            boolean pressed = InputConstants.isKeyDown(
                    client.getWindow(),
                    keyCode
            );
            boolean previousPressed =
                    PREVIOUS_KEY_STATE.getOrDefault(id, false);

            if (pressed && !previousPressed && client.gui.screen() == null) {
                module.toggle();
            }

            PREVIOUS_KEY_STATE.put(id, pressed);
        }
    }

    private static void registerModuleKeybind(Module module) {
        String id = getModuleKeyId(module.getName());

        if (SKYRAT_KEYBINDS.containsKey(id)) {
            return;
        }

        int defaultKey = module.getDefaultKeybind();

        SKYRAT_KEYBINDS.put(id, defaultKey);
        PREVIOUS_KEY_STATE.put(id, false);

        applySavedModuleKeybind(id, defaultKey);
    }

    public static void bind(String id, int keyCode) {
        if (id == null) {
            return;
        }

        if (GUI_KEY_ID.equals(id)) {
            KeyMapping keyBinding = KEYBINDS.get(id);

            if (keyBinding == null) {
                return;
            }

            keyBinding.setKey(
                    InputConstants.Type.KEYSYM.getOrCreate(keyCode)
            );

            ConfigManager.setKeybind(id, keyCode);
            return;
        }

        if (!SKYRAT_KEYBINDS.containsKey(id)) {
            return;
        }

        SKYRAT_KEYBINDS.put(id, keyCode);
        PREVIOUS_KEY_STATE.put(id, false);

        ConfigManager.getKeybinds().put(id, keyCode);
        ConfigManager.save();
    }

    public static int getKeyCode(String id) {
        if (GUI_KEY_ID.equals(id)) {
            KeyMapping keyBinding = KEYBINDS.get(id);

            if (keyBinding == null) {
                return GLFW.GLFW_KEY_UNKNOWN;
            }

            return KeyMappingHelper.getBoundKeyOf(keyBinding).getValue();
        }

        return SKYRAT_KEYBINDS.getOrDefault(
                id,
                GLFW.GLFW_KEY_UNKNOWN
        );
    }

    public static KeyMapping getKeyBinding(String id) {
        return KEYBINDS.get(id);
    }

    public static Map<String, Integer> getCurrentKeybinds() {
        Map<String, Integer> result = new LinkedHashMap<>();

        KeyMapping guiKey = KEYBINDS.get(GUI_KEY_ID);

        if (guiKey != null) {
            result.put(
                    GUI_KEY_ID,
                    KeyMappingHelper.getBoundKeyOf(guiKey).getValue()
            );
        }

        result.putAll(SKYRAT_KEYBINDS);
        return result;
    }

    public static void applyKeybinds(Map<String, Integer> keybinds) {
        if (keybinds == null) {
            return;
        }

        for (Map.Entry<String, Integer> entry : keybinds.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }

            String id = entry.getKey();
            int keyCode = entry.getValue();

            if (GUI_KEY_ID.equals(id)) {
                KeyMapping keyBinding = KEYBINDS.get(id);

                if (keyBinding != null) {
                    keyBinding.setKey(
                            InputConstants.Type.KEYSYM.getOrCreate(keyCode)
                    );
                }
            } else if (SKYRAT_KEYBINDS.containsKey(id)) {
                SKYRAT_KEYBINDS.put(id, keyCode);
                PREVIOUS_KEY_STATE.put(id, false);
            }

            ConfigManager.getKeybinds().put(id, keyCode);
        }

        ConfigManager.save();
    }

    public static String getModuleKeyId(String moduleName) {
        return "skyrat.module."
                + moduleName
                .toLowerCase()
                .replace(' ', '_');
    }

    public static boolean hasKeybind(Module module) {
        return module != null && module.hasKeybind();
    }

    private static void applySavedKeybind(String id) {
        Integer savedKey = ConfigManager.getKeybinds().get(id);

        if (savedKey == null) {
            return;
        }

        KeyMapping keyBinding = KEYBINDS.get(id);

        if (keyBinding != null) {
            keyBinding.setKey(
                    InputConstants.Type.KEYSYM.getOrCreate(savedKey)
            );
        }
    }

    private static void applySavedModuleKeybind(
            String id,
            int defaultKey
    ) {
        Integer savedKey = ConfigManager.getKeybinds().get(id);

        SKYRAT_KEYBINDS.put(
                id,
                savedKey == null ? defaultKey : savedKey
        );

        PREVIOUS_KEY_STATE.put(id, false);
    }
}