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
3. **Only when you choose it:**
   - remote images in an email, after you tap "show images" (or allow them in the settings);
   - links you open (they open in your browser), including the links in the About screen;
   - an OpenPGP app on your device, if you turn on encryption.

Nothing else. In particular the app does not contact upstream servers for feature flags, donations,
telemetry or OAuth sign-in. The upstream address for remote feature flags is still part of the shared
code, but the remote catalog is switched off (see FIRESTRIKE.md) and a CI check keeps it off.

## Data on the device

Accounts, settings and mail are stored only on the device. Settings export writes a file only where you
choose. Uninstalling the app removes its data.
