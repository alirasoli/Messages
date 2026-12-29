# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.14.0] - 2026-12-30
### Added
- Added Telegram forwarding for incoming SMS with bot token and chat ID setup, chat ID detection, a test message, a codes-only mode, and a selected-contacts filter
- Added search and "Mark all as read" to Blocked messages, plus "Mark all as read" on the main conversations list
- Added a blocked chat three-dot menu to restore or delete the whole conversation
- Added long-press actions in blocked chats for copy, share, select text, restore, delete, and select all
- Blocked chats now use the main chat bubble layout with date separators and paged loading
- Blocked conversations now load faster when many blocked messages exist

### Changed
- About page email row now reads "Contact Us"
- Blocked messages search bar and overflow menu now match the main page

### Fixed
- Fixed long-pressing blocked messages not opening the contextual action menu
- Fixed missing overflow menu in blocked chats

## [1.13.0] - 2026-12-24
### Added
- Blocking a number in Messages now soft-blocks it: new SMS and MMS messages are captured under Blocked messages instead of using Android's system block list
- Added a "Blocked in Messages" section to the existing Manage blocked numbers page, separate from "Blocked in Android", with support for adding and unblocking app-blocked numbers
- Restoring a message from a number that is still blocked now offers to unblock the number and restore the message
- Added fork-specific About and Donate pages: Source link, fork issue tracker, fork invite link, personal email, cryptocurrency donations, and CoffeeTe
- Added upstream translation updates from releases 1.10.2 and 1.10.3

### Changed
- Block number confirmations now explain that calls still ring and messages go to Blocked messages
- Blocked message reasons give the sender number priority over keyword matches
- Donate now lists cryptocurrency first and platforms last, with CoffeeTe as the only platform
- Renamed the Donate page label to "Donate" and removed Reddit and Telegram links

### Fixed
- Restoring number-blocked messages while the number is still blocked no longer hides them again

## [1.12.1] - 2026-10-23
### Added
- Added an Advanced settings page where the regular expression used to detect verification codes can be edited, with a live test field
- Added a setting to clean up existing messages that contain blocked keywords, respecting keyword exceptions and your contacts

## [1.12.0] - 2026-10-20
### Added
- Verification codes in messages blocked by a keyword are now still auto-copied

### Changed
- Removed the option to not block keyword matches that contain a code; those messages stay blocked

### Fixed
- Fixed a duplicate "copied" toast when copying a verification code on Android 13 and newer

## [1.11.1] - 2026-10-15
### Fixed
- Fixed an error when changing the app icon color

## [1.11.0] - 2026-10-15
### Added
- Added a Blocked messages screen to view, copy, restore to inbox, and delete messages caught by your keyword, number, and unknown-number filters
- Added a "Keep blocked messages" setting with optional automatic deletion after a chosen number of days
- Added an unread badge for blocked messages
- Added a "Copy code" notification action for messages containing a 4 to 8 digit code
- Added a setting to automatically copy verification codes to the clipboard
- Added keyword block exceptions: an exception keyword list, plus options to not block messages containing a code or messages from your contacts

### Changed
- Blocked messages are now kept instead of being silently dropped
- The app now installs alongside the official Fossify Messages with a separate `.blocked` app ID

## [1.10.3] - 2026-11-09
### Changed
- Updated translations

## [1.10.2] - 2026-10-21
### Changed
- Updated translations

## [1.10.1] - 2026-10-10
### Changed
- Updated translations

### Fixed
- Fixed startup crash on Android 11 and below

