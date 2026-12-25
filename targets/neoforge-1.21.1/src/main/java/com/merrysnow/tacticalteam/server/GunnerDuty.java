package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.Roster;
import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.server.LimitlessVehicle.Gun;
import com.merrysnow.tacticalteam.server.LimitlessVehicle.Seat;
import com.merrysnow.tacticalteam.server.LimitlessVehicle.Station;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;

public final class GunnerDuty {
    private static final String ROLES = "crewRoles";
    private static final Map<UUID, Post> POSTS = new HashMap<>();

    private GunnerDuty() {}

    static boolean enabled() {
        return TacticalTeamNeoForge121.GUNNERS.get() && ModList.get().isLoaded("ywzj_vehicle");
    }

    private static final class Post {
        final EntityMaid maid;
        final Entity vehicle;
        final UUID owner;
        final UUID team;
        final Seat seat;
        final Station station;
        final Gun gun;
        final GunnerRules.Permit permit = new GunnerRules.Permit();
        UUID requester;
        boolean retiring;
        int lastShot = -100;
        boolean empty;

        boolean grant(String token) {
            if (!permit.grant(token)) return false;
            Comms.report(maid, RadioCue.ARMED);
            return true;
        }

        Post(EntityMaid maid, UUID team, Seat seat, Station station) {
            this.maid = maid;
            this.team = team;
            this.vehicle = maid.getVehicle();
            this.owner = maid.getOwnerUUID();
            this.seat = seat;
            this.station = station;
            this.gun = station.tacticalteam$gun();
        }

        void stop() {
            boolean allowed = permit.allowed();
            permit.stop();
            if (allowed && !maid.isRemoved() && maid.isAlive()) Comms.report(maid, RadioCue.CEASE);
            lastShot = -100;
        }

        boolean seated() {
            return !maid.isRemoved() && !vehicle.isRemoved() && maid.getVehicle() == vehicle
                    && seat.tacticalteam$occupant() == maid.getId() && seat.tacticalteam$part() == station
                    && ((LimitlessVehicle) vehicle).tacticalteam$seats().contains(seat);
        }

        boolean valid(ServerPlayer driver) {
            if (retiring || requester != null || !enabled() || !seated() || driver == null
                    || !owner.equals(driver.getUUID()) || !eligible(driver, maid, vehicle)
                    || station.tacticalteam$operator() != maid || station.tacticalteam$gun() != gun
                    || qualified((LimitlessVehicle) vehicle, seat) != station) return false;
            TeamData data = TeamData.get(driver.serverLevel().getServer());
            Roster.Team current = data.roster().team(owner);
            return current != null && current.id().equals(team) && bound(current, owner, maid.getUUID())
                    && GunnerRules.priority(role(data, team, owner, maid.getUUID())) > 0;
        }
    }

    private static boolean bound(Roster.Team team, UUID owner, UUID maid) {
        return team != null && team.maids().stream().anyMatch(ref -> ref.id().equals(maid) && ref.owner().equals(owner));
    }

    private static String role(TeamData data, UUID team, UUID owner, UUID maid) {
        return GunnerRules.preference(data.extra().getCompound(ROLES).getCompound(maid.toString()), team, owner);
    }

    static void prune(TeamData data) {
        CompoundTag roles = data.extra().getCompound(ROLES);
        for (String key : List.copyOf(roles.getAllKeys())) {
            CompoundTag entry = roles.getCompound(key);
            if (entry.hasUUID("owner") && entry.hasUUID("team")) {
                UUID owner = entry.getUUID("owner");
                Roster.Team team = data.roster().team(owner);
                if (team != null && team.id().equals(entry.getUUID("team")) && team.maids().stream()
                        .anyMatch(m -> m.id().toString().equals(key) && owner.equals(m.owner()))) continue;
            }
            roles.remove(key);
            data.setDirty();
            for (Post post : POSTS.values()) if (post.maid.getUUID().toString().equals(key)) {
                post.stop();
                post.retiring = true;
            }
        }
    }

