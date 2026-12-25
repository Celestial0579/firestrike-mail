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
| About screen, links | Firestrike texts; website, support and authors links point to this repository |
| Settings import | "Import settings" (file and QR code) works as upstream, with neutral texts |
| Store texts | `app-metadata/io.github.celestial0579.firestrikemail/` (en-US, de-DE) |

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
./gradlew :app-firestrike:lintFossDebug          # Android lint
sh tools/branding/check.sh                       # brand files match the pinned branding commit
sh tools/firestrike/check-remote-flags.sh        # remote feature flag catalog stays off
```

APKs end up in `app-firestrike/build/outputs/apk/foss/`. Release builds are unsigned; sign them with
your own key (`apksigner`). The version follows the upstream release the branch is based on:
`versionName` is the upstream version, `versionCode` is major × 10000 + minor × 100 + Firestrike patch
level (26.1 → 260100).

## Continuous integration

`.github/workflows/firestrike-build.yml` runs on every push to `firestrike` and by hand
(workflow_dispatch). It uses no secrets:

1. checks: brand files, remote feature flag tripwire, no upstream workflows present
2. debug APK, unsigned release APK (uploaded as artifacts), unit tests and lint of `app-firestrike`
3. lint policy: upstream modules keep the upstream setting (warnings allowed, `config/lint/lint.xml`);
   `app-firestrike` itself must have no lint finding at all (`tools/firestrike/check-own-lint.py`)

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
   - `settings.gradle.kts`: keep the line `include(":app-firestrike", ":app-firestrike:theme")`.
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
6. Check new feature flags in `config/featureflag/thunderbird_mobile_featureflag.catalog.json`; pin
   flags that connect to upstream services in `FirestrikeFeatureFlagProvider` (a removed pinned flag
   breaks the build on purpose).
7. Update `versionName`, `versionCode` and the changelog in `app-firestrike/src/main/res/raw/`.
8. Run the commands from "Build"; push; CI must be green.
