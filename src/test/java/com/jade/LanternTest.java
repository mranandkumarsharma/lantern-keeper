package com.jade;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LanternTest {
    @Test
    void burnsAwayOverItsBurnTime() {
        Lantern lantern = new Lantern(30);
        lantern.burn(15);
        assertEquals(0.5f, lantern.fuel(), 1e-4);
        lantern.burn(60);
        assertEquals(0, lantern.fuel());
    }

    @Test
    void refillStopsAtFull() {
        Lantern lantern = new Lantern(45);
        lantern.burn(9);
        lantern.refill(1);
        assertEquals(1, lantern.fuel());
    }

    @Test
    void lightShrinksButNeverGoesOut() {
        Lantern lantern = new Lantern(45);
        assertEquals(330, lantern.radius());
        lantern.burn(100);
        assertEquals(75, lantern.radius());
    }

    @Test
    void harderDifficultiesBurnFasterAndWalkFaster() {
        Difficulty[] all = Difficulty.values();
        for (int i = 1; i < all.length; i++) {
            assertEquals(true, all[i].burnTime < all[i - 1].burnTime);
            assertEquals(true, all[i].enemySpeed > all[i - 1].enemySpeed);
        }
    }
}
