# Firestrike Mail: privacy note

Firestrike Mail collects no usage data and has no telemetry, no crash reporting service, no ads, no
donation service and no remote feature flags. It has no server of its own.

## What the app connects to

1. **Your mail servers.** IMAP, POP3 and SMTP servers of the accounts you add, with the settings you
   confirm. Besides your mail, the app sends:
   - to IMAP servers the app name and version (IMAP `ID` command), as most mail apps do;
   - to SMTP servers the fixed greeting name `ehlo.thunderbird.net` instead of a device name or address
     (`EHLO` command, from the shared mail code);
   - in sent mail a `User-Agent` header `Firestrike Mail for Android`. You can turn it off in the
     privacy settings.
2. **Server setup lookups (only while you add an account).** To fill in the server settings for your
   email address, the app asks:
   - your email provider: `autoconfig.<your domain>` and `<your domain>/.well-known/autoconfig/`
     (over HTTPS, and also over plain HTTP); the requests contain your email domain, not your full
     address;
   - the public ISPDB of the upstream project at `https://autoconfig.thunderbird.net/v1.1/<your domain>`,
     a public directory of mail server settings; the request contains your email domain, not your full
     address;
   - the DNS `MX` record of your domain, and then the same lookups for the domain of your mail server.
     The DNS lookup uses the device's DNS servers. If the DNS library cannot find them, it falls back to
     public DNS resolvers built into the library.
   You can skip the lookups by entering the server settings by hand.
3. **Calendar and contacts setup (only when you tap "Find server").** To find the calendar and contacts
   server of your mail domain (RFC 6764), the app asks:
   - the DNS records `_caldavs._tcp.<your domain>` and `_carddavs._tcp.<your domain>` (`SRV`, and
     `TXT` for the path), with the same DNS library and DNS servers as the server setup lookups;
   - `https://<your domain>/.well-known/caldav` and `/.well-known/carddav` (or the server named in the
     DNS record), following up to five redirects, never from HTTPS to plain HTTP. The requests contain no
     user name and no password.
   The app then opens DAVx5 with the server address and your user name. The password is typed in DAVx5;
   Firestrike Mail never passes it. If DAVx5 is not installed, the app offers its F-Droid and Google Play
   pages, which open only when you tap them. To see whether DAVx5 is installed, the app declares a
   package query for DAVx5 (`at.bitfire.davdroid`) and no other app.
4. **Only when you choose it:**
   - remote images in an email, after you tap "show images" (or allow them in the settings);
   - links you open (they open in your browser), including the links in the About screen;
   - an OpenPGP app on your device, if you turn on encryption.

Nothing else. In particular the app does not contact upstream servers for feature flags, donations,
telemetry or OAuth sign-in. The upstream address for remote feature flags is still part of the shared
code, but the remote catalog is switched off (see FIRESTRIKE.md) and a CI check keeps it off.

## Data on the device

Accounts, settings and mail are stored only on the device.

**Permissions for calendar and contacts.** The calendar tab asks for `READ_CALENDAR` and the contacts
tab for `READ_CONTACTS`, each the first time you open the tab. The app only reads: it shows your events
and contacts and does not change, copy or send them. New and changed events and contacts open in the
calendar and contacts apps of the device. If you deny a permission, the tab explains what it needs and
the rest of the app works as before. `READ_CONTACTS` is also used by the shared mail code for address
suggestions when you write an email. Settings export writes a file only where you
choose. Uninstalling the app removes its data.
