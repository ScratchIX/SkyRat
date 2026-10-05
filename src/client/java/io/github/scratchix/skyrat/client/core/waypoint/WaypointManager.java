package io.github.scratchix.skyrat.client.core.waypoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WaypointManager {

    private static final List<Waypoint> WAYPOINTS = new ArrayList<>();
    private static boolean initialized = false;

    private WaypointManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        initialized = true;
    }

    public static void register(Waypoint waypoint) {
        if (waypoint == null) {
            throw new IllegalArgumentException("Waypoint cannot be null.");
        }

        if (get(waypoint.getId()) != null) {
            throw new IllegalArgumentException(
                    "A waypoint named '" + waypoint.getId() + "' is already registered."
            );
        }

        WAYPOINTS.add(waypoint);
    }

    public static Waypoint get(String id) {
        for (Waypoint waypoint : WAYPOINTS) {
            if (waypoint.getId().equals(id)) {
                return waypoint;
            }
        }

        return null;
    }

    public static void remove(String id) {
        WAYPOINTS.removeIf(waypoint -> waypoint.getId().equals(id));
    }

    public static void clear() {
        WAYPOINTS.clear();
    }

    public static List<Waypoint> getWaypoints() {
        return Collections.unmodifiableList(WAYPOINTS);
    }
}
