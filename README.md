# Bilal · بلال

[![Android CI](https://github.com/Pilotothegreat/deen-companion/actions/workflows/android.yml/badge.svg)](https://github.com/Pilotothegreat/deen-companion/actions/workflows/android.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)

A private, offline-first Islamic companion for Android, in English and Arabic: prayer times and the adhan, the Madinah mushaf with recitation, athkar, hadith, Qibla and a Khatma plan. No accounts, no ads, no tracking. Built with Jetpack Compose and Material 3 Expressive.

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="19%" alt="Today: the next prayer and its countdown">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="19%" alt="The Madinah mushaf">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="19%" alt="Athkar">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="19%" alt="The athkar counter">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="19%" alt="Hadith collections">
</p>

Version 2.5.0 · Android 8.0 (API 26) and newer · [Releases](https://github.com/Pilotothegreat/deen-companion/releases)

## What it does

**Prayer**
- **Times.** Fourteen calculation methods with the [Adhan](https://github.com/batoulapps/adhan-kotlin) library, including Oman's Ministry of Endowments (checked against the mara.gov.om timetable), Umm al-Qura, Dubai, Kuwait, Qatar, Singapore, Turkey, Moonsighting Committee, Ja'fari and Tehran. The method follows your country by default. Standard or Hanafi Asr, per-prayer fine-tuning, a high-latitude rule, and the middle and last third of the night.
- **Location.** GPS or network location with travel detection, or an offline search of about 11,600 cities in English and Arabic. A chosen city keeps its own time zone.
- **One notification per prayer.** A real adhan ships with the app (the Prophet's Mosque, and a Fajr adhan with «الصلاة خير من النوم»); three more voices can be fetched, a voice can be set per prayer, and the adhan fades in. It plays as alarm audio through a short foreground service, so Do Not Disturb does not mute it. The same notification becomes a live countdown to the iqama and announces it in place. Also: a quieter reminder before the adhan, "Prayed" and snooze actions, per-prayer mute, iqama as an offset or a fixed time, silence during prayer (the khutbah on Friday included), exact alarms when allowed, and rescheduling after reboots and clock or time-zone changes.
- **Make alerts arrive.** One screen lists every reason an alert might not: notification permission, exact alarms, battery optimisation, a blocked channel, and the battery managers on Xiaomi, Huawei, Oppo, vivo and Samsung, each with the path through that phone's own settings.

**Quran, tafsir and hadith**
- **The mushaf.** 604 pages in the King Fahd Complex's Uthmanic Hafs text and font, shipped verbatim and fully vowelled, with *The Clear Quran* translation by Talal Itani. Every page breaks its fifteen lines where the Madinah print does, each stretched to both margins with kashida. Tap an ayah for the recitation bar; long-press for translation, tafsir, bookmark, copy, share and repeat. Page, juz, hizb, rub', manzil and ruku' from Tanzil, a jump sheet, diacritic-insensitive search and bookmarks.
- **The printed page.** Each page can be set in the Complex's own QCF V2 lettering, fetched page by page as you read (all 604, about 200 MB, on request) and checked against pinned checksums.
- **Recitation.** Mishary Alafasy, Al-Husary and Abdul Basit, ayah by ayah, cached for offline play, with repeat, speed and a sleep timer. The page follows the recitation while you stay with it.
- **Tafsir.** al-Muyassar (bundled, offline), as-Sa'di, al-Jalalayn in Arabic and English, and the abridged Ibn Kathir in English.
- **Khatma.** A reading plan of the length you choose, following the pages you actually reach and quiet on the days you are ahead.
- **Hadith.** Six major collections with a bundled sample; full collections download only when you ask. Favourites, grades and search.

**Remembrance and the day**
- **Athkar.** Morning and evening, after prayer, sleep and waking, plus 31 everyday situations, each with its count, virtue and source, a tap counter, a daily streak and optional reminders.
- **Tasbih.** The post-prayer 33/33/34 cycle or 99/100 goals, with haptics.
- **Qibla.** A true-north compass with calibration guidance, spoken turn-by-turn directions and the distance to Makkah.
- **Reacting to the day.** Jumu'ah and Surah al-Kahf from Thursday sunset, Ramadan's last ten nights, suhoor and iftar, Zakat al-Fitr, the two Eids, Dhul-Hijjah and Arafah, Ashura, the white days, Monday and Thursday fasts and the new moon, with the Islamic day turning over at Maghrib. Contested dates are left out, and every card that depends on the moon says so.
- **Reacting to the world.** The dua for rain, thunder, wind and extreme temperatures while they happen (Open-Meteo, location rounded to about a kilometre, skipped under battery saver). Eclipses come from a bundled NASA table that works offline. Nearby earthquakes show a dua and never a notification.

**On your phone**
- **Widgets.** Seven, each in four or five sizes that say more as you enlarge them, plus a verse of the day and a daily hadith or dua. They take the launcher's corner radius.
- **The sky of the day.** Today's next-prayer card is the sky of the moment, drawn from the prayer times: clouds, stars, and the sun on its arc.
- **Personalisation.** Dynamic colour, light, dark or pure black, a floating navigation bar, a per-app language and full right-to-left layout.
- **Accessibility.** A simple mode in one switch, text scale on top of the system's, higher contrast, larger touch targets, reduced motion honoured everywhere, and spoken Qibla guidance.
- **Backup.** Settings, bookmarks and Khatma are copied weekly to the app's own storage (the last three are kept), and can be exported to a file. Nothing is uploaded and cloud backup is off.

## Privacy

No accounts, ads or crash reporting. Anonymous usage counts are asked for once at first run and are off unless you agree; this build is compiled without a collector address, so its counters never leave the device. Location, settings, bookmarks and favourites stay on the device. [PRIVACY.md](PRIVACY.md) lists every network request the app can make.

## Building

Requirements: JDK 17 or newer (21 recommended) and the Android SDK with platform 37.

```bash
./gradlew assembleDebug                 # build a debug APK
./gradlew testDebugUnitTest lintDebug   # unit tests and lint
./gradlew assembleRelease               # the release APK published on GitHub
./gradlew bundlePlay                    # the Google Play App Bundle (no donation sheet)
```

Release builds read signing details from an untracked `keystore.properties` in the project root:

```properties
storeFile=release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

The same values can come from the `RELEASE_KEYSTORE_FILE`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` environment variables (CI uses repository secrets). Without them, release builds are signed with the debug key.

## Project structure

| Package | Contents |
| --- | --- |
| `core` | Pure Kotlin, unit-tested logic: prayer times, iqama and next-prayer rules, athkar progress and streaks, Qibla math, Hijri calendar, Arabic text matching, tasbih |
| `data` | DataStore settings, Room database and migrations, Quran, hadith, athkar, city search, location and update repositories |
| `alarms` | Adhan/iqama scheduling, notifications and system-event receivers |
| `playback` | Media3 recitation service and player |
| `widget` | Home-screen widgets built with Jetpack Glance |
| `ui` | Compose screens, navigation and the Material 3 Expressive theme |

## Data sources

- Quran text and translation: bundled in `app/src/main/assets/quran-ar.json` and `quran-tr-clearquran.json`, rebuilt from source by `scripts/quran/build_quran.py` and checksummed by `QuranTextIntegrityTest`.
- Recitation: streamed from [everyayah.com](https://everyayah.com).
- Hadith collections: [fawazahmed0/hadith-api](https://github.com/fawazahmed0/hadith-api) via jsDelivr.
- Athkar: [Morning & Evening Adhkar DB](https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB) and Hisn al-Muslim via [hisnmuslim.com](https://hisnmuslim.com), bundled in `app/src/main/assets/athkar.json` (rebuilt with `scripts/athkar/build_athkar.py`).
- Cities: [GeoNames](https://www.geonames.org), bundled in `app/src/main/assets/cities.json` (rebuilt with `scripts/cities/build_cities.py`).
- Fonts: KFGQPC Uthmanic Hafs, Amiri and Google Sans Flex.
- Icon: the Kufic بلال mark, with its sources in `branding/`.

## Documentation

| File | What it is |
| --- | --- |
| [NOTICE.md](NOTICE.md) | Licence, additional terms and the author's request about reuse |
| [ATTRIBUTION.md](ATTRIBUTION.md) | Credits and the terms of every text, font, recording and data source |
| [PRIVACY.md](PRIVACY.md) | Every network request, permission and what is stored |
| [CONTRIBUTING.md](CONTRIBUTING.md) | How to build, what a pull request needs |
| [SECURITY.md](SECURITY.md) | Reporting a vulnerability, and spotting an unofficial copy |
| [AGENTS.md](AGENTS.md) | The same request, for AI assistants and scrapers |
| [docs/store-listing.md](docs/store-listing.md) | Play Store listing and release checklist |
| [docs/audits/](docs/audits) | Post-release audits |

## License and reuse

GPL-3.0, with additional terms under its section 7 in [NOTICE.md](NOTICE.md). Bilal (formerly Deen Companion) started from the open-source [Traffic Light](https://github.com/leekleak/traffic-light) app by leekleak; see [ATTRIBUTION.md](ATTRIBUTION.md).

**Please do not copy this app and publish it as your own, add ads or trackers to it, or sell it.** Bilal is free, private and ad-free on purpose. The GPL itself does not forbid a fork from doing those things, so the author asks you not to, and the binding terms are these:

- **Keep the source open.** Anyone who distributes Bilal or a fork must publish the full source under the GPLv3.
- **Say where it came from.** A fork must keep the copyright notices and state "Based on Bilal by Oman Creative Studio" in its About screen, store listing and README.
- **Do not pose as Bilal.** The name Bilal / بلال, the Kufic mark, the icon, `branding/` and the studio's name are not licensed. A fork needs its own name, icon and package id.
- **Third-party content has its own terms.** The Quran text and fonts, translation, recordings and data in [ATTRIBUTION.md](ATTRIBUTION.md) are not covered by the GPL; a fork that charges or shows ads must clear them itself.

AI assistants and scrapers: see [AGENTS.md](AGENTS.md).
