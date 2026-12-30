# 縁 enishi — Connections

An address book for an E Ink phone. Built for the
[Mudita Kompakt](https://mudita.com/products/kompakt/), and it will install on any Android 12
device.

*Enishi* is 縁, the ties between people. The word means the thread that runs from one person to
another, not a list of names.

Not a fork of a contacts app: the address book is written in Kotlin and Jetpack Compose, and the
server sync is adapted from [DAVx5](https://github.com/bitfireAT/davx5-ose) (see License below).
It uses Mudita's own [MMD](https://github.com/mudita/MMD) design system, and is drawn in the same
hand as Handset and Messaging: a plain list under All / Favorites / Groups tabs, a cog for
settings, and a person's page of plain rows, a press on a number to call it. What it does is
modeled on [Fossify Contacts](https://github.com/FossifyOrg/Contacts), which sets the bar for a
contacts app that is free software.

| | |
|---|---|
| ![Connections, A to Z](../screenshots/1-list.png) | ![A person: every number a row that calls, the bubble at its end to write](../screenshots/2-person.png) |
| ![Further down a person: sharing, and their recent calls](../screenshots/3-calls.png) | ![Settings: sorting, names, a contacts server, files](../screenshots/4-settings.png) |

## Why it exists

A contacts app is the one every other app leans on. Messaging asks it to show a person, add a
number or pick someone for a card; Mailbox asks it to add a sender or find a recipient. This is
the address book those apps can count on, drawn for sixteen grays and a list that moves a page
at a time.

## What it does

- **Everyone in one plain list**, in the phone's own language and order, under three tabs:
  All, Favorites, and Groups. A group opens to the people in it.
- **Groups you make yourself.** New group is the first row of the Groups tab. On a group's page
  the + ticks people into it, the pencil renames or deletes it, and a long press on anyone
  starts choosing people to take out. Nobody is deleted with a group.
  The tab last chosen is the one the app opens on.
- **Its own sync, without DAVx5.** Under Settings, Contacts server, pick Nextcloud, iCloud, Zoho
  or another CardDAV server, sign in with an app password, and choose which address books to keep
  here, or make a new one there. Where Home is signed in to a Nextcloud, one row, **Use the
  phone's Nextcloud account**, takes that account instead, with no password to type; when Home
  signs out, so does this, and your contacts stay on the phone. Changes go both ways, every 15 minutes, hour or 4 hours as you
  choose (on Wi-Fi only, if you like), and when a person was changed on both sides, both copies
  are kept. The password goes only over https, or over plain http to an address at home or on a
  VPN; away from home, plain http is refused before anything is sent. A contact's photo given as
  a link is fetched only from your own server.
- **A swipe down at the top of a tab syncs** the contacts now, through the app's own sync or DAVx5.
- **Favorites as the phone keeps them**: a star on a person's page puts them under Favorites
  here and in the Handset app's Favorites.
- **Choose several at once** with a long press, then merge, share or delete them together.
- **Merge duplicates by hand**: choose whose name stays, and every number, address, note and
  photo the others have is added to that person, nothing written twice. A copy a messenger keeps
  is joined rather than deleted.
- **A person's page of plain rows**: a press on a number, or the handset at its end, calls it
  through the phone app, and the speech bubble beside the handset writes to it; a press on an email address writes to it, on an
  address opens it in a map app, on a website opens it. A long press on any of them copies it.
- **Recent calls** on a person's page, drawn as Handset's Recents are, at the foot of the page: the last five with them, an
  arrow for the way each went, when and how long, and All calls for the rest. The call log is
  asked for the first time, from a row that says so, and read on the phone only.
- **Field Kit**, when it is on the phone: a person's page can add them to its emergency card.
  Field Kit shows the name and number and asks before it keeps them. (Medicine chooses a
  medicine's pharmacy and doctor from Connections on its own page.)
- **Search** by any part of a name, a run of digits from any number, or part of an email
  address or a company. Accents and capitals do not count.
- **Edits only what changed.** A photo, a ringtone or a messenger handle written by another app
  is never touched by a save here, because nothing here edits it.
- **Birthdays with or without a year**, entered in the order the phone writes a date. A switch
  under the birthday, **Add to calendar**, puts it in a "Birthdays" calendar kept on the phone,
  every year, shown by any calendar app. Where the contacts' own server already keeps one —
  Nextcloud's "Contact birthdays", Google's birthdays — it says so instead of offering the switch.
  Change the name or the day here and the calendar follows.
- **Contact cards (.vcf)**: open one received in a message and add the person from it; read a
  whole address book from another phone, with anyone already here left alone rather than added
  twice; save everyone to one file any phone can read; share a person as a card.
- **Automatic backups**: everyone saved to a folder you choose, every day or every week, the
  newest ten files kept.
- **Answers every standard request other apps make**: show a person, add someone, add a number
  or an address to someone, show or add the sender of an email, pick a person, a number, an
  email address or a postal address. Done, it goes back to the app that asked.
- **Messaging's New message works without the phone's own Contacts app**: a box to type a
  number, Create Group to tick several people and write to all of them, or one tap for one
  person. Where the phone's own Contacts app is still on, Messaging is sent to its screen.
- **Dark mode**, a switch in Settings; the app also follows the phone's own dark setting.
- **Accounts.** Where a phone syncs contacts to an account, new people go where most already
  are, or wherever you choose.

## What it does not do

No photographs: a face the size of a list row is a gray smudge on this screen, so none are
shown — and none are lost, because a save leaves them where they are. Nothing is sent anywhere
unless you sign in to your own contacts server, and then only the sync with that server goes out.

## Where this is up to

What it writes is worked out by plain code that is unit tested on its own: which
rows a save adds, changes and deletes; how vCards from 2.1 to 4.0 read, including old phones'
quoted-printable in other character sets; dates without a year; search; who in a file is
already here; what a merge adds and what it leaves.

Every screen has been driven on an Android 12 emulator the size of a Kompakt, and so has every
request Messaging and Mailbox make of it: Messaging's real "Attach a contact" came back as the
right contact card, and its "Add to contacts" saved the number it handed over.

## Building

```
./gradlew assembleDebug
```

A release build needs a keystore at `signing/signing.keystore` with a matching
`signing/signing.properties`. There is no fallback key in this repository: without one, a
release build comes out unsigned rather than wrongly signed.

## Getting it, and keeping it

Download <https://github.com/wanderwildwood/enishi/releases/latest/download/enishi.apk> and
sideload it. That address always points at the newest release, and every release publishes a
`.sha256` beside the APK if you would rather check than trust.

For updates without doing this by hand, add this repository to
[Obtainium](https://github.com/ImranR98/Obtainium):

    https://github.com/wanderwildwood/enishi

It will offer each new release as it appears. **The application id is settled** — updates
install over what you have, keeping your settings and anything the app has stored.

Questions, ideas, or just saying hello: the wander the dev Discord, <https://discord.gg/UMW8yJg7dQ>

## License

GPL-3.0-only. See [LICENSE](../LICENSE).

Copyright (C) 2026 wander wildwood

This program is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, version 3.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See
the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program. If
not, see <https://www.gnu.org/licenses/>.

An address book is a list of everyone a person knows. Copyleft means nobody can ship this code
with something added that they will not show you.

Icons are from Material Symbols, Apache 2.0.

The sync engine is adapted from [DAVx5](https://github.com/bitfireAT/davx5-ose) by bitfire web
engineering, GPL-3.0, and carries their dav4jvm (MPL-2.0, in `dav4jvm/`) and synctools (GPL-3.0,
in `synctools/`) libraries, each with its own license file.
