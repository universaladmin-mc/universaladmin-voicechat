package dev.universaladmin.voicechat;

import dev.universaladmin.core.UniversalAdmin;
import dev.universaladmin.localization.MessageKey;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Notices on a real server - in the player's language and out of the status line's way where UniversalAdmin has these. */
final class PlayerScreen implements VoiceNotices.Screen {

    private final UniversalAdmin platform;
    private final boolean statusLine = ApiVersion.atLeast("1.7");
    private final boolean languagePerPlayer = ApiVersion.atLeast("1.9");

    PlayerScreen(UniversalAdmin platform) {
        this.platform = platform;
    }

    @Override
    public boolean online(UUID playerId) {
        return Bukkit.getPlayer(playerId) != null;
    }

    @Override
    public String text(UUID playerId, MessageKey key, Object... args) {
        Player player = languagePerPlayer ? Bukkit.getPlayer(playerId) : null;
        return player == null ? platform.messages().get(key, args) : platform.messages().get(player, key, args);
    }

    @Override
    public void actionBar(UUID playerId, Component notice) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return;
        }
        if (statusLine) {
            platform.statusToggles().pauseStatusLine(playerId, VoiceNotices.READABLE);
        }
        player.sendActionBar(notice);
    }
}
