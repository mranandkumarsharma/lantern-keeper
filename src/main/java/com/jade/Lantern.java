package com.jade;

/** How much light the hero has left, from 0 to 1. */
public class Lantern {
    private static final float SMALLEST = 75, LARGEST = 330;

    private float fuel = 1;

    public void burn(double dt) {
        fuel = Math.max(0, fuel - (float) dt / Window.getWindow().difficulty().burnTime);
    }

    public void refill(float amount) {
        fuel = Math.max(0, Math.min(1, fuel + amount));
    }

    public float fuel() {
        return fuel;
    }

    /** How far the light reaches, in screen units. It never goes out completely. */
    public float radius() {
        return SMALLEST + (LARGEST - SMALLEST) * fuel;
    }
}
