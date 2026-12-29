package dev.universaladmin.voicechat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** The staff group's life: created once, renamed when empty, gone with the module. */
class StaffVoiceGroupTest {

    private static final UUID STEVE = UUID.randomUUID();
    private static final UUID ALEX = UUID.randomUUID();

    private final Map<UUID, Group> groups = new HashMap<>();
    private final Map<UUID, Group> joined = new HashMap<>();
    private final AtomicReference<String> name = new AtomicReference<>("Staff");
    private final VoiceChatBridge bridge = new VoiceChatBridge();
    private final StaffVoiceGroup staffGroup = new StaffVoiceGroup(bridge, name::get);

    @Test
    void thereIsNoGroupBeforeTheVoiceChatRuns() {
        assertFalse(bridge.initialized());
        assertTrue(staffGroup.group().isEmpty());

        bridge.initialize(api());
        assertTrue(bridge.initialized());
        assertEquals("Staff", staffGroup.group().orElseThrow().getName());
        assertEquals(staffGroup.group().orElseThrow().getId(), staffGroup.group().orElseThrow().getId());
        assertEquals(1, groups.size());
    }

    @Test
    void aNewNameCountsOnceTheGroupIsEmpty() {
        bridge.initialize(api());
        UUID first = join(STEVE);

        name.set("Team");
        assertEquals(first, join(ALEX), "somebody is in it: they stay together");

        joined.clear();
        assertEquals("Team", staffGroup.group().orElseThrow().getName());
        assertNotEquals(first, staffGroup.group().orElseThrow().getId());
        assertEquals(1, groups.size());
    }

    @Test
    void theGroupGoesWithTheModule() {
        bridge.initialize(api());
        join(STEVE);
        Group others = group("Friends");
        joined.put(ALEX, others);

        staffGroup.close(List.of(STEVE, ALEX, UUID.randomUUID()));

        assertNull(joined.get(STEVE));
        assertEquals(others, joined.get(ALEX), "other groups are left alone");
        assertTrue(groups.isEmpty());
    }

    @Test
    void namesTheVoiceChatWouldRefuseAreCorrected() {
        assertEquals("Staff", StaffVoiceGroup.validName(null));
        assertEquals("Staff", StaffVoiceGroup.validName("  \t"));
        assertEquals("Team", StaffVoiceGroup.validName(" Te\nam"));
        assertEquals("a".repeat(24), StaffVoiceGroup.validName("a".repeat(30)));
        assertEquals("a".repeat(23), StaffVoiceGroup.validName("a".repeat(23) + "\uD83D\uDE00"));
    }

    private UUID join(UUID player) {
        Group group = staffGroup.group().orElseThrow();
        bridge.connection(player).orElseThrow().setGroup(group);
        assertTrue(staffGroup.contains(bridge.connection(player).orElseThrow()));
        return group.getId();
    }

    private Group group(String groupName) {
        UUID id = UUID.randomUUID();
        return proxy(Group.class, (proxy, method, args) -> switch (method.getName()) {
            case "getId" -> id;
            case "getName" -> groupName;
            case "equals" -> proxy == args[0];
            case "hashCode" -> id.hashCode();
            case "toString" -> groupName;
            default -> throw new UnsupportedOperationException(method.getName());
        });
    }

    /** Behaves like Simple Voice Chat: a group with members is not removed, an unknown player has no connection. */
    private VoicechatServerApi api() {
        return proxy(VoicechatServerApi.class, (proxy, method, args) -> switch (method.getName()) {
            case "getGroup" -> groups.get((UUID) args[0]);
            case "removeGroup" -> joined.values().stream().noneMatch(group -> group.getId().equals(args[0]))
                    && groups.remove((UUID) args[0]) != null;
            case "groupBuilder" -> builder();
            case "getConnectionOf" -> args[0].equals(STEVE) || args[0].equals(ALEX) ? connection((UUID) args[0]) : null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
    }

    private Group.Builder builder() {
        AtomicReference<String> groupName = new AtomicReference<>();
        return proxy(Group.Builder.class, (proxy, method, args) -> {
            if (method.getName().equals("build")) {
                Group group = group(groupName.get());
                groups.put(group.getId(), group);
                return group;
            }
            if (method.getName().equals("setName")) {
                groupName.set((String) args[0]);
            }
            return proxy;
        });
    }

    private VoicechatConnection connection(UUID player) {
        return proxy(VoicechatConnection.class, (proxy, method, args) -> switch (method.getName()) {
            case "getGroup" -> joined.get(player);
            case "setGroup" -> args[0] == null ? joined.remove(player) : joined.put(player, (Group) args[0]);
            default -> throw new UnsupportedOperationException(method.getName());
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }
}
