package com.merrysnow.tacticalteam.server;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Optional views implemented by the vehicle mod's own classes when present. */
public interface LimitlessVehicle {
    List<?> tacticalteam$seats();
    boolean tacticalteam$usable();

    default String tacticalteam$model() { return ""; }
    default boolean tacticalteam$move(net.minecraft.world.entity.LivingEntity passenger, int index) { return false; }

    interface Station extends Part {
        Gun tacticalteam$gun();
        void tacticalteam$aim(Vec3 position);
        List<?> tacticalteam$rays();
        void tacticalteam$shoot(List<?> rays, net.minecraft.world.entity.LivingEntity operator);
    }
    interface Gun {
        String tacticalteam$id(Station station);
        int getRemainAmmo();
        boolean isCoolingDown();
        boolean isReloading();
        default int tacticalteam$ammo() { return getRemainAmmo(); }
        default boolean tacticalteam$ready() { return getRemainAmmo() > 0 && !isCoolingDown() && !isReloading(); }
    }
    interface GunData { String tacticalteam$weaponId(); }
    interface Ray {
        Vec3 tacticalteam$from();
        Vec3 tacticalteam$direction();
    }
    interface Aircraft {}
    interface Vessel {}
    interface Part {
        boolean tacticalteam$ordinary();
        String tacticalteam$partId();
        boolean tacticalteam$valid();
        net.minecraft.world.entity.LivingEntity tacticalteam$operator();
    }
    interface Seat {
        default Part tacticalteam$part() { return null; }
        int tacticalteam$occupant();
        boolean tacticalteam$passengerSeat();
    }

    enum Availability { UNAVAILABLE, NO_PASSENGER_SEAT, FULL, OPEN }

    static Vec3 boardingPoint(AABB hull, Vec3 from) {
        return new Vec3(Math.clamp(from.x, hull.minX, hull.maxX), Math.clamp(from.y, hull.minY, hull.maxY),
                Math.clamp(from.z, hull.minZ, hull.maxZ));
    }

    static boolean freePassenger(Object candidate) {
        return candidate instanceof Seat seat && seat.tacticalteam$passengerSeat()
                && seat.tacticalteam$occupant() == -1;
    }

    default Availability tacticalteam$availability(int driver) {
        if (!tacticalteam$usable()) return Availability.UNAVAILABLE;
        List<?> seats = tacticalteam$seats();
        if (seats.isEmpty() || !(seats.getFirst() instanceof Seat first)
                || first.tacticalteam$occupant() != driver) return Availability.UNAVAILABLE;
        boolean passenger = false;
        for (int i = 1; i < seats.size(); i++) {
            if (seats.get(i) instanceof Seat seat && seat.tacticalteam$passengerSeat()) {
                if (seat.tacticalteam$occupant() == -1) return Availability.OPEN;
                passenger = true;
            }
        }
        return passenger ? Availability.FULL : Availability.NO_PASSENGER_SEAT;
    }
}
