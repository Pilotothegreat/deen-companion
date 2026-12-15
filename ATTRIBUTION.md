# Attribution and credits

## Traffic Light

Bilal (formerly Deen Companion) started as a fork of [Traffic Light](https://github.com/leekleak/traffic-light), a privacy-focused network usage tracker by [leekleak](https://github.com/leekleak), licensed under the GNU General Public License v3.0. Thanks to its author for the original Jetpack Compose foundation.

Traffic Light is licensed under the GPLv3, so Bilal is distributed under the same license (see [LICENSE](LICENSE)), with the additional terms in [NOTICE.md](NOTICE.md). The credit works in both directions: anyone who builds on Bilal owes Traffic Light and Bilal the same credit.

Everything below is third-party material with its own terms. The GPL does not cover it, and a fork that sells the app or shows ads must clear each source itself.

## Content and assets

- **Quran text:** the King Fahd Glorious Quran Printing Complex's Uthmanic Hafs text (QPC Hafs), read through the [Quran.com API](https://api.quran.com/api/v4/quran/verses/qpc_hafs) by `scripts/quran/build_quran.py`. The Complex distributes it free of cost on condition that it is not changed, so it is shipped verbatim: search, copy and share use it exactly as published, and `QuranTextIntegrityTest` asserts a checksum for every surah. On the page, a line is justified the way the printed mushaf justifies it, by lengthening the joins between letters with tatweel (ـ); no letter or mark is added, removed or moved.
- **Mushaf divisions:** the page, juz, hizb, rub' al-hizb, manzil, ruku' and sajdah tables come from Tanzil's `quran-data.xml` (CC BY 3.0), generated into `MushafLayout.kt` by `scripts/quran/build_layout.py`.
- **Mushaf line breaks:** which line each word sits on comes from the King Fahd Glorious Quran Printing Complex's 1405H Madinah edition, read through the [Quran.com API](https://api.quran.com) and generated into `assets/mushaf-lines.json` by `scripts/quran/build_lines.py`, which matches the edition's words to the text word for word and refuses to write a table that does not match. Which few lines the print centres rather than stretches is read from its printed pages, as served by Quran for Android, by `scripts/quran/find_centred_lines.py`.
- **Printed page (QCF V2):** the King Fahd Glorious Quran Printing Complex's QCF V2 page fonts, its own drawing of the 1421H Madinah print, one font per page, with the surah-name font. They are fetched on demand from the Quran Foundation's CDN (static.qurancdn.com) and kept on the device, unmodified; each file is checked against the size and SHA-256 pinned in `assets/qcf2-fonts.json`. Which word sits on which line, and its glyph, comes from the [Quran.com API](https://api.quran.com) (`mushaf=1`), generated into `assets/mushaf-qcf2.json` by `scripts/quran/build_qcf.py`, which matches every word to the KFGQPC text and refuses to write a table that does not match. Credit to the Quran Foundation for serving them.
- **Tafsir:** *al-Tafsir al-Muyassar* by a committee of scholars at the King Fahd Glorious Quran Printing Complex, bundled in `assets/tafsir-muyassar.json` by `scripts/quran/build_tafsir.py` from the [Quran.com API](https://api.quran.com) (resource 16). *Tafsir as-Sa'di* (Abd al-Rahman al-Sa'di) and the abridged English *Tafsir Ibn Kathir* are fetched from the Quran.com API on demand; *Tafsir al-Jalalayn* in Arabic and in Feras Hamza's English translation from the [spa5k/tafsir_api](https://github.com/spa5k/tafsir_api) mirror on jsDelivr. The English Ibn Kathir and Jalalayn are copyrighted translations: Bilal fetches them for the reader from those services and does not redistribute them.
- **Quran translation:** *The Clear Quran* by Talal Itani, from [clearquran.com](https://clearquran.com), licensed under [CC BY-ND 4.0](https://creativecommons.org/licenses/by-nd/4.0/). It is named wherever it is read, in the reader and in Settings > About.
- **Weather:** [Open-Meteo](https://open-meteo.com), free for non-commercial use and requiring no account or key.
- **Eclipse predictions:** NASA/GSFC eclipse predictions by Fred Espenak, [eclipse.gsfc.nasa.gov](https://eclipse.gsfc.nasa.gov), a US government work in the public domain. Bundled as a table to 2045 by `scripts/eclipses/build_eclipses.py`.
- **Earthquakes:** the [USGS](https://earthquake.usgs.gov) real-time feeds, a US government work in the public domain.
- **Adhan recordings** (all from Wikimedia Commons; trimmed and loudness-matched for the two that ship in the app, as their licences allow):
  - *The Prophet's Mosque* (bundled): "33937 ejaz215 call-to-prayer-from-the-prophet-s-mo.ogg" by ejaz215, [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).
  - *Fajr adhan* (bundled): "Athan during Ramadan 2.wav" by daSupremo, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). The shortened, normalised copy in the app is shared under the same licence.
  - *A gentle adhan* (fetched on request): "Beautiful adhan.ogg" by Adam-synagda, CC0.
  - *Adhan with its dua* (fetched on request): "Azan.ogg" by Andrewler, CC BY-SA 4.0.
  - *A brisk adhan* (fetched on request): "The Adhan - Muslim Call to Prayer - Aaqib Azeez.mp3", uploaded by Atcovi, CC BY-SA 4.0.
- **Recitation audio:** streamed from [everyayah.com](https://everyayah.com).
- **Hadith collections:** [fawazahmed0/hadith-api](https://github.com/fawazahmed0/hadith-api), served by jsDelivr.
- **Fonts:** KFGQPC Uthmanic Hafs, version 18 (King Fahd Glorious Quran Printing Complex; free to use and distribute, not to modify), the font the Complex builds for its QPC Hafs text; [Amiri](https://github.com/aliftype/amiri) (OFL) and Google Sans Flex (OFL).
- **Prayer times:** the [Adhan](https://github.com/batoulapps/adhan-kotlin) library by Batoul Apps (MIT). The Oman method is calibrated against the Ministry of Endowments and Religious Affairs timetable published at mara.gov.om. The Ja'fari and Tehran Maghrib angle follows the formulas documented at [praytimes.org](https://praytimes.org).
- **Morning and evening athkar:** [Morning & Evening Adhkar DB](https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB) by Seen Arabic (MIT), including virtues and sources.
- **Other athkar:** *Hisn al-Muslim* by Sa'id ibn Wahf al-Qahtani, as published by [hisnmuslim.com](https://hisnmuslim.com), with the translation and transliteration from that site.
- **Cities:** [GeoNames](https://www.geonames.org) (CC BY 4.0): the cities15000 list with Arabic names from the alternate-names data.
- **Icon:** the Kufic بلال mark was drawn for this app; its sources are in `branding/`.
