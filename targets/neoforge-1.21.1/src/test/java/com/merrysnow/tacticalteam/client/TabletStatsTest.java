package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.core.ActionStat;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.merrysnow.tacticalteam.core.ActionStat.*;
import static org.junit.jupiter.api.Assertions.*;

class TabletStatsTest {
    @Test void filtersPreserveActionSequence() {
        var all = ActionStat.forGroup(Group.ALL);
        assertEquals(List.of(TABLET_OPEN, BIND), all.subList(0, 2));
        assertEquals(List.of(RIDE_START, RIDE_TIME, RIDE_DISTANCE), ActionStat.forGroup(Group.VEHICLE));
        assertTrue(all.indexOf(BIND) < all.indexOf(WHEEL_OPEN));
        assertTrue(all.indexOf(WHEEL_OPEN) < all.indexOf(GO));
        assertTrue(all.indexOf(GO) < all.indexOf(ARRIVE));
        assertTrue(all.indexOf(RIDE_START) < all.indexOf(RIDE_DISTANCE));
        assertTrue(all.indexOf(LAUNCH) < all.indexOf(RECOVERED));
        for (Group group : Group.values()) {
            if (group == Group.ALL) continue;
            var filtered = ActionStat.forGroup(group);
            assertFalse(filtered.isEmpty());
            assertEquals(all.stream().filter(s -> s.group == group).toList(), filtered);
        }
    }

    @Test void showsOnlyTotalsWithTheirUnits() {
        assertEquals("101 次", TabletStats.format(WHEEL_OPEN, 101, true));
        assertEquals("3 名", TabletStats.format(BIND, 3, true));
        assertEquals("2:01:01", TabletStats.format(FAN_TIME, 7261 * 20, true));
        assertEquals("12.5 m", TabletStats.format(RIDE_DISTANCE, 12500, false));
        assertEquals("2.55 HP", TabletStats.format(PLAYER_DAMAGE, 255, true));
    }
}
