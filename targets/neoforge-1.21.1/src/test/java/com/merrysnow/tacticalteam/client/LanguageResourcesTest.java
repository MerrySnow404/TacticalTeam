package com.merrysnow.tacticalteam.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class LanguageResourcesTest {
    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:[0-9]+\\$)?[sd%]");

    private static Map<String, String> translations(String language) throws IOException {
        Map<String, String> all = new HashMap<>();
        readLanguage("/assets/tacticalteam/lang/" + language + ".json", all);
        return all;
    }

    private static void readLanguage(String file, Map<String, String> result) throws IOException {
        var stream = LanguageResourcesTest.class.getResourceAsStream(file);
        assertNotNull(stream, file);
        try (var reader = new JsonReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String key = reader.nextName();
                assertEquals(JsonToken.STRING, reader.peek(), key);
                String value = reader.nextString();
                assertFalse(value.isBlank(), key);
                assertNotEquals(key, value, file);
                assertNull(result.put(key, value), "Duplicate translation: " + key);
            }
            reader.endObject();
            assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        }
    }

    @Test
    void rejectionKeysCoverRosterOrdersSupportAndRescue() throws IOException {
        var values = translations("en_us");
        String codes = "invalid_actor invalid_server invalid_action invalid_target invalid_team invalid_formation "
                + "invalid_group invalid_scope empty_scope invalid_marker invalid_kind invalid_position "
                + "invite_mismatch invite_expired no_invite team_full already_in_team target_in_team target_not_member "
                + "leader_must_transfer_or_disband not_in_team not_owner not_leader not_permitted spectator player_offline "
                + "maid_limit maid_already_bound maid_untamed maid_dead maid_not_found invalid_maid wrong_dimension "
                + "not_bound unreachable leader_offline no_movement guard_cooldown mark_limit duplicate unknown_mark "
                + "out_of_bounds unloaded not_ready stale_session lost slots_full already_assigned no_member not_assigned "
                + "no_supply no_effect no_target no_boat no_safe_water busy too_far not_down not_loaded downed not_alive "
                + "locked blocked survey_active already_active riding cooldown rate_limited crew_disabled driver_required "
                + "no_station station_invalid guard_required stale_station error";
        for (String code : codes.split(" ")) assertTrue(values.containsKey(CommandFeedback.key("", code)), code);
        for (String name : new String[]{"guide", "invited", "locked", "tip"}) assertTrue(values.containsKey("tt.empty." + name));
    }

    @Test
    void ambiguousRejectionsDependOnTheAction() throws IOException {
        var values = translations("zh_cn");
        assertTrue(values.get(CommandFeedback.key("go", "invalid_target")).contains("48"));
        assertTrue(values.get(CommandFeedback.key("rescue", "too_far")).contains("2.5"));
        assertTrue(values.get(CommandFeedback.key("cancel_move", "busy")).contains("移动"));
        assertTrue(values.get(CommandFeedback.key("survey", "cooldown")).contains("观察"));
        assertTrue(values.get(CommandFeedback.key("pulse", "cooldown")).contains("同步"));
        assertTrue(values.get(CommandFeedback.key("support", "cooldown")).contains("支援"));
    }

    @Test
    void bothLanguagesProvideMatchingKeysAndPlaceholders() throws IOException {
        var english = translations("en_us");
        var chinese = translations("zh_cn");
        assertEquals(english.keySet(), chinese.keySet());
        english.forEach((key, text) -> assertEquals(
                PLACEHOLDER.matcher(text).results().map(MatchResult::group).sorted().toList(),
                PLACEHOLDER.matcher(chinese.get(key)).results().map(MatchResult::group).sorted().toList(), key));
    }

    @Test
    void radioCuesHaveLocalisedText() throws IOException {
        var values = translations("zh_cn");
        for (var cue : com.merrysnow.tacticalteam.core.RadioCue.values()) {
            assertTrue(values.containsKey("tt.comm." + cue.id), cue.id);
            assertTrue(values.containsKey("tt.radio.option." + cue.channel()), cue.channel());
        }
    }

    @Test
    void tabletHintKeepsChineseUnitsAndPunctuationTogether() throws IOException {
        var chinese = translations("zh_cn");
        String example = chinese.get("tt.hover.stats.co_attack");
        String wrapped = TabletHints.balance(example, s -> s.chars().map(c -> c < 256 ? 8 : 16).sum());
        assertTrue(wrapped.contains("5\u00a0秒"));
        assertTrue(wrapped.contains("1\u00a0次"));
        assertTrue(wrapped.lines().count() > 1);
        assertTrue(wrapped.lines().allMatch(line -> line.length() >= 8 && !line.matches("^[。，；：！？].*")), wrapped);
        String english = translations("en_us").get("tt.hover.stats.co_attack");
        assertEquals(english, TabletHints.balance(english, s -> s.length() * 8));
    }

    @Test
    void everyStatHasItsOwnHoverExplanation() throws IOException {
        for (String language : new String[]{"en_us", "zh_cn"}) {
            var values = translations(language);
            var descriptions = new java.util.HashSet<String>();
            for (var stat : com.merrysnow.tacticalteam.core.ActionStat.values()) {
                String key = "tt.hover." + TabletStats.tipId(stat);
                String text = values.get(key);
                assertNotNull(text, key);
                assertTrue(descriptions.add(text), key);
                assertNotEquals(language.equals("zh_cn") ? stat.cn : stat.en, text, key);
            }
        }
    }

    @Test
    void fieldManualCoversEveryChapterAndKeepsBindings() throws IOException {
        var english = translations("en_us");
        var chinese = translations("zh_cn");
        Pattern binding = Pattern.compile("\\{[a-z]+}");
        for (String topic : "start roster orders map sync support drone settings stats".split(" ")) {
            String prefix = "tt.manual." + topic;
            assertTrue(english.containsKey(prefix));
            for (int i = 1; i <= 6; i++) assertTrue(english.containsKey(prefix + "." + i));
        }
        assertEquals(java.util.List.of("tt.lesson.bind", "tt.lesson.open", "tt.lesson.self"),
                english.keySet().stream().filter(key -> key.startsWith("tt.lesson.")).sorted().toList());
        assertEquals("现在我该创建自己的战术小队了。", chinese.get("tt.lesson.open"));
        assertEquals("队长，我们可以通过你的指令轮盘来协作配合。", chinese.get("tt.lesson.bind"));
        english.forEach((key, text) -> assertEquals(
                binding.matcher(text).results().map(MatchResult::group).sorted().toList(),
                binding.matcher(chinese.get(key)).results().map(MatchResult::group).sorted().toList(), key));
    }

    @Test
    void dynamicKeysUsedByHudWheelAndRosterHaveFallbacks() throws IOException {
        var values = translations("en_us");
        Map.of(
                "key.tacticalteam.", "wheel mark ready cease drone_sensor drone_sync",
                "tt.tablet.", "tip",
                "drone.tacticalteam.", "tip launch recall",
                "tt.", "go guard regroup hold all one dawn dusk cancel confirm rescue.busy empty.state empty.team",
                "tt.comm.", "confirm arrived failed down rescue chatter",
                "tt.support.", "discover share_supply call_boat",
                "tt.hud.value.", "full compact hidden normal small large left right on off calm bright gentle",
                "tt.status.", "invalid no_owner dimension idle moving holding following online offline follow hold go guard "
                        + "aboard to_boat wait_seat disembark passenger rest leashed suspended fight arrived stuck teleported failed"
        ).forEach((prefix, suffixes) -> {
            for (String suffix : suffixes.split(" ")) {
                assertTrue(values.containsKey(prefix + suffix), prefix + suffix);
            }
        });
    }
}
