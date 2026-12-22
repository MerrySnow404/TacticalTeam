package com.merrysnow.tacticalteam.server;

import static com.merrysnow.tacticalteam.server.LimitlessVehicle.Availability.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class BoatAccessRulesTest {
    private record Seat(int tacticalteam$occupant, boolean tacticalteam$passengerSeat) implements LimitlessVehicle.Seat {}
    private record Vehicle(boolean tacticalteam$usable, List<?> tacticalteam$seats) implements LimitlessVehicle {}
    private static final Seat DRIVER = new Seat(1, false);
    private static final Seat OPERATOR = new Seat(-1, false);
    private static final Seat OPEN_SEAT = new Seat(-1, true);

    @Test void skipsOperatorEvenWhenItIsFirstFree() {
        var seats = List.of(DRIVER, OPERATOR, OPEN_SEAT);
        assertEquals(OPEN, new Vehicle(true, seats).tacticalteam$availability(1));
        assertSame(OPEN_SEAT, seats.stream().filter(LimitlessVehicle::freePassenger).findFirst().orElseThrow());
        assertFalse(LimitlessVehicle.freePassenger(new Object()));
    }

    @Test void driverOnlyAndOperatorOnlyAreNotFullPassengerCompartments() {
        assertEquals(NO_PASSENGER_SEAT, new Vehicle(true, List.of(DRIVER)).tacticalteam$availability(1));
        assertEquals(NO_PASSENGER_SEAT, new Vehicle(true, List.of(DRIVER, OPERATOR)).tacticalteam$availability(1));
        assertEquals(FULL, new Vehicle(true, List.of(DRIVER, OPERATOR, new Seat(3, true))).tacticalteam$availability(1));
    }

    @Test void unavailableOrWrongDriverCannotBoard() {
        assertEquals(UNAVAILABLE, new Vehicle(false, List.of(DRIVER, OPEN_SEAT)).tacticalteam$availability(1));
        assertEquals(UNAVAILABLE, new Vehicle(true, List.of()).tacticalteam$availability(1));
        assertEquals(UNAVAILABLE, new Vehicle(true, List.of(DRIVER, OPEN_SEAT)).tacticalteam$availability(2));
    }

    @Test void approachTargetsNearestHullFaceNotVehicleOrigin() {
        var hull = new AABB(-3, 0, -9, 3, 4, 9);
        assertEquals(new Vec3(3, 1, 7), LimitlessVehicle.boardingPoint(hull, new Vec3(5, 1, 7)));
        assertEquals(new Vec3(-3, 4, -9), LimitlessVehicle.boardingPoint(hull, new Vec3(-4, 9, -12)));
    }
}
