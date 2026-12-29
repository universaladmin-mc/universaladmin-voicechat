# Changelog

Format follows [Keep a Changelog](https://keepachangelog.com/). Versions up
to 1.5.0 were released together with UniversalAdmin from its repository -
see [its changelog](https://github.com/universaladmin-mc/UniversalAdmin/blob/main/CHANGELOG.md).

## [2.0.1] - 2026-12-30

### Changed

- **Voice Chat** on the profile is a jukebox now. The note block it had is also
  the button that mutes somebody in the chat, on the same page.

## [2.0.0] - 2026-12-29

### Added

- The notice that nobody hears you is in the language of the player's game
  (UniversalAdmin 1.10 or newer).
- The settings and the entries in the audit log have texts in English and
  German.
- Says in the console when Simple Voice Chat did not take the extension in
  because it was loaded while the server was running. Mutes and vanish had
  no effect in the voice chat then, without a word.

### Changed

- UniversalAdmin 2.0 and newer installs this version on its own over 1.x if
  `update.auto-download` is on. Older ones only announce it: run
  `/admin update` once.
- **Voice Chat** on the profile is in the row with mute and kick
  (UniversalAdmin 1.8 or newer).
- A new name for the staff voice group counts as soon as the group is empty,
  not only after a restart.

### Fixed

- The status line of vanished staff covered the notice that nobody hears
  them within a second.
- An empty staff group name, or one Simple Voice Chat does not accept, made
  `/admin voicegroup` fail. It is corrected now, or `Staff`.
- The staff voice group stayed behind when the extension was disabled, with
  members who could no longer leave it with `/admin voicegroup`.
- `/admin voicegroup` says that the voice chat is not running instead of
  "you are not connected".

## [1.6.1] - 2026-10-28

### Fixed

- The check for a new enough UniversalAdmin compared against the version the
  extension was built with, not the one that runs - on an older
  UniversalAdmin it started anyway and failed later. It now reads the
  running version.

## [1.6.0] - 2026-10-28

### Changed

- Its own repository in the `universaladmin-mc` organization, released on
  its own.
- UniversalAdmin's update check covers it (UniversalAdmin 1.6 or newer): new
  versions are announced and, with `update.auto-download`, downloaded on
  their own.
- New icon.
