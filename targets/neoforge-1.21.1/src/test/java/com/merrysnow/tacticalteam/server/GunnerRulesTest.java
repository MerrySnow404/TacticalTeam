package com.merrysnow.tacticalteam.server;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GunnerRulesTest {
    @Test void exactMountOnly() {
        for (String id : new String[]{"ztz99a", "ztl11"}) {
            assertTrue(GunnerRules.matches("ywzj_vehicle:" + id, "commander_machine_gun", "ywzj_vehicle:gun_14.5mm"));
            assertFalse(GunnerRules.matches("ywzj_vehicle:" + id, "turret", "ywzj_vehicle:gun_14.5mm"));
        }
        assertTrue(GunnerRules.matches("ywzj_vehicle:m1a2", "anti_aircraft_machine_gun", "ywzj_vehicle:gun_12.7mm"));
        assertTrue(GunnerRules.matches("ywzj_vehicle:atv_coyoto", "turret", "ywzj_vehicle:gun_12.7mm"));
        assertFalse(GunnerRules.matches("other:atv_coyoto", "turret", "ywzj_vehicle:gun_12.7mm"));
        assertFalse(GunnerRules.matches("ywzj_vehicle:atv_coyoto", "turret", "other:gun_12.7mm"));
    }

    @Test void preferenceRequiresCurrentOwnerAndTeam() {
        UUID team = UUID.randomUUID(), owner = UUID.randomUUID();
        CompoundTag tag = new CompoundTag();
        assertEquals("passenger", GunnerRules.preference(tag, team, owner));
        tag.putUUID("team", team);
        tag.putUUID("owner", owner);
        tag.putString("role", "auto");
        assertEquals("auto", GunnerRules.preference(tag.copy(), team, owner));
        assertEquals("passenger", GunnerRules.preference(tag, UUID.randomUUID(), owner));
        assertEquals("passenger", GunnerRules.preference(tag, team, UUID.randomUUID()));
        tag.putString("role", "unknown");
        assertEquals("passenger", GunnerRules.preference(tag, team, owner));
        assertTrue(GunnerRules.priority("gunner") > GunnerRules.priority("auto"));
    }

    @Test void ceaseRevokesEvenOutstandingRequests() {
        var permit = new GunnerRules.Permit();
        String stale = permit.token();
        assertFalse(permit.allowed());
        permit.stop();
        assertFalse(permit.grant(stale));
        assertTrue(permit.grant(permit.token()));
        assertFalse(permit.grant(permit.token()));
        String previous = permit.token();
        permit.stop();
        permit.stop();
        assertFalse(permit.allowed());
        assertFalse(permit.grant(previous));
        assertFalse(new GunnerRules.Permit().grant(previous));
    }
}
