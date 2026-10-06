package io.github.scratchix.skyrat.client.core.overlay;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class OverlayManager {

    private static final List<Overlay> OVERLAYS = new ArrayList<>();
    private static boolean initialized = false;

    private OverlayManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("skyrat", "overlays"),
                OverlayManager::render
        );

        initialized = true;
    }

    public static void register(Overlay overlay) {
        if (overlay == null) {
            throw new IllegalArgumentException("Overlay cannot be null.");
        }

        if (getOverlay(overlay.getId()) != null) {
            throw new IllegalArgumentException(
                    "An overlay named '" + overlay.getId() + "' is already registered."
            );
        }

        OVERLAYS.add(overlay);
    }

    public static void unregister(String id) {
        OVERLAYS.removeIf(overlay -> overlay.getId().equals(id));
    }

    public static Overlay getOverlay(String id) {
        for (Overlay overlay : OVERLAYS) {
            if (overlay.getId().equals(id)) {
                return overlay;
            }
        }

        return null;
    }

    public static List<Overlay> getOverlays() {
        return Collections.unmodifiableList(OVERLAYS);
    }

    private static void render(
            GuiGraphicsExtractor extractor,
            net.minecraft.client.DeltaTracker deltaTracker
    ) {
        for (Overlay overlay : OVERLAYS) {
            if (!overlay.isVisible()) {
                continue;
            }

            try {
                overlay.render(extractor);
            } catch (Throwable throwable) {
                System.err.println(
                        "[SkyRat] Overlay '" + overlay.getId() +
                                "' failed to render: " + throwable.getMessage()
                );
            }
        }
    }
}