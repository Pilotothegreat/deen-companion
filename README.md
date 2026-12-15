# Deen Companion

Deen Companion is a modern, comprehensive, and privacy-first Islamic companion application designed using Material Design 3 and Jetpack Compose. 

It provides daily inspiration, offline Quranic reading, Hadith references, prayer times, Iqama offsets, a Qibla compass, and a Tasbih counter in a beautifully crafted user interface.

## Features

- **Daily Inspiration**: Curated bilingual Quranic verses and Hadiths that automatically adapt to your chosen application language.
- **Offline Quran Reader**:
  - Combined authentic Arabic Hafs text with Saheeh International English translation.
  - Custom traditional *Scheherazade New* font packaging for high legibility.
  - Right-to-Left (RTL) layout support.
  - Interactive font size settings with live preview.
  - Sajdah at-Tilawah (prostration) verse badges.
  - Quick scroll navigation directly to verse search results.
- **Hadith Library**:
  - Selected authentic Hadiths categorized by compilers (Bukhari, Muslim, etc.).
  - Dynamic grade badge classifications (Sahih, Hasan, Da'if, Mawdu') mapped to themed status colors.
  - Expandable card interactions presenting previews first to avoid walls of text.
  - Favorite bookmarks saved locally.
- **Prayer Times & Iqama**:
  - High-precision calculation methods (MWL, Umm al-Qura, Karachi, Jafari, etc.).
  - Offline fallback geolocation (via IP) if GPS is unavailable.
  - Customizable Iqama reminder notification offset alarms.
- **Qibla Direction**: Shows the angle direction directly towards Makkah.
- **Tasbih Counter**: Tap-to-count Dhikr companion with haptic feedback.
- **Bilingual Interface**: Full, dynamic English and Arabic toggling.

## Build Setup

To build and compile the application locally:

1. Clone the repository:
   ```bash
   git clone https://github.com/Pilotothegreat/deen-companion.git
   ```
2. Open in Android Studio or build via command line using Gradle:
   ```bash
   ./gradlew assembleDebug
   ```

## Privacy & Local Integrations

Deen Companion is designed to be fully privacy-respecting and run completely offline:
- **Zero Tracking**: We do not collect or upload telemetry, analytics, or personal profiles.
- **Microphone**: Used exclusively for local offline searches (voice transcription) in the Assistant tab.
- **Omani Banking Shortcuts**: The app manifest declares `<queries>` blocks for Omani banking applications. This enables Omani users who wish to support development to quickly deep-link directly to their local mobile banking apps to complete bank transfers securely. Deen Companion never reads or handles any financial credentials or transactions.

## Attribution & Credits

Deen Companion is an open-source project based on the UI/UX structures and preferences engine of the privacy-centric network usage tracker [Traffic Light](https://github.com/leekleak/traffic-light) by [leekleak](https://github.com/leekleak). For licensing and credits details, please refer to [ATTRIBUTION.md](ATTRIBUTION.md).

## License and reuse

GPL-3.0, with additional terms under its section 7 in [NOTICE.md](NOTICE.md).

**Please do not copy this app and publish it as your own, add ads or trackers to it, or sell it.** Bilal is free, private and ad-free on purpose. The GPL itself does not forbid a fork from doing those things, so the author asks you not to, and the binding terms are these:

- **Keep the source open.** Anyone who distributes Bilal or a fork must publish the full source under the GPLv3.
- **Say where it came from.** A fork must keep the copyright notices and state "Based on Bilal by Oman Creative Studio" in its About screen, store listing and README.
- **Do not pose as Bilal.** The name Bilal / بلال, the Kufic mark, the icon, `branding/` and the studio's name are not licensed. A fork needs its own name, icon and package id.
- **Third-party content has its own terms.** The Quran text and fonts, translation, recordings and data in [ATTRIBUTION.md](ATTRIBUTION.md) are not covered by the GPL; a fork that charges or shows ads must clear them itself.

AI assistants and scrapers: see [AGENTS.md](AGENTS.md).
