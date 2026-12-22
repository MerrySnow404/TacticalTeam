package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class ExplorationTest {
    @Test
    void regionUsesFloorAndDimension() {
        String area = AreaStore.areaKey("minecraft:overworld", -1, 63);
        assertEquals("minecraft:overworld/-1/0", area);
        assertEquals(area, AreaStore.areaKey("minecraft:overworld", -64, 0));
        assertNotEquals(area, AreaStore.areaKey("minecraft:overworld", -65, 0));
        assertNotEquals(area, AreaStore.areaKey("minecraft:overworld", -1, 64));
        assertNotEquals(area, AreaStore.areaKey("minecraft:the_nether", -1, 63));
    }

    @Test
    void firstVisitIsPerTeamAndSurvivesNbtCopy() {
        UUID team = UUID.randomUUID();
        CompoundTag data = new CompoundTag();
        String key = AreaStore.areaKey("minecraft:overworld", 0, 0);
        assertTrue(AreaStore.recordArea(data, team, key, 40));
        CompoundTag restored = data.copy();
        assertFalse(AreaStore.recordArea(restored, team, key, 400));
        assertEquals(40, restored.getCompound("areas." + team).getLong(key));
        assertTrue(AreaStore.recordArea(restored, UUID.randomUUID(), key, 401));
        assertTrue(AreaStore.recordArea(restored, team, AreaStore.areaKey("minecraft:the_nether", 0, 0), 402));
        assertEquals(2, restored.getCompound("areas." + team).size());
    }

    @Test
    void regroupSlotRotatesAroundLeaderAtLeaderHeight() {
        Vec3 leader = new Vec3(40, 65, -12);
        Vec3 north = Orders.regroupGoal(leader, 0, "fan", 0, 1);
        Vec3 east = Orders.regroupGoal(leader, 90, "fan", 0, 1);
        assertEquals(-15, north.z, 1e-6);
        assertEquals(43, east.x, 1e-6);
        assertEquals(65, east.y, 1e-6);
        assertEquals(3, east.distanceTo(leader), 1e-6);
    }
}
