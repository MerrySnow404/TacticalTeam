package com.merrysnow.tacticalteam.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.merrysnow.tacticalteam.core.Formation.Offset;
import org.junit.jupiter.api.Test;

class FormationTest {

    private static final double EPSILON = 1e-9;

    @Test
    void rowSitsThreeBlocksBackAndIsCenteredWithTwoAndAHalfSpacing() {
        Offset left = Formation.offset("row", 0, 3, 0.0F);
        Offset middle = Formation.offset("row", 1, 3, 0.0F);
        Offset right = Formation.offset("row", 2, 3, 0.0F);

        assertOffset(2.5, -3.0, left);
        assertOffset(0.0, -3.0, middle);
        assertOffset(-2.5, -3.0, right);
        assertEquals(2.5, middle.x() - right.x(), EPSILON);
        assertEquals(0.0, left.x() + middle.x() + right.x(), EPSILON);
        assertEquals(middle.z(), left.z(), EPSILON);
        assertEquals(middle.z(), right.z(), EPSILON);
    }

    @Test
    void rowWithEvenCountStaysSymmetric() {
        Offset[] slots = new Offset[4];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = Formation.offset("row", i, 4, 0.0F);
        }

        assertOffset(3.75, -3.0, slots[0]);
        assertOffset(1.25, -3.0, slots[1]);
        assertOffset(-1.25, -3.0, slots[2]);
        assertOffset(-3.75, -3.0, slots[3]);
        for (int i = 0; i < slots.length - 1; i++) {
            assertEquals(2.5, slots[i].x() - slots[i + 1].x(), EPSILON);
        }
        double sum = 0.0;
        for (Offset slot : slots) {
            sum += slot.x();
        }
        assertEquals(0.0, sum, EPSILON);
    }

    @Test
    void rowFollowsLeaderRotation() {
        Offset facingWestLeft = Formation.offset("row", 0, 3, 90.0F);
        Offset facingWestMiddle = Formation.offset("row", 1, 3, 90.0F);
        Offset facingWestRight = Formation.offset("row", 2, 3, 90.0F);
        assertOffset(3.0, 2.5, facingWestLeft);
        assertOffset(3.0, 0.0, facingWestMiddle);
        assertOffset(3.0, -2.5, facingWestRight);

        Offset facingNorthLeft = Formation.offset("row", 0, 3, 180.0F);
        Offset facingNorthMiddle = Formation.offset("row", 1, 3, 180.0F);
        Offset facingNorthRight = Formation.offset("row", 2, 3, 180.0F);
        assertOffset(-2.5, 3.0, facingNorthLeft);
        assertOffset(0.0, 3.0, facingNorthMiddle);
        assertOffset(2.5, 3.0, facingNorthRight);
    }

    @Test
    void columnRecedesStraightBackWithTwoAndAHalfSpacing() {
        for (int i = 0; i < 4; i++) {
            Offset slot = Formation.offset("column", i, 4, 0.0F);
            assertOffset(0.0, -(3.0 + i * 2.5), slot);
        }
    }

    @Test
    void columnRotatesWithYawAndSpacingIsRotationInvariant() {
        assertOffset(3.0, 0.0, Formation.offset("column", 0, 3, 90.0F));
        assertOffset(5.5, 0.0, Formation.offset("column", 1, 3, 90.0F));
        assertOffset(8.0, 0.0, Formation.offset("column", 2, 3, 90.0F));

        assertOffset(-3.0, 0.0, Formation.offset("column", 0, 2, 270.0F));
        assertOffset(-3.0, 0.0, Formation.offset("column", 0, 2, -90.0F));

        for (int i = 0; i < 3; i++) {
            Offset slot = Formation.offset("column", i, 3, 123.4F);
            assertEquals(3.0 + i * 2.5, Math.hypot(slot.x(), slot.z()), 1e-6);
        }
    }

    @Test
    void fanLeaderSlotIsThreeBlocksBack() {
        assertOffset(0.0, -3.0, Formation.offset("fan", 0, 1, 0.0F));
        assertOffset(0.0, -3.0, Formation.offset("fan", 0, 5, 0.0F));
    }

    @Test
    void fanAlternatesSidesAndStepsOutwardAndBackByTwo() {
        assertOffset(2.0, -5.0, Formation.offset("fan", 1, 5, 0.0F));
        assertOffset(-2.0, -5.0, Formation.offset("fan", 2, 5, 0.0F));
        assertOffset(4.0, -7.0, Formation.offset("fan", 3, 5, 0.0F));
        assertOffset(-4.0, -7.0, Formation.offset("fan", 4, 5, 0.0F));

        Offset firstLayerLeft = Formation.offset("fan", 1, 2, 0.0F);
        assertEquals(-5.0, firstLayerLeft.z(), EPSILON);
        assertEquals(2.0, firstLayerLeft.x(), EPSILON);
    }

    @Test
    void fanPairsStaySymmetricAroundTheBackAxisAtAnyYaw() {
        float yaw = 45.0F;
        double backX = Math.sin(Math.toRadians(yaw));
        double backZ = -Math.cos(Math.toRadians(yaw));
        double rightX = -Math.cos(Math.toRadians(yaw));
        double rightZ = -Math.sin(Math.toRadians(yaw));

        int[] indexes = {1, 2, 3, 4};
        double[] laterals = {-2.0, 2.0, -4.0, 4.0};
        double[] depths = {5.0, 5.0, 7.0, 7.0};
        for (int i = 0; i < indexes.length; i++) {
            Offset slot = Formation.offset("fan", indexes[i], 5, yaw);
            assertEquals(laterals[i], slot.x() * rightX + slot.z() * rightZ, 1e-6);
            assertEquals(depths[i], slot.x() * backX + slot.z() * backZ, 1e-6);
        }
    }

    @Test
    void rejectsUnknownFormation() {
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("wedge", 0, 1, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("ROW", 0, 1, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("", 0, 1, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset(null, 0, 1, 0.0F));
    }

    @Test
    void rejectsInvalidCountAndIndex() {
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("row", 0, 0, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("row", 0, -2, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("row", -1, 3, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("row", 3, 3, 0.0F));
        assertThrows(IllegalArgumentException.class, () -> Formation.offset("column", 5, 2, 0.0F));
    }

    @Test
    void rejectsNonFiniteYaw() {
        assertThrows(IllegalArgumentException.class,
                () -> Formation.offset("fan", 0, 1, Float.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> Formation.offset("fan", 0, 1, Float.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class,
                () -> Formation.offset("fan", 0, 1, Float.NEGATIVE_INFINITY));
    }

    private static void assertOffset(double x, double z, Offset offset) {
        assertEquals(x, offset.x(), EPSILON);
        assertEquals(z, offset.z(), EPSILON);
    }
}
