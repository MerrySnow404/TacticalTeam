package com.merrysnow.tacticalteam.client;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TabletMapTest {
    @Test void edgeArrowsAndHealthSegments() {
        var map = new TabletMap(8);
        var point = new CompoundTag();
        point.putBoolean("same", true);
        assertEquals("◀", map.project(point,100,0).direction());
        assertEquals("▶", map.project(point,-100,0).direction());
        assertEquals("▲", map.project(point,0,100).direction());
        assertEquals("▼", map.project(point,0,-100).direction());
        assertEquals(0, TabletVisuals.segments(1,0));
        assertEquals(1, TabletVisuals.segments(.5f,20));
        assertEquals(8, TabletVisuals.segments(16,20));
        assertEquals(10, TabletVisuals.segments(50,20));
    }

    @Test void northIsUpAndScaleCyclesAroundPlayer() {
        var map = new TabletMap(8);
        var point = new CompoundTag();
        point.putBoolean("same", true);
        point.putDouble("x", -2.5);
        point.putDouble("z", 12);
        assertEquals(new TabletMap.Pin(244, 144, false), map.project(point, -2.5, 12));
        assertEquals(new TabletMap.Pin(284, 104, false), map.project(point, -10.5, 20));
        assertEquals(new TabletMap.Pin(264, 124, false), map.next().project(point, -10.5, 20));
        assertEquals(new TabletMap.Pin(254, 134, false), map.next().next().project(point, -10.5, 20));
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
            assertEquals(new TabletMap.Pin(244 + sign * 230, 144 - sign * 23, true), map.project(point, -100 * sign, 10 * sign));
            assertEquals(new TabletMap.Pin(244, 144 + sign * 132, true), map.project(point, 0, -100 * sign));
        }
    }
}
