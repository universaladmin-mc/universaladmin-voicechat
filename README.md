<img src="assets/icon.png" alt="UniversalAdmin Voice Chat" width="96" align="right">

# UniversalAdmin Voice Chat

[![Build](https://github.com/universaladmin-mc/universaladmin-voicechat/actions/workflows/build.yml/badge.svg)](https://github.com/universaladmin-mc/universaladmin-voicechat/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)
[![Modrinth](https://img.shields.io/badge/Modrinth-universaladmin--voicechat-00AF5C)](https://modrinth.com/plugin/universaladmin-voicechat)

UniversalAdmin's mutes and vanish count in
[Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat), too: mute
players in the chat, the voice chat or both, keep vanished staff silent, and
give your staff a voice group of their own.

An official extension for
[UniversalAdmin](https://github.com/universaladmin-mc/UniversalAdmin), the free
all-in-one admin plugin for Paper.

## What it does

- **Three kinds of mute:** `/mute` silences a player everywhere, `/chatmute`
  only in the chat, `/voicemute` only in the voice chat. The punish menu and the
  punishment templates know all three, and a muted player is told why nobody
  hears them.
- **Silent vanish:** nobody hears vanished staff, whose voice would give them
  away.
- **Staff voice group:** `/admin voicegroup` joins a hidden group. Its members
  hear only each other, and nobody else hears them.
- **Voice status on the profile:** whether a player has the mod, is connected,
  and which group they are in. A click takes them out of it.

## Requirements

| | Supported versions |
|---|---|
| Paper | 1.21.7 - 1.21.11, 26.1.1 - 26.4.1 |
| Java | the one your Paper version needs (21 or newer) |
| UniversalAdmin | 1.5 or newer |
| Simple Voice Chat | 2.5 or newer, the plugin for Paper |

Tried on Paper 1.21.11 with Simple Voice Chat 2.6.25 and on 26.4.1 with 2.6.28.
Purpur is built on Paper and can run it, too, but is not tested. Spigot,
CraftBukkit and Folia are not supported.

## Installation

1. Put `universaladmin-voicechat-<version>.jar` from
   [Modrinth](https://modrinth.com/plugin/universaladmin-voicechat) or the
   [releases](https://github.com/universaladmin-mc/universaladmin-voicechat/releases)
   next to UniversalAdmin and Simple Voice Chat into `plugins/`.
2. Restart the server. `/admin modules` lists the extension.

It has to be a restart: Simple Voice Chat only takes in extensions while it
starts. In a network, install it on every server where players talk. Mutes count
on all of them at once.

UniversalAdmin 1.6 or newer looks for new versions of the extension along with
its own.

## Commands

| Command | What it does |
|---|---|
| `/mute <player> [duration] [reason]` | Mutes in the chat and the voice chat |
| `/chatmute <player> [duration] [reason]` | Mutes in the chat only |
| `/voicemute <player> [duration] [reason]` | Mutes in the voice chat only |
| `/unmute <player>` | Lifts every kind of mute |
| `/admin voicegroup`, `/voicegroup` | Joins the staff voice group, or leaves it |

## Permissions

| Permission | Default | Allows |
|---|---|---|
| `universaladmin.voicechat.staffgroup` | operators | Joining the staff voice group |
| `universaladmin.voicechat.manage` | operators | Seeing the voice status on profiles, taking players out of a group |

With UniversalAdmin 2.6 or newer the
[staff ranks](https://universaladmin-mc.github.io/UniversalAdmin/user/team/#in-the-extensions)
bring them along: helpers join the staff voice group, moderators have both. On
an updated server that starts once `ranks.rights-version` is `"2.6"`. Before
that, give them out with your permission plugin.

The mutes use UniversalAdmin's own permissions, `universaladmin.moderation.mute`
and `.tempmute`.

## Settings

In `/admin` → **Settings** → **voicechat**, or under `voicechat:` in
UniversalAdmin's `config.yml`.

| Setting | Default | Meaning |
|---|---|---|
| `voicechat.silence-vanished` | `true` | Nobody hears vanished staff, except in the staff voice group |
| `voicechat.notices` | `true` | Muted and vanished players who talk are told in the action bar |
| `voicechat.staff-group-name` | `Staff` | The name of the staff voice group |

## Support

- Documentation:
  [UniversalAdmin Voice Chat](https://universaladmin-mc.github.io/UniversalAdmin/extensions/voicechat/)
- Bugs and ideas:
  [issues of UniversalAdmin](https://github.com/universaladmin-mc/UniversalAdmin/issues),
  the one place for all extensions

## Building

```bash
./gradlew build   # build/libs/universaladmin-voicechat-<version>.jar
```

It compiles against the UniversalAdmin release named in `gradle.properties`
(from Modrinth's Maven repository); `-PuniversaladminJar=<path>` takes a jar you
built yourself instead. The build also checks the result against the oldest and
the newest supported version of Paper, UniversalAdmin and Simple Voice Chat.

For a release: raise `version` in `build.gradle.kts`, add a section to the
[changelog](CHANGELOG.md) and push the tag `v<version>`. The release workflow
publishes to GitHub and Modrinth.

## License

[GNU GPL v3.0 or later](LICENSE).
