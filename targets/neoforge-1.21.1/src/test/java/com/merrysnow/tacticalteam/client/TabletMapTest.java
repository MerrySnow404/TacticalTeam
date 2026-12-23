package com.merrysnow.tacticalteam.client;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TabletMapTest {
    @Test void northIsUpAndScaleCyclesAroundPlayer() {
        var map = new TabletMap(8);
        var point = new CompoundTag();
        point.putBoolean("same", true);
        point.putDouble("x", -2.5);
        point.putDouble("z", 12);
        assertEquals(new TabletMap.Pin(284, 79, false), map.project(point, -10.5, 20));
        assertEquals(new TabletMap.Pin(264, 99, false), map.next().project(point, -10.5, 20));
        assertEquals(new TabletMap.Pin(254, 109, false), map.next().next().project(point, -10.5, 20));
        assertEquals(map, map.next().next().next());
    }

    @Test void dashboardUsesSurfaceBlockCentersAndFourPixelsPerBlock() {
        var row = new CompoundTag();
        row.putBoolean("same", true);
        row.putDouble("x", -7.5);
        row.putDouble("z", 3.5);
        assertEquals(new TabletMap.Pin(162, 122, false), TabletMap.project(row, -7.5, 3.5, 4, 324, 244));
        assertEquals(new TabletMap.Pin(202, 82, false), TabletMap.project(row, -17.5, 13.5, 4, 324, 244));
        assertEquals(new TabletMap.Pin(14, 122, true), TabletMap.project(row, 300, 3.5, 4, 324, 244));
    }

    @Test void hideUnavailableAndClampDistantPinsAlongBearing() {
        var map = new TabletMap(8);
        var point = new CompoundTag();
        assertNull(map.project(point, 0, 0));
        point.putBoolean("same", true);
        point.putString("state", "suspended");
        assertNull(map.project(point, 0, 0));
        point.remove("state");
        for (int sign : new int[]{-1, 1}) {
            assertEquals(new TabletMap.Pin(244 + sign * 230, 119 - sign * 23, true), map.project(point, -100 * sign, 10 * sign));
            assertEquals(new TabletMap.Pin(244, 119 + sign * 107, true), map.project(point, 0, -100 * sign));
        }
    }
}
