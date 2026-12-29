package dev.universaladmin.voicechat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.universaladmin.localization.MessageKey;
import dev.universaladmin.scheduler.TaskScheduler;
import dev.universaladmin.status.PlayerStatus;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

/** A muted player sees a notice at most every few seconds, however many packets they send. */
class VoiceNoticesTest {

    private final AtomicLong now = new AtomicLong(1_000);
    private final Set<UUID> online = new HashSet<>();
    private final List<String> shown = new ArrayList<>();
    private final List<Runnable> mainThread = new ArrayList<>();
    private final VoiceNotices notices = new VoiceNotices(new VoiceNotices.Screen() {
        @Override
        public boolean online(UUID playerId) {
            return online.contains(playerId);
        }

        @Override
        public String text(UUID playerId, MessageKey key, Object... args) {
            return key.value() + " " + List.of(args);
        }

        @Override
        public void actionBar(UUID playerId, Component notice) {
            shown.add(PlainTextComponentSerializer.plainText().serialize(notice));
        }
    }, new MainThread(), now::get);

    @Test
    void oneNoticePerIntervalAndPlayer() {
        UUID steve = UUID.randomUUID();
        UUID alex = UUID.randomUUID();

        assertTrue(notices.due(steve));
        assertFalse(notices.due(steve));
        assertTrue(notices.due(alex));

        now.addAndGet(VoiceNotices.INTERVAL.toNanos() - 1);
        assertFalse(notices.due(steve));
        now.addAndGet(1);
        assertTrue(notices.due(steve));

        notices.forget(alex);
        assertTrue(notices.due(alex));
    }

    @Test
    void theNoticeNamesTheReasonAndTheTimeLeft() {
        UUID steve = UUID.randomUUID();
        online.add(steve);

        notices.show(steve, new VoiceGate.Block(VoiceGate.Reason.MUTED, new PlayerStatus.Mute("Shouting", null)));
        notices.show(steve, new VoiceGate.Block(VoiceGate.Reason.MUTED, new PlayerStatus.Mute("Shouting", null)));
        assertEquals(List.of(), shown, "built and sent on the main thread only");
        runMainThread();
        assertEquals(List.of("voicechat.notice.muted-permanent [Shouting]"), shown);

        shown.clear();
        now.addAndGet(VoiceNotices.INTERVAL.toNanos());
        notices.show(steve, new VoiceGate.Block(VoiceGate.Reason.MUTED,
                new PlayerStatus.Mute(" ", Instant.now().plus(1, ChronoUnit.HOURS))));
        runMainThread();
        assertTrue(shown.getFirst().matches("voicechat\\.notice\\.muted-temp \\[-, (1h|59m 59s)]"), shown.toString());

        shown.clear();
        now.addAndGet(VoiceNotices.INTERVAL.toNanos());
        notices.show(steve, new VoiceGate.Block(VoiceGate.Reason.VANISHED, null));
        runMainThread();
        assertEquals(List.of("voicechat.notice.vanished []"), shown);
    }

    /** The voice chat's thread may still hand over a packet after the player left. */
    @Test
    void nothingStaysOfAPlayerWhoLeft() {
        UUID steve = UUID.randomUUID();

        notices.show(steve, new VoiceGate.Block(VoiceGate.Reason.VANISHED, null));
        runMainThread();

        assertEquals(List.of(), shown);
        assertTrue(notices.due(steve), "forgotten - they see the notice right away when they come back");
    }

    private void runMainThread() {
        List<Runnable> tasks = List.copyOf(mainThread);
        mainThread.clear();
        tasks.forEach(Runnable::run);
    }

    private final class MainThread implements TaskScheduler {

        @Override
        public <T> CompletableFuture<T> supplyAsync(Supplier<T> task) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletableFuture<Void> runAsync(Runnable task) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void runOnMainThread(Runnable task) {
            mainThread.add(task);
        }

        @Override
        public void close() {
        }
    }
}
