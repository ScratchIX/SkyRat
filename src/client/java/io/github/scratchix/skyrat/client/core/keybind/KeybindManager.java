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

    /*
     * Only the SkyRat GUI key uses Minecraft's normal KeyBinding system.
     * Module keybinds are handled manually so they do not appear in
     * Minecraft's Controls menu.
     */
    private static final Map<String, KeyBinding> KEYBINDS = new LinkedHashMap<>();
    private static final Map<String, Integer> SKYRAT_KEYBINDS = new LinkedHashMap<>();
    private static final Map<String, Boolean> PREVIOUS_KEY_STATE = new LinkedHashMap<>();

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
            if (module.hasKeybind()) {
                registerModuleKeybind(module);
            }
        }

        KeybindPresetManager.initialize();

        ClientTickEvents.END_CLIENT_TICK.register(
                KeybindManager::onClientTick
        );

        initialized = true;
    }

    private static void onClientTick(MinecraftClient client) {

        if (client.getWindow() == null) {
            return;
        }

        KeyBinding guiKey = KEYBINDS.get(GUI_KEY_ID);

        if (guiKey != null) {
            while (guiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SkyRatScreen());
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

            boolean pressed = InputUtil.isKeyPressed(
                    client.getWindow(),
                    keyCode
            );

            boolean previousPressed =
                    PREVIOUS_KEY_STATE.getOrDefault(id, false);

            if (pressed && !previousPressed) {
                module.toggle();
            }

            PREVIOUS_KEY_STATE.put(id, pressed);
        }
    }

    private static void registerModuleKeybind(Module module) {
        if (module == null || !module.hasKeybind()) {
            return;
        }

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

            KeyBinding keyBinding = KEYBINDS.get(id);

            if (keyBinding == null) {
                return;
            }

            keyBinding.setBoundKey(
                    InputUtil.Type.KEYSYM.createFromCode(keyCode)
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
            KeyBinding keyBinding = KEYBINDS.get(id);

            if (keyBinding == null) {
                return GLFW.GLFW_KEY_UNKNOWN;
            }

            return KeyBindingHelper
                    .getBoundKeyOf(keyBinding)
                    .getCode();
        }

        return SKYRAT_KEYBINDS.getOrDefault(
                id,
                GLFW.GLFW_KEY_UNKNOWN
        );
    }

    public static KeyBinding getKeyBinding(String id) {
        return KEYBINDS.get(id);
    }

    public static Map<String, Integer> getCurrentKeybinds() {
        Map<String, Integer> result = new LinkedHashMap<>();

        KeyBinding guiKey = KEYBINDS.get(GUI_KEY_ID);

        if (guiKey != null) {
            result.put(
                    GUI_KEY_ID,
                    KeyBindingHelper
                            .getBoundKeyOf(guiKey)
                            .getCode()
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

                KeyBinding keyBinding = KEYBINDS.get(id);

                if (keyBinding != null) {
                    keyBinding.setBoundKey(
                            InputUtil.Type.KEYSYM.createFromCode(
                                    keyCode
                            )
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

        Integer savedKey =
                ConfigManager.getKeybinds().get(id);

        if (savedKey == null) {
            return;
        }

        KeyBinding keyBinding = KEYBINDS.get(id);

        if (keyBinding != null) {
            keyBinding.setBoundKey(
                    InputUtil.Type.KEYSYM.createFromCode(
                            savedKey
                    )
            );
        }
    }

    private static void applySavedModuleKeybind(
            String id,
            int defaultKey
    ) {

        Integer savedKey =
                ConfigManager.getKeybinds().get(id);

        if (savedKey != null) {
            SKYRAT_KEYBINDS.put(id, savedKey);
        } else {
            SKYRAT_KEYBINDS.put(id, defaultKey);
        }

        PREVIOUS_KEY_STATE.put(id, false);
    }
}
