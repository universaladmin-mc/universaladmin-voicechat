package dev.universaladmin.voicechat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.universaladmin.action.ActionId;
import dev.universaladmin.localization.MessageBundles;
import dev.universaladmin.settings.SettingKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PluginFilesTest {

    @Test
    void settingsAndActionsHaveTextsInBothLanguages() throws Exception {
        Map<String, String> english = bundled("en_US");
        Map<String, String> german = bundled("de_DE");

        assertEquals(english.keySet(), german.keySet());
        for (SettingKey<?> key : List.of(VoiceChatModule.SILENCE_VANISHED, VoiceChatModule.NOTICES, VoiceChatModule.STAFF_GROUP_NAME)) {
            assertTrue(english.containsKey("settings.entry." + key.configPath() + ".name"), key.configPath());
            assertTrue(english.containsKey("settings.entry." + key.configPath() + ".description"), key.configPath());
        }
        for (ActionId action : List.of(VoiceChatModule.STAFF_GROUP, VoiceChatModule.REMOVE_FROM_GROUP)) {
            String entry = "audit.entry." + action.toString().replace(':', '.');
            assertTrue(english.containsKey(entry + ".title"), entry);
            assertTrue(english.containsKey(entry + ".text"), entry);
        }
    }

    @Test
    void versionsCompareNumerically() {
        assertTrue(ApiVersion.compare("1.10", "1.4") > 0);
        assertTrue(ApiVersion.compare("1.3", "1.4") < 0);
        assertEquals(0, ApiVersion.compare("1.4", "1.4.0"));
    }

    private static Map<String, String> bundled(String locale) throws Exception {
        try (var in = PluginFilesTest.class.getResourceAsStream("/lang/" + locale + ".yml")) {
            return MessageBundles.read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
}
