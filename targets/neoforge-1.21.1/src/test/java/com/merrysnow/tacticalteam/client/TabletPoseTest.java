package com.merrysnow.tacticalteam.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TabletPoseTest {
    @Test void readingFadesSquadMarkersBeforeTheTabletReachesTheCrosshair() {
        assertEquals(1, TabletPose.markerOpacity(-90));
        assertEquals(1, TabletPose.markerOpacity(10));
        assertTrue(TabletPose.markerOpacity(18) > 0 && TabletPose.markerOpacity(18) < 1);
        assertEquals(0, TabletPose.markerOpacity(27));
        assertEquals(0, TabletPose.markerOpacity(90));
        for (int p = -90; p < 90; p++) assertTrue(TabletPose.markerOpacity(p) >= TabletPose.markerOpacity(p + 1));
    }

    @Test void pitchFollowsMapCurveAndStopsAtBothEnds() {
        for (int side : new int[]{-1, 0, 1}) {
            var up = pose(side, -90);
            var down = pose(side, 90);
            assertEquals(up, pose(side, 4.5f));
            assertEquals(down, pose(side, 49.5f));
            assertEquals(-85f, up.tilt());
            assertEquals(0f, down.tilt());
            assertEquals(-42.5f, pose(side, 27).tilt(), 1e-4f);
            assertEquals((up.y() + down.y()) / 2, pose(side, 27).y(), 1e-5f);
            assertTrue(pose(side, 15.75f).tilt() < -70);
            for (int pitch = 5; pitch <= 49; pitch++) {
                assertTrue(pose(side, pitch).y() > pose(side, pitch - 1).y());
                assertTrue(pose(side, pitch).tilt() > pose(side, pitch - 1).tilt());
            }
        }
    }

    private static TabletPose pose(int side, float pitch) {
        return TabletPose.of(.804f, 1.43f, side, pitch, 0, 0, 0);
    }

    @Test void liftCentersBothGripsAndFitsTheGui() {
        for (float aspect : new float[]{4f/3, 16f/9, 21f/9}) {
            float sy = 1.43f, sx = sy / aspect;
            for (int side : new int[]{-1, 0, 1}) {
                var start = TabletPose.of(sx, sy, side, 0, 0, 0, 0);
                assertEquals(side, Math.signum(start.x()));
                float depth = start.depth();
                for (int i = 0; i <= TabletPose.RAISE_MS; i++) {
                    var pose = TabletPose.of(sx, sy, side, 0, 0, 0, TabletPose.lift(i));
                    assertTrue(pose.depth() <= depth && pose.depth() > 0);
                    depth = pose.depth();
                }
                for (int pitch : new int[]{-90, 0, 27, 90}) {
                    var end = TabletPose.of(sx, sy, side, pitch, 1, .5f, TabletPose.lift(1000));
                    assertEquals(0, Math.abs(end.x()) + Math.abs(end.y()) + Math.abs(end.yaw()) + Math.abs(end.tilt()) + Math.abs(end.roll()));
                    assertEquals(1, Math.max(sx * .5f, sy * TabletPose.HALF_HEIGHT) / end.depth(), 1e-5);
                }
            }
        }
    }
}
