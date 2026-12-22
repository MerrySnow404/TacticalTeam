package com.merrysnow.tacticalteam.client;

import net.minecraft.client.resources.language.I18n;

final class CommandFeedback {
    private CommandFeedback() {}

    static String rejection(String action, String result) {
        String key = key(action, result);
        return I18n.get(I18n.exists(key) ? key : "tt.reject.error");
    }

    static String key(String action, String result) {
        return switch (result) {
            case "crew_disabled", "driver_required", "no_station", "station_invalid", "guard_required", "stale_station" -> "tt.crew." + result;
            case "busy" -> "cancel_move".equals(action) ? "tt.reject.rescuing" : "tt.rescue.busy";
            case "invalid_target" -> "go".equals(action) ? "tt.reject.go_target" : "tt.reject.invalid_target";
            case "cooldown" -> switch (action) {
                case "pulse" -> "tt.reject.signal_cooldown";
                case "survey" -> "tt.reject.survey_cooldown";
                default -> "tt.reject.cooldown";
            };
            case "invalid_position" -> "tt.reject.out_of_bounds";
            case "invalid_maid" -> "tt.reject.maid_not_found";
            case "empty_scope" -> "tt.reject.invalid_scope";
            default -> "tt.reject." + result;
        };
    }
}
