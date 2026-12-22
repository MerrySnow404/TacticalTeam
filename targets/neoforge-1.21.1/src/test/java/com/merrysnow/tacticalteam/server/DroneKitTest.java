package com.merrysnow.tacticalteam.server;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DroneKitTest {
    @Test void isolatedUpgradesAndSingleActiveModule() {
        DroneKit kit = new DroneKit(0);
        assertEquals(DroneKit.Module.RECON, kit.module());
        assertFalse(kit.thermal());
        for (var module : DroneKit.Module.values()) {
            assertEquals(module == DroneKit.Module.RECON ? 0 : 3, kit.cost(module.ordinal()));
            kit = kit.change(module.ordinal());
            assertEquals(module, kit.module());
        }
        for (var skill : DroneKit.Skill.values()) {
            int action = DroneKit.UPGRADE + skill.ordinal();
            for (int i = 1; i <= 3; i++) {
                assertEquals(i, kit.cost(action));
                kit = kit.change(action);
                assertEquals(i, kit.rank(skill));
            }
            assertEquals(-1, kit.cost(action));
            assertEquals(kit, kit.change(action));
        }
        assertEquals(84, kit.range());
        assertEquals(4200, kit.duration());
        assertEquals(3, kit.zoomSteps());
        assertEquals(240, kit.cooldown(600));
        for (var module : DroneKit.Module.values()) assertEquals(0, kit.cost(module.ordinal()));
    }

    @Test void malformedCommandsCannotSpillIntoOtherFields() {
        DroneKit kit = new DroneKit(0);
        for (int command : new int[]{-1, 6, 64, 99, 106, Integer.MAX_VALUE}) {
            assertEquals(-1, kit.cost(command));
            assertEquals(kit, kit.change(command));
        }
        assertEquals(DroneKit.Module.RECON, new DroneKit(3 << 20).module());
    }
}
