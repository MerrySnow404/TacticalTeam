package com.merrysnow.tacticalteam.server;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DroneFlightTest {
    @Test void oppositeKeysHoverAndInvalidCommandsNeverMove() {
        for (int keys : new int[]{0, 3, 12, 48, 63, DroneFlight.RECALL, -1, 129}) {
            assertEquals(0, DroneFlight.motion(keys, 24).length());
        }
        assertEquals(Vec3.ZERO, DroneFlight.motion(DroneFlight.FORWARD, Float.NaN));
    }

    @Test void yawAndVerticalInputAreIndependent() {
        assertEquals(-DroneFlight.SPEED, DroneFlight.motion(DroneFlight.FORWARD, 90).x, 1e-6);
        assertEquals(DroneFlight.SPEED, DroneFlight.motion(DroneFlight.LEFT, 0).x, 1e-6);
        assertEquals(-DroneFlight.SPEED, DroneFlight.motion(DroneFlight.DOWN, 123).y, 1e-6);
        for (int keys = 0; keys < DroneFlight.RECALL; keys++) {
            assertTrue(DroneFlight.motion(keys, 32).length() <= DroneFlight.SPEED + 1e-6);
        }
    }
}
