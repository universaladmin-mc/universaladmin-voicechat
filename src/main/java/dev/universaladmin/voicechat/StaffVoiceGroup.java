package dev.universaladmin.voicechat;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The staff voice group: hidden (not in the group list), isolated (members
 * hear only each other and nobody outside hears them), persistent (stays when
 * it empties) and with a random password nobody knows - players only get in
 * through UniversalAdmin ({@code /admin voicegroup}).
 */
final class StaffVoiceGroup {

    /** Simple Voice Chat takes no longer group names, and no control characters or leading spaces. */
    private static final int MAX_NAME_LENGTH = 24;
    static final String DEFAULT_NAME = "Staff";

    private final VoiceChatBridge bridge;
    private final Supplier<String> name;
    private final String password = UUID.randomUUID().toString();
    private volatile Group group;

    StaffVoiceGroup(VoiceChatBridge bridge, Supplier<String> name) {
        this.bridge = bridge;
        this.name = name;
    }

    /**
     * The group, created on first use - and again if the voice chat restarted
     * and lost it, or if its name was changed in the settings while it is empty.
     */
    Optional<Group> group() {
        return bridge.api().map(api -> {
            Group current = group;
            String wanted = validName(name.get());
            if (current == null || api.getGroup(current.getId()) == null
                    // Refused while somebody is in it: they keep talking under the old name.
                    || (!wanted.equals(current.getName()) && api.removeGroup(current.getId()))) {
                current = create(api, wanted);
                group = current;
            }
            return current;
        });
    }

    private Group create(VoicechatServerApi api, String wanted) {
        return api.groupBuilder()
                .setName(wanted)
                .setPassword(password)
                .setHidden(true)
                .setPersistent(true)
                .setType(Group.Type.ISOLATED)
                .build();
    }

    /** Whether {@code connection} is in the staff group - without creating it. */
    boolean contains(VoicechatConnection connection) {
        Group current = group;
        Group joined = connection.getGroup();
        return current != null && joined != null && joined.getId().equals(current.getId());
    }

    /**
     * Ends the group when the module is disabled: nobody could leave it with
     * {@code /admin voicegroup} any more, and being persistent it would stay
     * in the voice chat until the next restart.
     */
    void close(Collection<UUID> online) {
        Group current = group;
        if (current == null) {
            return;
        }
        online.stream().map(bridge::connection).flatMap(Optional::stream).filter(this::contains)
                .forEach(member -> member.setGroup(null));
        group = null;
        bridge.api().ifPresent(api -> api.removeGroup(current.getId()));
    }

    /** {@code name} as Simple Voice Chat accepts it - it refuses to build a group with any other. */
    static String validName(String name) {
        String valid = withoutControlCharacters(name == null ? "" : name);
        if (valid.length() > MAX_NAME_LENGTH) {
            // Once more: the cut may have left half of a character such as an emoji.
            valid = withoutControlCharacters(valid.substring(0, MAX_NAME_LENGTH));
        }
        return valid.isEmpty() ? DEFAULT_NAME : valid;
    }

    private static String withoutControlCharacters(String text) {
        return text.replaceAll("\\p{C}", "").strip();
    }
}