    static String apply(ServerPlayer player, String action, UUID id, String value) {
        UUID owner = player.getUUID();
        if ("cease_all".equals(action)) {
            for (Post post : POSTS.values()) if (post.owner.equals(owner)) post.stop();
            return "ok";
        }
        MinecraftServer server = player.serverLevel().getServer();
        TeamData data = TeamData.get(server);
        Roster.Team team = data.roster().team(owner);
        if (!bound(team, owner, id)) return "not_owner";
        Post post = POSTS.get(id);
        if ("cease".equals(action)) {
            if (post != null && owner.equals(post.owner)) post.stop();
            return "ok";
        }
        if (!enabled()) return "crew_disabled";
        if (!(player.serverLevel().getEntity(id) instanceof EntityMaid maid) || !maid.isTame()
                || !owner.equals(maid.getOwnerUUID())) return "not_owner";
        if ("crew_role".equals(action)) {
            if (!"passenger".equals(value) && GunnerRules.priority(value) == 0) return "invalid_action";
            if (role(data, team.id(), owner, id).equals(value)) return "ok";
            CompoundTag roles = data.extra().getCompound(ROLES);
            if ("passenger".equals(value)) roles.remove(id.toString());
            else {
                CompoundTag tag = new CompoundTag();
                tag.putUUID("team", team.id());
                tag.putUUID("owner", owner);
                tag.putString("role", value);
                roles.put(id.toString(), tag);
            }
            data.extra().put(ROLES, roles);
            data.setDirty();
            if (post != null) {
                post.stop();
                post.retiring = true;
            }
            return "ok";
        }
        if (!(player.getControlledVehicle() instanceof LimitlessVehicle)) return "driver_required";
        if (post == null) return "no_station";
        if (!post.valid(player)) return "station_invalid";
        if (!Orders.guarding(server, team.id(), owner, id)) return "guard_required";
        return post.grant(value) ? "ok" : "stale_station";
    }

    static void guard(ServerPlayer actor, UUID maid, boolean guard) {
        Post post = POSTS.get(maid);
        if (post == null || !actor.getUUID().equals(post.owner)) return;
        if (guard && post.valid(actor)) post.grant(post.permit.token());
        else post.stop();
    }

    public static void invalidate(Entity entity) {
        for (Post post : POSTS.values()) {
            if (post.maid == entity || post.vehicle == entity || post.owner.equals(entity.getUUID())) {
                post.stop();
                post.retiring = true;
            }
        }
    }

    static boolean onStation(EntityMaid maid) {
        Post post = POSTS.get(maid.getUUID());
        return post != null && post.seated();
    }

    static void retireAll() {
        for (Post post : POSTS.values()) {
            post.stop();
            post.retiring = true;
        }
    }

    static void clear() { POSTS.clear(); }

    private static Station qualified(LimitlessVehicle custom, Seat seat) {
        if (!custom.tacticalteam$usable() || custom instanceof LimitlessVehicle.Aircraft
                || custom instanceof LimitlessVehicle.Vessel || custom.tacticalteam$seats().getFirst() == seat
                || !(seat.tacticalteam$part() instanceof Station station) || !station.tacticalteam$valid()) return null;
        Gun gun = station.tacticalteam$gun();
        return gun != null && GunnerRules.matches(custom.tacticalteam$model(), station.tacticalteam$partId(),
                gun.tacticalteam$id(station)) ? station : null;
    }

    private static boolean eligible(ServerPlayer driver, EntityMaid maid, Entity vehicle) {
        MinecraftServer server = driver.serverLevel().getServer();
        return driver.getControlledVehicle() == vehicle && vehicle.getControllingPassenger() == driver
                && driver.isAlive() && !driver.isRemoved() && !driver.isSpectator() && vehicle.isAlive()
                && server.getPlayerList().getPlayer(driver.getUUID()) == driver && maid.level() == driver.level()
                && maid.isAlive() && !maid.isRemoved() && maid.isTame() && driver.getUUID().equals(maid.getOwnerUUID())
                && !maid.isMaidInSittingPose() && !maid.isSleeping() && !maid.isLeashed()
                && !Downed.isDown(server, driver.getUUID()) && !Downed.isDown(server, maid.getUUID())
                && !Aid.busy(server, maid.getUUID()) && Orders.following(server, maid.getUUID());
    }

