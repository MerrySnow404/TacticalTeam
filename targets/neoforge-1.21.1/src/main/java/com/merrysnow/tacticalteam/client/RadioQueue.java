package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.core.RadioCue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

final class RadioQueue {
    private final List<CompoundTag> pending = new ArrayList<>();
    private static final Comparator<CompoundTag> ORDER = Comparator
            .comparingInt((CompoundTag t) -> t.getInt("priority")).reversed().thenComparingLong(t -> t.getLong("seq"));
    private long seen;
    private String session = "";
    private CompoundTag live;
    private long until;

    long until() { return until; }

    void reset() {
        session = "";
        seen = until = 0;
        live = null;
        pending.clear();
    }

    void accept(CompoundTag packet, Predicate<RadioCue> enabled) {
        String next = packet.getString("commSession");
        if (!session.equals(next)) {
            reset();
            session = next;
        }
        var incoming = new ArrayList<CompoundTag>();
        for (Tag tag : packet.getList("comm", Tag.TAG_COMPOUND)) {
            var line = (CompoundTag) tag;
            if (line.getLong("seq") > seen) incoming.add(line);
        }
        incoming.sort(Comparator.comparingLong(t -> t.getLong("seq")));
        for (var line : incoming) {
            seen = line.getLong("seq");
            RadioCue cue = RadioCue.find(line.getString("category"));
            if (cue == null || line.getLong("until") <= packet.getLong("now")) continue;
            pending.removeIf(old -> supersedes(line, old));
            if (live != null && supersedes(line, live)) live = null;
            if (!enabled.test(cue)) continue;
            pending.add(line);
        }
        pending.sort(ORDER);
        for (int i = pending.size() - 1; i >= 4; i--) if (pending.get(i).getInt("priority") < 5) pending.remove(i);
    }

    private static boolean supersedes(CompoundTag next, CompoundTag old) {
        String cue = next.getString("category"), prior = old.getString("category");
        if (old.getInt("priority") == 0 && next.getInt("priority") > 0) return true;
        boolean same = next.getString("actor").equals(old.getString("actor"));
        boolean subject = next.getString("subject").equals(old.getString("subject"));
        return switch (cue) {
            case "down" -> same && !prior.equals("down");
            case "saved" -> subject;
            case "rescue", "interrupted" -> subject && (prior.equals("coming") || prior.equals("rescue") || prior.equals("interrupted"));
            case "cease", "yielding", "empty" -> same && (prior.equals("armed") || prior.equals("firing"));
            case "home", "offline" -> same && prior.equals("returning");
            case "group_arrived", "group_rejoined" -> subject && (prior.equals("arrived") || prior.equals("rejoined"));
            case "arrived", "blocked", "rejoined" -> same && (prior.equals("moving") || prior.equals("regroup"));
            case "lost", "clear" -> same && (prior.equals("contact") || prior.equals("engaging"));
            case "pulse", "cancel", "timeout", "sync_lost" -> switch (prior) {
                case "assigned", "ready", "all_ready", "unready" -> true;
                default -> false;
            };
            case "unready", "ready", "all_ready" -> prior.equals("all_ready") || subject && (prior.equals("ready") || prior.equals("unready"));
            default -> false;
        };
    }

    CompoundTag tick(long now, Predicate<RadioCue> enabled) {
        pending.removeIf(t -> t.getLong("until") <= now || !enabled.test(RadioCue.find(t.getString("category"))));
        if (live != null && (now >= until || !enabled.test(RadioCue.find(live.getString("category"))))) live = null;
        if (pending.isEmpty()) return live;
        int priority = pending.getFirst().getInt("priority");
        if (live != null && (priority < 3 || priority <= live.getInt("priority"))) {
            if (!live.getString("category").equals("down") || until - now > 40
                    || !live.getString("subject").equals(pending.getFirst().getString("subject"))
                    || !pending.getFirst().getString("category").equals("rescue")) return live;
        }
        live = pending.removeFirst();
        until = now + (priority >= 4 ? 80 : 60);
        return live;
    }
}
