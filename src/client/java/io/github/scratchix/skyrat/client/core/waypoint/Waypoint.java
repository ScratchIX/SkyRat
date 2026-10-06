package io.github.scratchix.skyrat.client.core.waypoint;

import net.minecraft.resources.Identifier;

public final class Waypoint {

    private final String id;
    private String name;
    private Identifier world;
    private double x;
    private double y;
    private double z;

    public Waypoint(
            String id,
            String name,
            Identifier world,
            double x,
            double y,
            double z
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Waypoint id cannot be blank.");
        }

        this.id = id;
        this.name = name == null ? id : name;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Identifier getWorld() {
        return world;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public void setName(String name) {
        this.name = name == null ? id : name;
    }

    public void setWorld(Identifier world) {
        this.world = world;
    }

    public void setPosition(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}