    public static Seat boardingSeat(Entity rider, Entity vehicle) {
        if (!(vehicle instanceof LimitlessVehicle custom) || !enabled() || !(rider instanceof EntityMaid maid)
                || !(vehicle.getControllingPassenger() instanceof ServerPlayer driver) || !eligible(driver, maid, vehicle)) return null;
        TeamData data = TeamData.get(driver.serverLevel().getServer());
        Roster.Team team = data.roster().team(driver.getUUID());
        if (!bound(team, driver.getUUID(), maid.getUUID())) return null;
        int priority = GunnerRules.priority(role(data, team.id(), driver.getUUID(), maid.getUUID()));
        if (priority == 0) return null;
        boolean before = true;
        for (Roster.Maid ref : team.maids()) {
            if (ref.id().equals(maid.getUUID())) { before = false; continue; }
            if (!ref.owner().equals(driver.getUUID())) continue;
            int other = GunnerRules.priority(role(data, team.id(), ref.owner(), ref.id()));
            if (other < priority || other == priority && !before) continue;
            if (driver.serverLevel().getEntity(ref.id()) instanceof EntityMaid candidate
                    && (!candidate.isPassenger() || candidate.getVehicle() == vehicle)
                    && eligible(driver, candidate, vehicle)) return null;
        }
        for (Object raw : custom.tacticalteam$seats()) {
            if (raw instanceof Seat seat && seat.tacticalteam$occupant() == -1 && qualified(custom, seat) != null
                    && seat.tacticalteam$part().tacticalteam$operator() == null) return seat;
        }
        return null;
    }

    static void tick(MinecraftServer server) {
        for (Post post : List.copyOf(POSTS.values())) {
            if (!post.seated()) {
                POSTS.remove(post.maid.getUUID());
                continue;
            }
            ServerPlayer driver = server.getPlayerList().getPlayer(post.owner);
            if (!post.valid(driver)) {
                if (!post.retiring) { post.stop(); post.retiring = true; }
                if (yieldStation(post)) {
                    POSTS.remove(post.maid.getUUID());
                    ServerPlayer requester = post.requester == null ? null : server.getPlayerList().getPlayer(post.requester);
                    if (requester != null && requester.getVehicle() == post.vehicle) {
                        LimitlessVehicle view = (LimitlessVehicle) post.vehicle;
                        view.tacticalteam$move(requester, view.tacticalteam$seats().indexOf(post.seat));
                    }
                }
                continue;
            }
            if (!Orders.guarding(server, post.team, post.owner, post.maid.getUUID()) && post.permit.allowed()) post.stop();
            if (post.permit.allowed() && GunnerFire.step(post.maid, post.station, post.gun)) {
                if (server.getTickCount() - post.lastShot > 100) Comms.report(post.maid, RadioCue.FIRING);
                post.lastShot = server.getTickCount();
            }
            boolean empty = post.permit.allowed() && post.gun.tacticalteam$ammo() <= 0;
            if (empty && !post.empty) Comms.report(post.maid, RadioCue.EMPTY);
            post.empty = empty;
        }
        if (!enabled()) return;
        TeamData data = TeamData.get(server);
        for (ServerPlayer owner : server.getPlayerList().getPlayers()) {
            Entity vehicle = owner.getControlledVehicle();
            if (!(vehicle instanceof LimitlessVehicle view) || !view.tacticalteam$usable()) continue;
            Roster.Team team = data.roster().team(owner.getUUID());
            if (team == null) continue;
            for (Entity entity : List.copyOf(vehicle.getPassengers())) {
                if (!(entity instanceof EntityMaid maid) || POSTS.containsKey(maid.getUUID())
                        || !bound(team, owner.getUUID(), maid.getUUID()) || !eligible(owner, maid, vehicle)) continue;
                Seat current = occupied(view, maid);
                if (current == null) continue;
                if (current.tacticalteam$passengerSeat()) {
                    Seat target = boardingSeat(maid, vehicle);
                    if (target == null || !view.tacticalteam$move(maid, view.tacticalteam$seats().indexOf(target))) continue;
                    current = occupied(view, maid);
                    if (current != target) continue;
                }
                Station station = qualified(view, current);
                if (station != null && station.tacticalteam$operator() == maid) {
                    Post post = new Post(maid, team.id(), current, station);
                    POSTS.put(maid.getUUID(), post);
                    if (!post.valid(owner)) post.retiring = true;
                    else Comms.report(maid, RadioCue.STANDBY);
                }
            }
        }
    }

