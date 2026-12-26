# Firestrike Mail

Firestrike Mail is an email app for Android for IMAP and POP3 accounts on your own mail server.

Firestrike Mail - built from Thunderbird for Android open-source code; not affiliated with Mozilla.

The app lives in the `firestrike` branch of this repository. That branch is an upstream release tag
plus a small set of Firestrike commits. Following the white-label architecture of the upstream code
([ADR 0006](docs/engineering/adr/0006-white-label-architecture.md)), the Firestrike app is its own
app module, `app-firestrike`, next to the upstream apps. The shared code is changed as little as
possible, so the branch can be moved to every new upstream release.

- Application id: `io.github.celestial0579.firestrikemail` (debug builds: `.debug` suffix)
- Languages: English and German
- Flavor: `foss` only (no Google Play billing)
- Privacy: see [PRIVACY-FIRESTRIKE.md](PRIVACY-FIRESTRIKE.md)
- Genuine sources: see [Genuine sources](#genuine-sources) below

## Genuine sources

Firestrike Mail comes only from these two places:

- Google Play, developer **Celestial0579** (once the app is listed there)
- the [releases of this repository](https://github.com/Celestial0579/firestrike-mail/releases), account **Celestial0579**

Every other copy (other app stores, download sites, APKs sent by mail or chat) is not from me, even if it
carries the same name or icon.

How to check an APK from the releases page:

1. Each release has a file `SHA256SUMS` next to the APK. In the download folder run
   `sha256sum -c SHA256SUMS` (macOS: `shasum -a 256 -c SHA256SUMS`, Windows PowerShell:
   `Get-FileHash <file>.apk`) and compare with the line in `SHA256SUMS`.
2. Check the signing certificate: `apksigner verify --print-certs <file>.apk` must show the SHA-256
   fingerprint of the table below.

| Source | Signing certificate SHA-256 |
|---|---|
| GitHub releases | added with the first signed release |
| Google Play | added when the app is listed on Google Play |

Google Play signs the app with its own key, so the GitHub and the Google Play copies have different
fingerprints and cannot update each other: to switch, uninstall the app first (export your settings
before, see "Import settings").

### Echte Quellen (Deutsch)

Firestrike Mail gibt es nur bei Google Play (Entwickler **Celestial0579**, sobald die App dort steht) und
unter den [Releases dieses Repositorys](https://github.com/Celestial0579/firestrike-mail/releases). Alle
anderen Kopien (andere App-Stores, Download-Seiten, per Mail oder Chat geschickte APKs) stammen nicht von
mir, auch wenn sie denselben Namen oder dasselbe Symbol tragen.

Prüfen: Neben jeder APK liegt die Datei `SHA256SUMS`; `sha256sum -c SHA256SUMS` (Windows:
`Get-FileHash <datei>.apk`) muss passen. Der SHA-256-Fingerabdruck des Signaturzertifikats
(`apksigner verify --print-certs <datei>.apk`) muss mit der Tabelle oben übereinstimmen. Google Play
signiert mit einem eigenen Schlüssel: Die Kopie von GitHub und die von Google Play haben verschiedene
Fingerabdrücke und können sich nicht gegenseitig aktualisieren; zum Wechseln die App vorher
deinstallieren (Einstellungen vorher exportieren).

## What is different from the upstream apps

| Area | Firestrike Mail |
|------|-----------------|
| Name, icon, colors | Firestrike Mail, Firestrike symbol, Firestrike colors in light and dark theme, square edges |
| Usage data (telemetry) | none (`feature:telemetry:noop`) |
| Donations | none (`feature:funding:noop`): no donation screen, no reminder, no settings entry |
| OAuth | no client registrations (`FirestrikeOAuthConfigurationFactory` is empty); accounts sign in with user name and password |
| Remote feature flags | off: the remote catalog is not in the evaluator (upstream fix #12168, cherry-picked); checked in CI |
| Pinned feature flags | `FirestrikeFeatureFlagProvider` keeps upstream service sign-ins (Thundermail onboarding) and the unfinished Compose message lists off |
| Message list | square sender tiles (initial on a brand color, or the contact photo); defaults: sender above subject, swipe right to archive, swipe left to delete (see "Message list" below) |
| About screen, links | Firestrike texts; website, support and authors links point to this repository; "Privacy policy" entry links to [PRIVACY-FIRESTRIKE.md](PRIVACY-FIRESTRIKE.md) |
| Settings import | "Import settings" (file and QR code) works as upstream, with neutral texts |
| Store texts | `app-metadata/io.github.celestial0579.firestrikemail/` (en-US, de-DE) |
| Calendar and contacts | bottom bar Mail / Calendar / Contacts; calendar and contacts tabs read the calendars and address books on the device; setup of the sync hands off to DAVx5 (see "Calendar and contacts") |

### Message list

The message list is the upstream list (`LegacyMessageListFragment` with the classic rows), styled by the
Firestrike theme and by resources of `app-firestrike` that replace upstream resources of the same name. No
shared code is changed.

- `res/layout/message_list_item.xml` is a copy of the upstream row with a square sender tile instead of a
  circle. `MessageListItemLayoutTest` fails when an upstream release changes the view ids or view types of
  the upstream row; then copy the new upstream layout and make the same change again.
- `res/drawable/message_list_item_selection_background.xml`: square background of the check mark of a
  selected message.
- `res/values/inbox.xml`: tile colors from the dark brand roles (white initials), set as
  `contactPictureFallbackBackgroundColors` in `themes.xml`.
- `inbox/FirestrikeInboxDefaults.kt`: at app start, writes the Firestrike defaults (sender above subject,
  swipe right archive, swipe left delete) for each of these settings that was never saved. Settings the user
  changed or imported are kept; all of them can be changed in the settings.
- The upstream Compose message list rows and the new message list state are pinned off: they are unfinished
  upstream (off in all upstream apps; the Compose rows show the sender address instead of the name).

Not possible without changes to shared code, so not done: a separate subject line under the sender (subject
and preview share one text view), a "Focused / Other" split (upstream has no such classification), Firestrike
defaults as constants instead of written values, and square avatars in the Compose message list.

### Upstream text that can still be visible

- The User-Agent header of sent mail is `Firestrike Mail for Android` (can be turned off in the
  privacy settings). The SMTP greeting uses the fixed name `ehlo.thunderbird.net` of the shared mail
  code, so no device name is sent; changing it would need a change in shared code.
- The "learn more" link on the push information screen opens an upstream support article (the URL is a
  constant in shared code).
- The language setting offers English and German only. With any other system language the Android
  texts are English, while a few texts of the shared Compose screens can follow the system language
  (Compose resources cannot be filtered by language).
- Upstream issue templates and contributor documents in the repository itself are unchanged.

## Calendar and contacts

The app does not sync calendars or contacts itself. It shows what is on the device (Android
`CalendarContract` and `ContactsContract`, filled for example by DAVx5) and leaves creating and changing
entries to the calendar and contacts apps of the device (`ACTION_INSERT`, `ACTION_EDIT`).

| Module | Content |
|--------|---------|
| `feature/firestrike/common` | permission handling (asked on the first open of a tab, clear text when denied), square buttons, icons |
| `feature/firestrike/dav` | screen "Set up calendar and contacts": finds the CalDAV and CardDAV server of the mail domain (RFC 6764: DNS `SRV`/`TXT` records `_caldavs._tcp` and `_carddavs._tcp`, else `https://<domain>/.well-known/caldav` and `/.well-known/carddav`) and opens the DAVx5 login screen with the server URL and the user name. The password is typed in DAVx5 and never passed. Without DAVx5 the screen offers its F-Droid and Google Play pages. The module contains no DAVx5 code. |
| `feature/firestrike/calendar` | calendar tab: agenda (8 weeks) and month view |
| `feature/firestrike/contacts` | contacts tab: list with search, contact details (call, write email, show on map) |

The modules are used only by `app-firestrike`. The app module adds the bottom bar, the
`FirestrikeHomeActivity` with the calendar and contacts tabs and the hooks described in the next section
(`app-firestrike/src/main/kotlin/io/github/celestial0579/firestrikemail/shell/`).

## Changes to shared modules

One small addition: the About screen (`legacy/ui/legacy`, `AboutFragment.kt`) shows a "Privacy policy" entry
when the string `app_privacy_policy_url` is not empty. The shared default is empty, so the upstream apps
are unchanged; `app-firestrike` sets it to [PRIVACY-FIRESTRIKE.md](PRIVACY-FIRESTRIKE.md) (Google Play wants
the privacy policy linked in the app). `AboutPrivacyLinkTest` fails if a rebase drops the entry. Apart from
that the shared modules are unchanged; only the root `settings.gradle.kts` gets an `include` block for
the `:feature:firestrike:*` modules, next to the existing `app-firestrike` line. The Firestrike features are
attached from `app-firestrike` at run time, in `FirestrikeShellHooks` (registered in
`FirestrikeApp.onCreate()`):

- **Bottom bar on the mail screen.** When `com.fsck.k9.activity.MessageHomeActivity` starts, a Compose
  bottom bar is added to its `content_container` (`FrameLayout`, id from `legacy/ui/base`) and the
  existing children get a bottom margin of the bar height. The bar hides while the keyboard is open.
- **Setup after a new account.** When the mail screen starts and an account exists that the app has not
  seen before, the screen "Set up calendar and contacts" opens once. Accounts that existed before this
  version are not offered (`NewAccountTracker`).
- **Account settings entry.** When `com.fsck.k9.ui.settings.account.AccountSettingsFragment` is created
  for its main page (screen key `main`, argument `accountUuid`), the entry "Set up calendar and contacts"
  is added at the end of the page.

These hooks depend on the class names, the view id `content_container`, the screen key `main` and the
argument name `accountUuid` of the shared code. Check them after every upstream update (see "Moving to a
new upstream release").

## Licenses

The code is licensed under the Apache License, Version 2.0 ([LICENSE](LICENSE), [NOTICE](NOTICE)),
including all Firestrike changes.

**Exception: the Firestrike brand images.** These files are © 2026 Celestial0579, all rights reserved,
and are not covered by the Apache License:

- `app-firestrike/src/main/res/drawable/fs_symbol_*.xml`
- `app-firestrike/src/main/res/mipmap-anydpi-v26/fs_symbol.xml`
- `app-firestrike/src/main/res/drawable-nodpi/fs_app_logo.png`
- `app-firestrike/theme/src/commonMain/composeResources/drawable/firestrike_symbol.png`

Their use is governed by [MARKE.md](https://github.com/Celestial0579/firestrike-branding/blob/main/MARKE.md)
of the branding repository. If you publish a fork, replace them with your own images. The brand values in
`app-firestrike/src/main/res/values/firestrike.xml` are generated by the MIT-licensed tooling of that
repository.

The brand files are copies of the branding repository at the commit in `tools/branding/PIN`; never edit
them by hand. `tools/branding/check.sh` compares them byte by byte with that commit (it runs in CI). To
take a new brand version: change `PIN`, copy the files from `exporte/android/` and
`exporte/raster/site-icon-512.png` of the new commit, run the check.

## Build

Requirements: JDK 21 and about 16 GB of RAM for Gradle (the build uses `-Xmx10g`, see
`gradle.properties`).

```sh
./gradlew :app-firestrike:assembleFossDebug      # debug APK
./gradlew :app-firestrike:assembleFossRelease    # release APK, unsigned
./gradlew :app-firestrike:testFossDebugUnitTest  # unit tests
./gradlew :feature:firestrike:common:testDebugUnitTest :feature:firestrike:dav:testDebugUnitTest \
  :feature:firestrike:calendar:testDebugUnitTest :feature:firestrike:contacts:testDebugUnitTest
./gradlew :app-firestrike:lintFossDebug          # Android lint
sh tools/branding/check.sh                       # brand files match the pinned branding commit
sh tools/firestrike/check-remote-flags.sh        # remote feature flag catalog stays off
```

APKs end up in `app-firestrike/build/outputs/apk/foss/`. Release builds are unsigned; sign them with
your own key (`apksigner`).

A GitHub release carries only the signed APK and its checksum file, never an app bundle (AAB):

```sh
zipalign -P 16 -f 4 app-firestrike-foss-release-unsigned.apk aligned.apk
apksigner sign --ks <keystore> --out firestrike-mail-<version>.apk aligned.apk
apksigner verify --print-certs firestrike-mail-<version>.apk   # fingerprint must match "Genuine sources"
sha256sum firestrike-mail-<version>.apk > SHA256SUMS
gh release upload <tag> firestrike-mail-<version>.apk SHA256SUMS
``` The version follows the upstream release the branch is based on:
`versionName` is the upstream version, `versionCode` is major × 10000 + minor × 100 + Firestrike patch
level (26.1 → 260100).

## Continuous integration

`.github/workflows/firestrike-build.yml` runs on every push to `firestrike` and by hand
(workflow_dispatch). It uses no secrets:

1. checks: brand files, remote feature flag tripwire, no upstream workflows present
2. debug APK, unsigned release APK and a test-signed release APK with its `SHA256SUMS` (uploaded as
   artifacts), unit tests and lint of `app-firestrike`
   and the modules under `feature/firestrike/`
3. lint policy: upstream modules keep the upstream setting (warnings allowed, `config/lint/lint.xml`);
   `app-firestrike` and `feature/firestrike/*` must have no lint finding at all
   (`tools/firestrike/check-own-lint.py`)

### Upstream workflows

The upstream workflows (`.github/workflows/*`), `.github/dependabot.yml` and `.github/FUNDING.yml` are
deleted on this branch, so no upstream automation (issue and pull request bots, daily and release builds,
code scanning, translation updates) runs on this fork. The `checks` job fails if one of them comes back.

GitHub runs scheduled workflows and issue or pull request workflows from the default branch. Make
`firestrike` the default branch of the fork, or disable Actions for the other branches.

## Moving to a new upstream release

1. Fetch the new tag: `git fetch upstream tag THUNDERBIRD_<major>_<minor> --no-tags`
2. Rebase: `git rebase --onto THUNDERBIRD_<major>_<minor> <old tag> firestrike`
3. Conflicts:
   - Upstream workflow changed (modify/delete conflict): keep it deleted, `git rm <file>`.
   - `settings.gradle.kts`: keep the line `include(":app-firestrike", ":app-firestrike:theme")` and the
     `include` block of the `:feature:firestrike:*` modules below it.
   - `NOTICE`: keep the Firestrike lines at the end.
   - The cherry-picked remote flag fix: if upstream already contains it, drop the commit.
4. Compare `app-firestrike` with the new `app-k9mail`: `git diff <old tag> THUNDERBIRD_<major>_<minor> -- app-k9mail`.
   Take over new dependencies, Koin modules, manifest entries, build settings and test changes. Keep
   the Firestrike choices: noop funding, noop telemetry, empty OAuth, `foss` only, no badging,
   dependency guard or baseline profiles.
   Carry upstream changes of the message list row into the Firestrike copy:
   `git diff <old tag> THUNDERBIRD_<major>_<minor> -- legacy/ui/legacy/src/main/res/layout/message_list_item.xml`.
   If upstream removes the pinned message list flags (Compose list finished), the build breaks on purpose:
   check the new list in the Firestrike theme before dropping the pins and the layout copy.
5. Search the new upstream strings for brand names the user can see and override them in
   `app-firestrike/src/main/res/values/strings.xml` and `values-de/strings.xml`:
   `git grep -n -i -E "thunderbird|k-9|mozilla|thundermail" -- '*/src/main/res/values/*.xml' '*/src/main/res/values-de/*.xml'`
   Also check new hardcoded URLs: `git grep -n -E "https?://" -- '*.kt' '*.java'` (diff against the old tag).
6. Check the hooks of "Changes to shared modules": `MessageHomeActivity` still uses a layout with a
   `FrameLayout` `content_container`, `AccountSettingsFragment` still has the argument `accountUuid` and
   the main screen key `main` in `account_settings.xml`. Try the bottom bar and the account settings
   entry in a debug build.
7. Check new feature flags in `config/featureflag/thunderbird_mobile_featureflag.catalog.json`; pin
   flags that connect to upstream services in `FirestrikeFeatureFlagProvider` (a removed pinned flag
   breaks the build on purpose).
8. Update `versionName`, `versionCode` and the changelog in `app-firestrike/src/main/res/raw/`.
9. Run the commands from "Build"; push; CI must be green.