## [1.10.0] - 2026-10-10
### Added
- Added inline audio player for MMS attachments ([#261])

### Changed
- Improved error messages when a message fails to send ([#315])
- Updated translations

### Fixed
- Fixed exposed action receivers for security ([#834])
- Fixed group message creation on Xiaomi devices ([#41])
- Fixed incorrect SMS/MMS deletion from notifications in rare cases
- Fixed MMS images stuck on "Sending" when sent together ([#185])
- Partially fixed MMS image sending failures ([#45])

## [1.9.1] - 2026-07-19
### Changed
- Updated translations

### Fixed
- Fixed missing private contact names in message list and threads ([#829])

## [1.9.0] - 2026-07-12
### Added
- Added a group message format choice on the first group send ([#52])

### Changed
- Updated translations

### Fixed
- Partially fixed issue with sending MMS images ([#45])
- Fixed slow loading of the conversation list ([#234])

## [1.8.1] - 2026-07-09
### Changed
- Updated translations

### Fixed
- Fixed messages being sent to the wrong contact ([#615])
- Fixed incomplete message exports ([#713])
- Fixed crash when viewing older messages
- Other stability improvements

## [1.8.0] - 2026-01-30
### Added
- Added support for custom fonts
- Added "Copy number to clipboard" option inside chat overflow menu ([#651])

### Changed
- Improved multi-message copy formatting with timestamps and sender names
- Updated translations

### Fixed
- Fixed missing notifications in some cases ([#159])
- Fixed incorrect blocking of MMS messages in some rare cases ([#644])
- Fixed issue with importing alphanumeric blocked numbers ([#282])
- Fixed issue where scheduled messages were not sent after a reboot or app updates ([#641])

## [1.7.0] - 2025-12-16
### Added
- Ability to select and copy multiple text messages at once ([#600])

### Changed
- Updated translations

### Deprecated
- Deprecated the recycle bin feature ([#290])

### Fixed
- Fixed new conversation shortcut ([#416])
- Fixed blocking MMS messages from unknown numbers ([#610])

## [1.6.0] - 2025-10-29
### Changed
- Compatibility updates for Android 15 & 16
- Calling now works directly without launching dialpad ([#562])
- Search bar is now pinned to the top when scrolling
- Updated translations

### Fixed
- Fixed freezing when sending messages ([#574])

## [1.5.0] - 2025-10-18
### Added
- Unread badge count for conversations ([#177])

### Changed
- Optimized loading messages in conversations ([#234])
- Updated conversation item design to be more compact ([#376])
- Pin/unpin actions now always show as action buttons in the menu ([#561])
- Updated translations

### Fixed
- Fixed position reset when opening attachments in conversations ([#82])
- Fixed automatic scroll to searched message in conversations ([#350])
- Fixed non-standard text and avatar sizes in list items
- Fixed "Mark as read" not working in some cases ([#264])

## [1.4.0] - 2025-10-12
### Added
- Ability to save multiple attachments ([#75])
- Ability to select numbers that aren't starred when starting a new conversation ([#153])

### Changed
- Reordered menu options throughout the app
- Updated translations

### Fixed
- Fixed keyword blocking for MMS messages ([#99])
- Fixed contact number selection when adding members to a group ([#456])
- Fixed a glitch in pattern lock after incorrect attempts
- Fixed disabled send button when sending images without text ([#165])

## [1.3.0] - 2025-09-09
### Added
- Option to keep conversations archived ([#334])

### Changed
- Updated translations

## [1.2.3] - 2025-08-21
### Changed
- Updated translations

### Fixed
- Fixed stale/missing notification badge on some devices

## [1.2.2] - 2025-08-01
### Changed
- Updated translations

### Fixed
- Fixed inability to view messages when there is no SIM card ([#461])

## [1.2.1] - 2025-06-17
### Changed
- Preference category labels now use sentence case
- Updated translations

## [1.2.0] - 2025-06-04
### Added
- Conversation shortcuts ([#209])

### Changed
- Updated translations

## [1.1.7] - 2025-04-01
### Changed
- Added more translations

### Fixed
- Fixed incorrect cursor position when reopening the app ([#349])
- Fixed scrolling issue on conversation details screen ([#359])

## [1.1.6] - 2025-03-24
### Changed
- Other minor fixes and improvements
- Added more translations

### Removed
- Removed storage permission requirement ([#309])

### Fixed
- Fixed crash when viewing messages
- Fixes incorrect author name in group messages ([#180])

## [1.1.5] - 2025-02-02
### Changed
- Added more translations

### Fixed
- Fixed issue with third party intents ([#294])
- Fixed toast error when receiving MMS messages ([#287])
- Fixed RTL layout issue in threads ([#279])

## [1.1.4] - 2025-01-23
### Changed
- Added more translations

### Fixed
- Fixed issue with forwarding messages ([#288])

## [1.1.3] - 2025-01-05
### Changed
- Added more translations

### Fixed
- Fixed issues with conversation date update ([#225], [#274])

## [1.1.2] - 2025-01-05
### Changed
- Added more translations

### Fixed
- Fixed issues with conversation date update ([#225], [#274])

## [1.1.1] - 2025-01-04
### Changed
- Improved third party SMS/MMS intent parsing ([#217], [#243])
- Modified short code check to exclude emails ([#115])
- Other minor bug fixes and improvements
- Added more translations

### Fixed
- Fixed issue with messages draft deletion ([#13])
- Fixed multiple toast errors for MMS messages ([#70], [#262])
- Fixed some layout issues in message thread ([#135])

## [1.1.0] - 2024-12-27
### Changed
- Replaced checkboxes with switches
- Improved app lock logic and interface
- Other minor bug fixes and improvements
- Added more translations

### Removed
- Removed support for Android 7 and older versions

### Fixed
- Fixed various issues related to importing/exporting messages
- Fixed keyword blocking for MMS messages
- Fixed issue with messages draft deletion

## [1.0.1] - 2024-02-09
### Changed
- Minor bug fixes and improvements
- Added some translations

## [1.0.0] - 2024-01-24
### Added
- Initial release

[#13]: https://github.com/FossifyOrg/Messages/issues/13
[#41]: https://github.com/FossifyOrg/Messages/issues/41
[#45]: https://github.com/FossifyOrg/Messages/issues/45
[#52]: https://github.com/FossifyOrg/Messages/issues/52
[#70]: https://github.com/FossifyOrg/Messages/issues/70
[#75]: https://github.com/FossifyOrg/Messages/issues/75
[#82]: https://github.com/FossifyOrg/Messages/issues/82
[#99]: https://github.com/FossifyOrg/Messages/issues/99
[#115]: https://github.com/FossifyOrg/Messages/issues/115
[#135]: https://github.com/FossifyOrg/Messages/issues/135
[#153]: https://github.com/FossifyOrg/Messages/issues/153
[#159]: https://github.com/FossifyOrg/Messages/issues/159
[#165]: https://github.com/FossifyOrg/Messages/issues/165
[#177]: https://github.com/FossifyOrg/Messages/issues/177
[#180]: https://github.com/FossifyOrg/Messages/issues/180
[#185]: https://github.com/FossifyOrg/Messages/issues/185
[#209]: https://github.com/FossifyOrg/Messages/issues/209
[#217]: https://github.com/FossifyOrg/Messages/issues/217
[#225]: https://github.com/FossifyOrg/Messages/issues/225
[#234]: https://github.com/FossifyOrg/Messages/issues/234
[#243]: https://github.com/FossifyOrg/Messages/issues/243
[#261]: https://github.com/FossifyOrg/Messages/issues/261
[#262]: https://github.com/FossifyOrg/Messages/issues/262
[#264]: https://github.com/FossifyOrg/Messages/issues/264
[#274]: https://github.com/FossifyOrg/Messages/issues/274
[#279]: https://github.com/FossifyOrg/Messages/issues/279
[#282]: https://github.com/FossifyOrg/Messages/issues/282
[#287]: https://github.com/FossifyOrg/Messages/issues/287
[#288]: https://github.com/FossifyOrg/Messages/issues/288
[#290]: https://github.com/FossifyOrg/Messages/issues/290
[#294]: https://github.com/FossifyOrg/Messages/issues/294
[#309]: https://github.com/FossifyOrg/Messages/issues/309
[#315]: https://github.com/FossifyOrg/Messages/issues/315
[#334]: https://github.com/FossifyOrg/Messages/issues/334
[#349]: https://github.com/FossifyOrg/Messages/issues/349
[#350]: https://github.com/FossifyOrg/Messages/issues/350
[#359]: https://github.com/FossifyOrg/Messages/issues/359
[#376]: https://github.com/FossifyOrg/Messages/issues/376
[#416]: https://github.com/FossifyOrg/Messages/issues/416
[#456]: https://github.com/FossifyOrg/Messages/issues/456
[#461]: https://github.com/FossifyOrg/Messages/issues/461
[#561]: https://github.com/FossifyOrg/Messages/issues/561
[#562]: https://github.com/FossifyOrg/Messages/issues/562
[#574]: https://github.com/FossifyOrg/Messages/issues/574
[#600]: https://github.com/FossifyOrg/Messages/issues/600
[#610]: https://github.com/FossifyOrg/Messages/issues/610
[#615]: https://github.com/FossifyOrg/Messages/issues/615
[#641]: https://github.com/FossifyOrg/Messages/issues/641
[#644]: https://github.com/FossifyOrg/Messages/issues/644
[#651]: https://github.com/FossifyOrg/Messages/issues/651
[#713]: https://github.com/FossifyOrg/Messages/issues/713
[#829]: https://github.com/FossifyOrg/Messages/issues/829
[#834]: https://github.com/FossifyOrg/Messages/issues/834

[Unreleased]: https://github.com/alirasoli/Messages/compare/1.14.0...HEAD
[1.14.0]: https://github.com/alirasoli/Messages/releases/tag/1.14.0
[1.13.0]: https://github.com/alirasoli/Messages/releases/tag/1.13.0
[1.12.1]: https://github.com/alirasoli/Messages/compare/1.12.0...1.12.1
[1.12.0]: https://github.com/alirasoli/Messages/compare/1.11.1...1.12.0
[1.11.1]: https://github.com/alirasoli/Messages/compare/1.11.0...1.11.1
[1.11.0]: https://github.com/alirasoli/Messages/releases/tag/1.11.0
[1.10.3]: https://github.com/FossifyOrg/Messages/compare/1.10.2...1.10.3
[1.10.2]: https://github.com/FossifyOrg/Messages/compare/1.10.1...1.10.2
[1.10.1]: https://github.com/FossifyOrg/Messages/compare/1.10.0...1.10.1
[1.10.0]: https://github.com/FossifyOrg/Messages/compare/1.9.1...1.10.0
[1.9.1]: https://github.com/FossifyOrg/Messages/compare/1.9.0...1.9.1
[1.9.0]: https://github.com/FossifyOrg/Messages/compare/1.8.1...1.9.0
[1.8.1]: https://github.com/FossifyOrg/Messages/compare/1.8.0...1.8.1
[1.8.0]: https://github.com/FossifyOrg/Messages/compare/1.7.0...1.8.0
[1.7.0]: https://github.com/FossifyOrg/Messages/compare/1.6.0...1.7.0
[1.6.0]: https://github.com/FossifyOrg/Messages/compare/1.5.0...1.6.0
[1.5.0]: https://github.com/FossifyOrg/Messages/compare/1.4.0...1.5.0
[1.4.0]: https://github.com/FossifyOrg/Messages/compare/1.3.0...1.4.0
[1.3.0]: https://github.com/FossifyOrg/Messages/compare/1.2.3...1.3.0
[1.2.3]: https://github.com/FossifyOrg/Messages/compare/1.2.2...1.2.3
[1.2.2]: https://github.com/FossifyOrg/Messages/compare/1.2.1...1.2.2
[1.2.1]: https://github.com/FossifyOrg/Messages/compare/1.2.0...1.2.1
[1.2.0]: https://github.com/FossifyOrg/Messages/compare/1.1.7...1.2.0
[1.1.7]: https://github.com/FossifyOrg/Messages/compare/1.1.6...1.1.7
[1.1.6]: https://github.com/FossifyOrg/Messages/compare/1.1.5...1.1.6
[1.1.5]: https://github.com/FossifyOrg/Messages/compare/1.1.4...1.1.5
[1.1.4]: https://github.com/FossifyOrg/Messages/compare/1.1.3...1.1.4
[1.1.3]: https://github.com/FossifyOrg/Messages/compare/1.1.2...1.1.3
[1.1.2]: https://github.com/FossifyOrg/Messages/compare/1.1.1...1.1.2
[1.1.1]: https://github.com/FossifyOrg/Messages/compare/1.1.0...1.1.1
[1.1.0]: https://github.com/FossifyOrg/Messages/compare/1.0.1...1.1.0
[1.0.1]: https://github.com/FossifyOrg/Messages/compare/1.0.0...1.0.1
[1.0.0]: https://github.com/FossifyOrg/Messages/releases/tag/1.0.0