    private static Seat occupied(LimitlessVehicle vehicle, Entity rider) {
        for (Object raw : vehicle.tacticalteam$seats()) {
            if (raw instanceof Seat seat && seat.tacticalteam$occupant() == rider.getId()) return seat;
        }
        return null;
    }

    public static void requestSeat(ServerPlayer player, Entity vehicle, int index) {
        if (player.getVehicle() != vehicle || !(vehicle instanceof LimitlessVehicle view) || index <= 0
                || index >= view.tacticalteam$seats().size() || player.isSpectator() || !player.isAlive()) return;
        for (Post post : List.copyOf(POSTS.values())) {
            if (post.vehicle != vehicle || post.seat != view.tacticalteam$seats().get(index) || !post.seated()) continue;
            if (post.requester != null && !post.requester.equals(player.getUUID())) return;
            post.stop();
            if (post.requester == null) Comms.report(post.maid, RadioCue.YIELDING);
            post.requester = player.getUUID();
            post.retiring = true;
            if (yieldStation(post)) POSTS.remove(post.maid.getUUID());
            else player.displayClientMessage(Component.literal(player.clientInformation().language().startsWith("zh_")
                    ? "已停火，暂无安全下车位置，等待让座" : "Cease fire. Waiting for a safe exit."), true);
            return;
        }
    }

    private static boolean yieldStation(Post post) {
        LimitlessVehicle view = (LimitlessVehicle) post.vehicle;
        for (int i = 1; i < view.tacticalteam$seats().size(); i++) {
            if (LimitlessVehicle.freePassenger(view.tacticalteam$seats().get(i)) && view.tacticalteam$move(post.maid, i)) return true;
        }
        return Movement.safeCrewExit(post.maid, post.vehicle);
    }

    static void describe(ServerPlayer viewer, Roster.Team team, Roster.Maid ref, CompoundTag row) {
        if (!enabled()) return;
        ServerLevel level = viewer.serverLevel();
        boolean mine = ref.owner().equals(viewer.getUUID());
        if (mine) row.putString("crewRole", role(TeamData.get(level.getServer()), team.id(), ref.owner(), ref.id()));
        if (!(level.getEntity(ref.id()) instanceof EntityMaid maid) || !(maid.getVehicle() instanceof LimitlessVehicle view)) return;
        Seat seat = occupied(view, maid);
        if (seat == null) return;
        row.putInt("seat", view.tacticalteam$seats().indexOf(seat));
        if (seat.tacticalteam$passengerSeat()) row.putString("duty", "passenger");
        Post post = POSTS.get(ref.id());
        if (post == null || !post.seated() || post.seat != seat) return;
        row.putString("duty", post.retiring ? "yielding" : !post.permit.allowed() ? "standby"
                : post.gun.tacticalteam$ammo() <= 0 ? "empty"
                : level.getServer().getTickCount() - post.lastShot < 10 ? "firing" : "armed");
        row.putBoolean("authorized", post.permit.allowed());
        if (mine && !post.retiring) row.putString("stationToken", post.permit.token());
    }
}
