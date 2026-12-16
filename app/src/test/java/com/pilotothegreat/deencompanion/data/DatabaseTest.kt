// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pilotothegreat.deencompanion.core.quran.QuranDestination
import com.pilotothegreat.deencompanion.core.text.ArabicText
import com.pilotothegreat.deencompanion.data.db.AppDatabase
import com.pilotothegreat.deencompanion.data.db.MIGRATION_6_7
import com.pilotothegreat.deencompanion.data.quran.QuranRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test fun migrate6To7KeepsFavoritesAndBookmarks() {
        helper.createDatabase(DB_NAME, 6).apply {
            execSQL("INSERT INTO BookmarkedVerse VALUES ('2:255', 2, 255, 'Al-Baqarah', 1000)")
            execSQL("INSERT INTO HadithBookEntity VALUES ('bukhari', 'Sahih al-Bukhari', 'Imam al-Bukhari', 20)")
            execSQL("INSERT INTO HadithBookEntity VALUES ('muslim', 'Sahih Muslim', 'Imam Muslim', 7000)")
            execSQL("INSERT INTO HadithEntity VALUES ('bukhari_1', 'bukhari', 1, 'إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ', 'Actions are by intentions', 'Umar', 'Sahih', 1)")
            execSQL("INSERT INTO HadithEntity VALUES ('bukhari_2', 'bukhari', 2, 'نص', 'Text', '', 'Sahih', 0)")
            execSQL("INSERT INTO TasbihRecord VALUES ('default', 3, '[]', 'سبحان الله', 33)")
            close()
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 7, true, MIGRATION_6_7)

        db.query("SELECT hadithId FROM FavoriteHadith").use {
            assertEquals(1, it.count)
            it.moveToFirst()
            assertEquals("bukhari_1", it.getString(0))
        }
        db.query("SELECT searchText FROM HadithEntity WHERE id = 'bukhari_1'").use {
            it.moveToFirst()
            assertTrue(it.getString(0).contains("انما الاعمال بالنيات"))
        }
        db.query("SELECT id, isComplete FROM HadithBookEntity ORDER BY id").use {
            it.moveToFirst()
            assertEquals("bukhari" to 0, it.getString(0) to it.getInt(1))
            it.moveToNext()
            assertEquals("muslim" to 1, it.getString(0) to it.getInt(1))
        }
        db.query("SELECT COUNT(*) FROM BookmarkedVerse").use {
            it.moveToFirst()
            assertEquals(1, it.getInt(0))
        }
        db.query("SELECT name FROM sqlite_master WHERE name = 'TasbihRecord'").use { assertEquals(0, it.count) }
    }

    private companion object {
        const val DB_NAME = "migration-test"
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class QuranRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    private val repository = QuranRepository(context, db.bookmarkDao())

    @After fun close() = db.close()

    @Test fun layoutCoversEveryAyahOn604Pages() = runTest {
        val quran = repository.quran()
        assertEquals(114, quran.surahs.size)
        assertEquals(604, quran.pages.size)
        assertEquals(6236, quran.pages.sumOf { it.verses.size })
        assertEquals((1..604).toList(), quran.pages.map { it.number })
    }

    @Test fun pageAndJuzLookups() = runTest {
        val quran = repository.quran()
        assertEquals(1, quran.pageOf(1, 7))
        assertEquals(42, quran.pageOf(2, 255))
        assertEquals(3, quran.juzOf(2, 255))
        assertEquals(604, quran.pageOf(114, 6))
        assertEquals(30, quran.juzOf(114, 6))
        assertTrue(quran.pages[41].verses.any { it.surah == 2 && it.number == 255 })
    }

    @Test fun searchIgnoresDiacritics() = runTest {
        val query = "الله الصمد"
        val hit = repository.search(query).verses.first { it.verse.surah == 112 && it.verse.number == 2 }
        // The query carries no harakat; the range comes back over the original, fully vowelled text.
        val matched = hit.verse.text.substring(hit.arabicMatch!!)
        assertEquals(ArabicText.normalize(query), ArabicText.normalize(matched))
        assertTrue("the match keeps its harakat", matched.any { it in 'ً'..'ٟ' })
    }

    @Test fun searchFindsSurahsByName() = runTest {
        // A name that is a whole surah's name is a destination, listed once and not again among the surahs.
        val found = repository.search("kahf")
        assertEquals(QuranDestination.SurahStart(18), found.destinations.first().destination)
        // A part of a name is a search through the names.
        assertEquals(18, repository.search("kah").surahs.first().number)
        assertEquals(2, (repository.search("al-baqarah").destinations.first().destination as QuranDestination.SurahStart).surah)
    }

    @Test fun searchFindsAyahsForTwoLetterWords() = runTest {
        listOf("لا", "ما", "إن").forEach { word ->
            assertTrue("$word should search the ayahs", repository.search(word).verses.isNotEmpty())
        }
        // One typed letter still only looks through the surah names.
        assertTrue(repository.search("ا").verses.isEmpty())
    }

    @Test fun bookmarksRoundTrip() = runTest {
        val verse = repository.quran().verse(2, 255)!!
        repository.setBookmark(verse, true)
        assertEquals(listOf(2 to 255), repository.bookmarks.first().map { it.surah to it.ayah })
        repository.setBookmark(verse, false)
        assertTrue(repository.bookmarks.first().isEmpty())
    }
}
