package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class BoatAccess {
    private static final Map<UUID, UUID> PERMITS = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> RELEASED = new ConcurrentHashMap<>();

    static void preventReboarding(EntityMaid maid, Entity vehicle) {
        if (vehicle instanceof LimitlessVehicle && vehicle.getControllingPassenger() instanceof Player driver
                && driver.getUUID().equals(maid.getOwnerUUID())) {
            RELEASED.put(maid.getUUID(), vehicle.getUUID());
        }
    }

    static void forget(Entity entity) {
        if (entity instanceof EntityMaid) RELEASED.remove(entity.getUUID());
        if (entity instanceof LimitlessVehicle) RELEASED.values().removeIf(entity.getUUID()::equals);
    }

    private BoatAccess() {
    }

    public static void permit(EntityMaid maid, Entity boat) {
        if (maid != null && boat != null) {
            PERMITS.put(maid.getUUID(), boat.getUUID());
        }
    }

    public static void clearPermit(EntityMaid maid, Entity boat) {
        if (maid != null && boat != null) {
            PERMITS.remove(maid.getUUID(), boat.getUUID());
        }
    }

    public static boolean supports(Entity vehicle) {
        return vehicle instanceof Boat || vehicle instanceof LimitlessVehicle;
    }

    public static boolean isBoat(Entity vehicle) {
        return vehicle instanceof Boat || vehicle instanceof LimitlessVehicle.Vessel;
    }

    static boolean callable(Entity vehicle) {
        if (!isBoat(vehicle) || !vehicle.isAlive() || vehicle.isRemoved() || vehicle.isVehicle()) return false;
        if (vehicle instanceof LimitlessVehicle custom) {
            return custom.tacticalteam$usable() && custom.tacticalteam$seats().stream().allMatch(
                    entry -> entry instanceof LimitlessVehicle.Seat seat && seat.tacticalteam$occupant() == -1);
        }
        return true;
    }

    public static boolean permitted(Entity rider, Entity vehicle) {
        return vehicle.getUUID().equals(PERMITS.get(rider.getUUID()));
    }

    public static boolean hasFreeSeat(Entity vehicle) {
        if (vehicle instanceof LimitlessVehicle custom) {
            return custom.tacticalteam$usable() && custom.tacticalteam$seats().stream().anyMatch(LimitlessVehicle::freePassenger);
        }
        if (!(vehicle instanceof Boat boat)) return false;
        int maxPassengers = boat instanceof ChestBoat ? 1 : 2;
        return boat.getPassengers().size() < maxPassengers;
    }

    static String waitReason(Entity vehicle, Player owner, EntityMaid maid) {
        if (!vehicle.isAlive() || owner.isRemoved() || !owner.isAlive() || owner.isSpectator()
                || owner.getVehicle() != vehicle || vehicle.getControllingPassenger() != owner) return "suspended";
        if (vehicle instanceof Boat) return hasFreeSeat(vehicle) ? null : "wait_seat";
        if (!(vehicle instanceof LimitlessVehicle custom)) return "suspended";
        if (airborne(vehicle)) return "wait_landing";
        if (GunnerDuty.boardingSeat(maid, vehicle) != null) return null;
        return switch (custom.tacticalteam$availability(owner.getId())) {
            case UNAVAILABLE -> "suspended";
            case NO_PASSENGER_SEAT -> "no_passenger_seat";
            case FULL -> "wait_seat";
            case OPEN -> null;
        };
    }

    static boolean airborne(Entity vehicle) {
        return vehicle instanceof LimitlessVehicle.Aircraft && !vehicle.onGround();
    }

    @SubscribeEvent
    public static void onEntityMount(EntityMountEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Entity mounting = event.getEntityMounting();
        Entity mounted = event.getEntityBeingMounted();
        if (!event.isMounting()) {
            GunnerDuty.invalidate(mounting);
            if (mounting instanceof Player && mounted instanceof LimitlessVehicle
                    && mounted.getControllingPassenger() == mounting) forget(mounted);
            return;
        }
        if (!(mounting instanceof EntityMaid maid) || !supports(mounted)) return;
        if (mounted.getUUID().equals(RELEASED.get(maid.getUUID())) && !permitted(maid, mounted)) {
            event.setCanceled(true);
            return;
        }
        UUID ownerId = maid.isTame() ? maid.getOwnerUUID() : null;
        if (ownerId == null || !isBound(level, maid.getUUID(), ownerId)) {
            return;
        }
        if (authorized(maid, mounted, ownerId)) {
            return;
        }
        event.setCanceled(true);
    }

    private static boolean authorized(EntityMaid maid, Entity boat, UUID ownerId) {
        return permitted(maid, boat) && boat.getControllingPassenger() instanceof Player player
                && ownerId.equals(player.getUUID()) && waitReason(boat, player, maid) == null;
    }

    private static boolean isBound(ServerLevel level, UUID maidId, UUID ownerId) {
        Roster.Team team = TeamData.get(level.getServer()).roster().team(ownerId);
        return team != null && team.maids().stream().anyMatch(maid -> maid.id().equals(maidId) && maid.owner().equals(ownerId));
    }
}
