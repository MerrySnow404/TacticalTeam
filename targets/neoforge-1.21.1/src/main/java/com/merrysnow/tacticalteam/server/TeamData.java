package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.Roster;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public final class TeamData extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FILE_ID = "tacticalteam_roster";
    private static final int SCHEMA = 1;

    private final Roster roster = new Roster();
    private final CompoundTag extra = new CompoundTag();
    private CompoundTag foreignData;
    private final ActionStats stats = new ActionStats(this);

    ActionStats stats() { return stats; }

    public TeamData() {
    }

    public static TeamData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TeamData::new, TeamData::load), FILE_ID);
    }

    public Roster roster() {
        return this.roster;
    }

    /**
     * Mutable auxiliary data stored with the roster. Callers must call {@link #setDirty()} after modifying it.
     */
    public CompoundTag extra() {
        return this.extra;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        if (this.foreignData != null) {
            LOGGER.warn("Refusing to overwrite {} saved by a newer schema", FILE_ID);
            return this.foreignData.copy();
        }

        tag.putInt("schema", SCHEMA);
        ListTag teams = new ListTag();
        for (Roster.Team team : this.roster.teams()) {
            teams.add(writeTeam(team));
        }
        tag.put("teams", teams);
        tag.put("extra", this.extra.copy());
        return tag;
    }

    private static TeamData load(CompoundTag tag, HolderLookup.Provider registries) {
        TeamData data = new TeamData();
        int schema = tag.contains("schema", Tag.TAG_INT) ? tag.getInt("schema") : SCHEMA;
        if (schema > SCHEMA) {
            LOGGER.warn("{} uses schema {} but this version supports {}; preserving it unchanged", FILE_ID, schema, SCHEMA);
            data.foreignData = tag.copy();
            return data;
        }
        if (schema < SCHEMA) {
            LOGGER.warn("{} uses schema {} but this version expects {}; loading readable entries", FILE_ID, schema, SCHEMA);
        }

        data.extra.merge(tag.getCompound("extra"));
        ListTag teams = tag.getList("teams", Tag.TAG_COMPOUND);
        for (int i = 0; i < teams.size(); i++) {
            CompoundTag teamTag = teams.getCompound(i);
            try {
                Roster.Team team = readTeam(teamTag);
                if (!data.roster.restore(team)) {
                    LOGGER.warn("Skipping roster team {} at index {}: restore rejected it", team.id(), i);
                }
            } catch (RuntimeException exception) {
                LOGGER.warn("Skipping malformed roster team at index {}", i, exception);
            }
        }
        return data;
    }

    private static CompoundTag writeTeam(Roster.Team team) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", team.id());
        tag.putUUID("leader", team.leader());

        ListTag players = new ListTag();
        for (UUID player : team.players()) {
            players.add(NbtUtils.createUUID(player));
        }
        tag.put("players", players);

        ListTag maids = new ListTag();
        for (Roster.Maid maid : team.maids()) {
            CompoundTag maidTag = new CompoundTag();
            maidTag.putUUID("id", maid.id());
            maidTag.putUUID("owner", maid.owner());
            maidTag.putString("group", maid.group() == null ? "dawn" : maid.group());
            maids.add(maidTag);
        }
        tag.put("maids", maids);

        tag.putString("formation", team.formation() == null ? "fan" : team.formation());
        tag.putInt("badges", team.badges());
        return tag;
    }

    private static Roster.Team readTeam(CompoundTag tag) {
        UUID id = requireUuid(tag, "id");
        UUID leader = requireUuid(tag, "leader");

        List<UUID> players = new ArrayList<>();
        ListTag playersTag = tag.getList("players", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < playersTag.size(); i++) {
            players.add(NbtUtils.loadUUID(playersTag.get(i)));
        }

        List<Roster.Maid> maids = new ArrayList<>();
        ListTag maidsTag = tag.getList("maids", Tag.TAG_COMPOUND);
        for (int i = 0; i < maidsTag.size(); i++) {
            CompoundTag maidTag = maidsTag.getCompound(i);
            maids.add(new Roster.Maid(
                    requireUuid(maidTag, "id"),
                    requireUuid(maidTag, "owner"),
                    maidTag.contains("group", Tag.TAG_STRING) ? maidTag.getString("group") : "dawn"));
        }

        String formation = tag.contains("formation", Tag.TAG_STRING) ? tag.getString("formation") : "fan";
        return new Roster.Team(id, leader, players, maids, formation, tag.getInt("badges"));
    }

    private static UUID requireUuid(CompoundTag tag, String key) {
        if (!tag.hasUUID(key)) {
            throw new IllegalArgumentException("Missing or invalid UUID '" + key + "'");
        }
        return tag.getUUID(key);
    }
}
