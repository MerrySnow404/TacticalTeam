package com.merrysnow.tacticalteam.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Roster {

    public record Maid(UUID id, UUID owner, String group) {
    }

    public record Team(UUID id, UUID leader, List<UUID> players, List<Maid> maids, String formation, int badges) {
    }

    public record Invite(UUID team, long until) {
    }

    private static final String OK = "ok";
    private static final long INVITE_TICKS = 600L;
    private static final int MAX_PLAYERS = 4;
    private static final int MAX_MAIDS_PER_PLAYER = 3;
    private static final int MAX_MAIDS = 12;
    private static final int MAX_BADGES = 7;
    private static final Set<String> GROUPS = Set.of("dawn", "dusk");
    private static final Set<String> FORMATIONS = Set.of("fan", "row", "column");

    private final Map<UUID, Team> teams = new LinkedHashMap<>();
    private final Map<UUID, UUID> playerTeams = new HashMap<>();
    private final Map<UUID, UUID> maidTeams = new HashMap<>();
    private final Map<UUID, Invite> invitations = new HashMap<>();

    public Roster() {
    }

    public synchronized List<Team> teams() {
        return List.copyOf(teams.values());
    }

    public synchronized Team team(UUID player) {
        return player == null ? null : findTeam(player);
    }

    public synchronized Invite invitation(UUID player, long now) {
        if (player == null) {
            return null;
        }
        Invite invite = invitations.get(player);
        if (invite == null) {
            return null;
        }
        if (now >= invite.until() || !teams.containsKey(invite.team()) || playerTeams.containsKey(player)) {
            invitations.remove(player);
            return null;
        }
        return invite;
    }

    public synchronized boolean restore(Team team) {
        if (team == null || team.id() == null || team.leader() == null
                || team.players() == null || team.maids() == null) {
            return false;
        }
        if (teams.containsKey(team.id())) {
            return false;
        }
        List<UUID> players = team.players();
        if (players.isEmpty() || players.size() > MAX_PLAYERS) {
            return false;
        }
        int badges = team.badges();
        if (badges < 0 || badges > MAX_BADGES || (badges & ~MAX_BADGES) != 0) {
            return false;
        }
        String formation = team.formation() == null ? "fan" : team.formation();
        if (!FORMATIONS.contains(formation)) {
            return false;
        }

        Set<UUID> playerSet = new HashSet<>();
        for (UUID player : players) {
            if (player == null || !playerSet.add(player) || playerTeams.containsKey(player)) {
                return false;
            }
        }
        if (!playerSet.contains(team.leader())) {
            return false;
        }

        List<Maid> maids = team.maids();
        if (maids.size() > MAX_MAIDS) {
            return false;
        }
        Set<UUID> maidIds = new HashSet<>();
        Map<UUID, Integer> ownerCounts = new HashMap<>();
        List<Maid> normalizedMaids = new ArrayList<>(maids.size());
        for (Maid maid : maids) {
            if (maid == null || maid.id() == null || maid.owner() == null) {
                return false;
            }
            String group = maid.group() == null ? "dawn" : maid.group();
            if (!GROUPS.contains(group)) {
                return false;
            }
            if (!maidIds.add(maid.id()) || maidTeams.containsKey(maid.id())) {
                return false;
            }
            if (!playerSet.contains(maid.owner())) {
                return false;
            }
            int count = ownerCounts.merge(maid.owner(), 1, Integer::sum);
            if (count > MAX_MAIDS_PER_PLAYER) {
                return false;
            }
            normalizedMaids.add(new Maid(maid.id(), maid.owner(), group));
        }

        Team stored = new Team(team.id(), team.leader(), List.copyOf(players),
                List.copyOf(normalizedMaids), formation, badges);
        teams.put(stored.id(), stored);
        for (UUID player : players) {
            playerTeams.put(player, stored.id());
        }
        for (Maid maid : normalizedMaids) {
            maidTeams.put(maid.id(), stored.id());
        }
        return true;
    }

    public synchronized String create(UUID actor) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (playerTeams.containsKey(actor)) {
            return "already_in_team";
        }
        UUID id;
        do {
            id = UUID.randomUUID();
        } while (teams.containsKey(id));
        Team team = new Team(id, actor, List.of(actor), List.of(), "fan", 0);
        teams.put(id, team);
        playerTeams.put(actor, id);
        invitations.remove(actor);
        return OK;
    }

    public synchronized String invite(UUID actor, UUID target, long now) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (target == null || target.equals(actor)) {
            return "invalid_target";
        }
        Team team = findTeam(actor);
        if (team == null) {
            return "not_in_team";
        }
        if (!team.leader().equals(actor)) {
            return "not_leader";
        }
        if (playerTeams.containsKey(target)) {
            return "target_in_team";
        }
        if (team.players().size() >= MAX_PLAYERS) {
            return "team_full";
        }
        invitations.put(target, new Invite(team.id(), now + INVITE_TICKS));
        return OK;
    }

    public synchronized String decline(UUID actor, long now) {
        if (actor == null) {
            return "invalid_actor";
        }
        Invite invite = invitations.get(actor);
        if (invite == null) {
            return "no_invite";
        }
        if (now >= invite.until()) {
            invitations.remove(actor);
            return "invite_expired";
        }
        if (playerTeams.containsKey(actor)) {
            invitations.remove(actor);
            return "already_in_team";
        }
        invitations.remove(actor);
        return OK;
    }

    public synchronized String accept(UUID actor, UUID teamId, long now) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (teamId == null) {
            return "invalid_team";
        }
        if (playerTeams.containsKey(actor)) {
            return "already_in_team";
        }
        Invite invite = invitations.get(actor);
        if (invite == null) {
            return "no_invite";
        }
        if (!teamId.equals(invite.team())) {
            return "invite_mismatch";
        }
        if (now >= invite.until()) {
            invitations.remove(actor);
            return "invite_expired";
        }
        Team team = teams.get(teamId);
        if (team == null) {
            invitations.remove(actor);
            return "no_invite";
        }
        if (team.players().size() >= MAX_PLAYERS) {
            return "team_full";
        }
        List<UUID> players = new ArrayList<>(team.players());
        players.add(actor);
        teams.put(teamId, new Team(team.id(), team.leader(), List.copyOf(players),
                team.maids(), team.formation(), team.badges()));
        playerTeams.put(actor, teamId);
        invitations.remove(actor);
        return OK;
    }

    public synchronized String manage(UUID actor, String action, UUID target) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (action == null) {
            return "invalid_action";
        }
        Team team = findTeam(actor);
        if (team == null) {
            return "not_in_team";
        }
        boolean leader = team.leader().equals(actor);
        switch (action) {
            case "transfer" -> {
                if (!leader) {
                    return "not_leader";
                }
                if (target == null || target.equals(actor)) {
                    return "invalid_target";
                }
                if (!team.players().contains(target)) {
                    return "target_not_member";
                }
                teams.put(team.id(), new Team(team.id(), target, team.players(),
                        team.maids(), team.formation(), team.badges()));
                revokeInvites(team.id());
                return OK;
            }
            case "kick" -> {
                if (!leader) {
                    return "not_leader";
                }
                if (target == null || target.equals(actor)) {
                    return "invalid_target";
                }
                if (!team.players().contains(target)) {
                    return "target_not_member";
                }
                removeMember(team, target);
                return OK;
            }
            case "leave" -> {
                if (leader) {
                    return "leader_must_transfer_or_disband";
                }
                removeMember(team, actor);
                return OK;
            }
            case "disband" -> {
                if (!leader) {
                    return "not_leader";
                }
                teams.remove(team.id());
                for (UUID player : team.players()) {
                    playerTeams.remove(player);
                }
                for (Maid maid : team.maids()) {
                    maidTeams.remove(maid.id());
                }
                revokeInvites(team.id());
                return OK;
            }
            default -> {
                return "invalid_action";
            }
        }
    }

    public synchronized String bind(UUID actor, UUID maid, UUID actualOwner, boolean reachable) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (maid == null) {
            return "invalid_maid";
        }
        if (!actor.equals(actualOwner)) {
            return "not_owner";
        }
        Team team = findTeam(actor);
        if (team == null) {
            return "not_in_team";
        }
        if (!reachable) {
            return "unreachable";
        }
        if (maidTeams.containsKey(maid)) {
            return "maid_already_bound";
        }
        long owned = 0;
        for (Maid current : team.maids()) {
            if (current.owner().equals(actor)) {
                owned++;
            }
        }
        if (owned >= MAX_MAIDS_PER_PLAYER) {
            return "maid_limit";
        }
        List<Maid> maids = new ArrayList<>(team.maids());
        maids.add(new Maid(maid, actor, "dawn"));
        teams.put(team.id(), new Team(team.id(), team.leader(), team.players(),
                List.copyOf(maids), team.formation(), team.badges()));
        maidTeams.put(maid, team.id());
        return OK;
    }

    public synchronized String unbind(UUID actor, UUID maid) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (maid == null) {
            return "invalid_maid";
        }
        Team team = findTeam(actor);
        if (team == null) {
            return "not_in_team";
        }
        Maid bound = findMaid(team, maid);
        if (bound == null) {
            return "not_bound";
        }
        if (!bound.owner().equals(actor)) {
            return "not_owner";
        }
        List<Maid> maids = new ArrayList<>(team.maids());
        maids.remove(bound);
        teams.put(team.id(), new Team(team.id(), team.leader(), team.players(),
                List.copyOf(maids), team.formation(), team.badges()));
        maidTeams.remove(maid);
        return OK;
    }

    public synchronized String group(UUID actor, UUID maid, String group) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (maid == null) {
            return "invalid_maid";
        }
        if (group == null || !GROUPS.contains(group)) {
            return "invalid_group";
        }
        Team team = findTeam(actor);
        if (team == null) {
            return "not_in_team";
        }
        Maid bound = findMaid(team, maid);
        if (bound == null) {
            return "not_bound";
        }
        if (!bound.owner().equals(actor)) {
            return "not_owner";
        }
        List<Maid> maids = new ArrayList<>(team.maids());
        maids.set(maids.indexOf(bound), new Maid(bound.id(), bound.owner(), group));
        teams.put(team.id(), new Team(team.id(), team.leader(), team.players(),
                List.copyOf(maids), team.formation(), team.badges()));
        return OK;
    }

    public synchronized String formation(UUID actor, String value) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (value == null || !FORMATIONS.contains(value)) {
            return "invalid_formation";
        }
        Team team = findTeam(actor);
        if (team == null) {
            return "not_in_team";
        }
        if (!team.leader().equals(actor)) {
            return "not_leader";
        }
        teams.put(team.id(), new Team(team.id(), team.leader(), team.players(),
                team.maids(), value, team.badges()));
        return OK;
    }

    public synchronized boolean reconcile(UUID maid, UUID actualOwner) {
        if (maid == null) {
            return false;
        }
        UUID teamId = maidTeams.get(maid);
        if (teamId == null) {
            return false;
        }
        Team team = teams.get(teamId);
        if (team == null) {
            maidTeams.remove(maid);
            return false;
        }
        Maid bound = findMaid(team, maid);
        if (bound == null) {
            maidTeams.remove(maid);
            return false;
        }
        if (bound.owner().equals(actualOwner)) {
            return false;
        }
        List<Maid> maids = new ArrayList<>(team.maids());
        maids.remove(bound);
        teams.put(team.id(), new Team(team.id(), team.leader(), team.players(),
                List.copyOf(maids), team.formation(), team.badges()));
        maidTeams.remove(maid);
        return true;
    }

    public synchronized boolean award(UUID player, int bit) {
        if (player == null || (bit != 1 && bit != 2 && bit != 4)) {
            return false;
        }
        Team team = findTeam(player);
        if (team == null || (team.badges() & bit) != 0) {
            return false;
        }
        teams.put(team.id(), new Team(team.id(), team.leader(), team.players(),
                team.maids(), team.formation(), team.badges() | bit));
        return true;
    }

    public synchronized List<UUID> select(UUID actor, String scope, UUID specific, boolean movement) {
        if (actor == null || scope == null) {
            return List.of();
        }
        Team team = findTeam(actor);
        if (team == null) {
            return List.of();
        }
        boolean wholeTeam = team.leader().equals(actor) && movement;
        if ("one".equals(scope)) {
            if (specific == null) {
                return List.of();
            }
            Maid maid = findMaid(team, specific);
            if (maid == null || (!wholeTeam && !maid.owner().equals(actor))) {
                return List.of();
            }
            return List.of(maid.id());
        }
        if (!"all".equals(scope) && !"dawn".equals(scope) && !"dusk".equals(scope)) {
            return List.of();
        }
        List<UUID> selected = new ArrayList<>();
        for (Maid maid : team.maids()) {
            if (!wholeTeam && !maid.owner().equals(actor)) {
                continue;
            }
            if (("dawn".equals(scope) || "dusk".equals(scope)) && !scope.equals(maid.group())) {
                continue;
            }
            selected.add(maid.id());
        }
        return List.copyOf(selected);
    }

    private Team findTeam(UUID player) {
        UUID teamId = playerTeams.get(player);
        return teamId == null ? null : teams.get(teamId);
    }

    private static Maid findMaid(Team team, UUID maid) {
        for (Maid candidate : team.maids()) {
            if (candidate.id().equals(maid)) {
                return candidate;
            }
        }
        return null;
    }

    private void removeMember(Team team, UUID member) {
        List<UUID> players = new ArrayList<>(team.players());
        players.remove(member);
        List<Maid> maids = new ArrayList<>();
        for (Maid maid : team.maids()) {
            if (maid.owner().equals(member)) {
                maidTeams.remove(maid.id());
            } else {
                maids.add(maid);
            }
        }
        playerTeams.remove(member);
        teams.put(team.id(), new Team(team.id(), team.leader(), List.copyOf(players),
                List.copyOf(maids), team.formation(), team.badges()));
    }

    private void revokeInvites(UUID teamId) {
        invitations.values().removeIf(invite -> invite.team().equals(teamId));
    }
}
