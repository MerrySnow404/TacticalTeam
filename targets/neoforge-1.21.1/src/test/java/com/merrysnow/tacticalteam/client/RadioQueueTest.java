package com.merrysnow.tacticalteam.client;

import static com.merrysnow.tacticalteam.core.RadioCue.*;
import static org.junit.jupiter.api.Assertions.*;

import com.merrysnow.tacticalteam.core.RadioCue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

class RadioQueueTest {
    private final RadioQueue queue = new RadioQueue();

    private static CompoundTag cue(RadioCue cue, int seq, String subject) {
        CompoundTag line = new CompoundTag();
        line.putString("category", cue.id);
        line.putInt("priority", cue.priority);
        line.putLong("seq", seq);
        line.putString("actor", subject);
        line.putString("subject", subject);
        line.putLong("until", cue == DOWN ? 200 : 100);
        return line;
    }

    private void receive(String session, CompoundTag... lines) {
        CompoundTag packet = new CompoundTag();
        packet.putString("commSession", session);
        ListTag list = new ListTag();
        for (CompoundTag line : lines) list.add(line);
        packet.put("comm", list);
        queue.accept(packet, cue -> true);
    }

    private CompoundTag tick(int now) { return queue.tick(now, cue -> true); }

    @Test void snapshotsAreNotAudioTriggersTwice() {
        var arrived = cue(ARRIVED, 1, "a");
        receive("team", arrived);
        assertSame(arrived, tick(1));
        receive("team", arrived.copy());
        assertNull(tick(61));
        receive("other", arrived);
        assertSame(arrived, tick(61));
        receive("");
        assertNull(tick(62));
    }

    @Test void urgentInterruptsAndBothCasualtiesSurvivePrioritySortedSnapshot() {
        var idle = cue(CHATTER, 1, "c");
        var first = cue(DOWN, 2, "a");
        var second = cue(DOWN, 3, "b");
        receive("team", idle);
        assertSame(idle, tick(0));
        receive("team", second, first, idle);
        assertSame(first, tick(1));
        assertSame(second, tick(81));
        assertNull(tick(161));
    }

    @Test void urgentPreemptsOrdersAndDiscardsStaleReports() {
        receive("team", cue(MOVING, 1, "a"));
        assertNotNull(tick(0));
        var contact = cue(CONTACT, 2, "b");
        receive("team", contact);
        assertSame(contact, tick(10));
        receive("team", cue(DOWN, 3, "c"), cue(LOST, 4, "b"));
        assertEquals("down", tick(21).getString("category"));
        assertNull(tick(101));
    }

    @Test void rescueCompletionOnlySupersedesItsOwnSubject() {
        var saved = cue(SAVED, 3, "a");
        saved.putString("actor", "helper");
        var other = cue(DOWN, 2, "b");
        receive("team", cue(DOWN, 1, "a"), other, saved);
        assertSame(other, tick(1));
        assertSame(saved, tick(81));
    }

    @Test void rescuerCanRespondBeforeTheThreeSecondReviveCompletes() {
        var down = cue(DOWN, 1, "a");
        var helper = cue(RESCUE, 2, "a");
        helper.putString("actor", "b");
        receive("team", down, helper);
        assertSame(down, tick(1));
        assertSame(down, tick(40));
        assertSame(helper, tick(41));
    }

    @Test void sameBatchArrivalsCollapseToOneCompletion() {
        var complete = cue(GROUP_ARRIVED, 3, "batch");
        receive("team", complete, cue(ARRIVED, 2, "batch"));
        assertSame(complete, tick(1));
        assertNull(tick(61));
    }

    @Test void compassAndFacingUseMinecraftAxes() {
        assertEquals(0, sector(0, -1, 0, 8));
        assertEquals(1, sector(1, -1, 0, 8));
        assertEquals(6, sector(-1, 0, 0, 8));
        assertEquals(0, sector(0, 1, 180, 8));
        assertEquals(3, sector(-1, 0, 180, 12));
    }
}
