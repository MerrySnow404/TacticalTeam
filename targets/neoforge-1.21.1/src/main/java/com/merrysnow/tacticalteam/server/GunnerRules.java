package com.merrysnow.tacticalteam.server;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

final class GunnerRules {
    private GunnerRules() {}

    static boolean matches(String model, String part, String weapon) {
        return switch (model) {
            case "ywzj_vehicle:ztz99a", "ywzj_vehicle:ztl11" -> "commander_machine_gun".equals(part)
                    && "ywzj_vehicle:gun_14.5mm".equals(weapon);
            case "ywzj_vehicle:m1a2" -> "anti_aircraft_machine_gun".equals(part)
                    && "ywzj_vehicle:gun_12.7mm".equals(weapon);
            case "ywzj_vehicle:atv_coyoto" -> "turret".equals(part) && "ywzj_vehicle:gun_12.7mm".equals(weapon);
            default -> false;
        };
    }

    static int priority(String role) {
        return switch (role) { case "gunner" -> 2; case "auto" -> 1; default -> 0; };
    }

    static String preference(CompoundTag tag, UUID team, UUID owner) {
        String role = tag.getString("role");
        return tag.hasUUID("team") && team.equals(tag.getUUID("team")) && tag.hasUUID("owner")
                && owner.equals(tag.getUUID("owner")) && priority(role) != 0 ? role : "passenger";
    }

    static final class Permit {
        private String token = UUID.randomUUID().toString();
        private boolean allowed;
        String token() { return token; }
        boolean allowed() { return allowed; }
        boolean grant(String expected) {
            if (allowed || !token.equals(expected)) return false;
            allowed = true;
            return true;
        }
        void stop() {
            allowed = false;
            token = UUID.randomUUID().toString();
        }
    }
}
