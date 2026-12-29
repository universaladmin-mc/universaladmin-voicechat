package dev.universaladmin.voicechat;

import dev.universaladmin.core.time.DurationParser;
import dev.universaladmin.localization.ComponentMessages;
import dev.universaladmin.localization.MessageKey;
import dev.universaladmin.scheduler.TaskScheduler;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import net.kyori.adventure.text.Component;

/**
 * Tells a player why nobody hears them - in the action bar, at most once
 * every few seconds: microphone packets come many times a second, a message
 * per packet would flood the client.
 */
final class VoiceNotices {

    static final Duration INTERVAL = Duration.ofSeconds(4);
    /** How long the notice stays readable - the client fades an action bar out after about three seconds. */
    static final Duration READABLE = Duration.ofSeconds(3);

    /** What a notice needs from the server - always called on the main thread. */
    interface Screen {

        boolean online(UUID playerId);

        /** A text in the player's language. */
        String text(UUID playerId, MessageKey key, Object... args);

        /** Shows {@code notice} and keeps other lines out of the action bar for {@link #READABLE}. */
        void actionBar(UUID playerId, Component notice);
    }

    private final Screen screen;
    private final TaskScheduler scheduler;
    private final LongSupplier clock;
    private final Map<UUID, Long> lastShown = new ConcurrentHashMap<>();

    VoiceNotices(Screen screen, TaskScheduler scheduler) {
        this(screen, scheduler, System::nanoTime);
    }

    VoiceNotices(Screen screen, TaskScheduler scheduler, LongSupplier clock) {
        this.screen = screen;
        this.scheduler = scheduler;
        this.clock = clock;
    }

    /** Shows {@code block}'s notice to the player unless they saw one within {@link #INTERVAL}. */
    void show(UUID playerId, VoiceGate.Block block) {
        if (!due(playerId)) {
            return;
        }
        scheduler.runOnMainThread(() -> {
            if (screen.online(playerId)) {
                screen.actionBar(playerId, ComponentMessages.render(text(playerId, block)));
            } else {
                // The last packets may arrive after the player left - and after forget().
                forget(playerId);
            }
        });
    }

    /** Whether the player's next notice may be shown now - and if so, counts it as shown. */
    boolean due(UUID playerId) {
        long now = clock.getAsLong();
        boolean[] due = {false};
        lastShown.compute(playerId, (id, last) -> {
            if (last == null || now - last >= INTERVAL.toNanos()) {
                due[0] = true;
                return now;
            }
            return last;
        });
        return due[0];
    }

    /** Forgets a player who left. */
    void forget(UUID playerId) {
        lastShown.remove(playerId);
    }

    private String text(UUID playerId, VoiceGate.Block block) {
        if (block.reason() == VoiceGate.Reason.VANISHED) {
            return screen.text(playerId, MessageKey.of("voicechat.notice.vanished"));
        }
        String reason = block.mute().reason() == null || block.mute().reason().isBlank() ? "-" : block.mute().reason();
        return block.mute().permanent()
                ? screen.text(playerId, MessageKey.of("voicechat.notice.muted-permanent"), reason)
                : screen.text(playerId, MessageKey.of("voicechat.notice.muted-temp"), reason,
                        DurationParser.formatRemaining(block.mute().expiresAt()));
    }
}
