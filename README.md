<img src="screenshots/icon-512.png" width="96" alt="">

# Connections

An address book in plain lists, which can sync with your own contacts server. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 12 or later.

| | | | |
|---|---|---|---|
| ![Connections, A to Z](screenshots/1-list.png) | ![A person](screenshots/2-person.png) | ![Sharing and recent calls](screenshots/3-calls.png) | ![Settings](screenshots/4-settings.png) |

## Features

- **Lists:** everyone, favorites and your own groups, with search.
- **A person:** press to call, write, email, open a map or a website.
- **Sync:** Nextcloud, iCloud, Zoho or another CardDAV server, without DAVx5.
- **Tidying:** merge duplicates, or share and delete several at once.
- **Birthdays:** with or without a year, added to the calendar if you like.
- **Files:** open and save contact cards, with automatic backups.
- **Other apps:** Messaging, Mailbox and others can show, add and pick people.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- Photos are not shown on this screen. They are kept as they are.
- A server away from home needs `https`.

## Install

Download [enishi.apk](https://github.com/wanderwildwood/enishi/releases/latest/download/enishi.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

Nothing is sent anywhere unless you sign in to your own contacts server, and then the app syncs only with that server. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

The sync engine is adapted from [DAVx5](https://github.com/bitfireAT/davx5-ose) by bitfire web engineering (GPL-3.0), with their dav4jvm (MPL-2.0) and synctools (GPL-3.0) libraries, each with its own license file. The rest is not a fork. What it does is modeled on [Fossify Contacts](https://github.com/FossifyOrg/Contacts). Interface with Mudita's [MMD](https://github.com/mudita/MMD), icons from Material Symbols (Apache 2.0).

[GPL-3.0-only](LICENSE). Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
