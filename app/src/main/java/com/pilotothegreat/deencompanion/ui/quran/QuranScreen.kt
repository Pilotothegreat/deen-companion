// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.ui.quran

import com.pilotothegreat.deencompanion.ui.components.LocalListTop
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.height
import com.pilotothegreat.deencompanion.ui.components.HeaderFrost
import com.pilotothegreat.deencompanion.ui.components.HoldTopOnInsert
import com.pilotothegreat.deencompanion.ui.components.ScrollToTopOnReselect
import com.pilotothegreat.deencompanion.ui.components.rememberFrostReveal
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pilotothegreat.deencompanion.R
import com.pilotothegreat.deencompanion.core.quran.KhatmaProgress
import com.pilotothegreat.deencompanion.core.quran.QuranDestination
import com.pilotothegreat.deencompanion.data.quran.Bookmark
import com.pilotothegreat.deencompanion.data.quran.MushafLayout
import com.pilotothegreat.deencompanion.data.quran.Quran
import com.pilotothegreat.deencompanion.data.quran.QuranSearchResults
import com.pilotothegreat.deencompanion.data.quran.ResolvedDestination
import com.pilotothegreat.deencompanion.data.quran.Revelation
import com.pilotothegreat.deencompanion.data.quran.Surah
import com.pilotothegreat.deencompanion.ui.common.Formatters
import com.pilotothegreat.deencompanion.ui.common.currentLocale
import com.pilotothegreat.deencompanion.ui.common.isArabic
import com.pilotothegreat.deencompanion.ui.components.ConnectedChoice
import com.pilotothegreat.deencompanion.ui.components.EmptyState
import com.pilotothegreat.deencompanion.ui.components.LoadingBox
import com.pilotothegreat.deencompanion.ui.components.SearchField
import com.pilotothegreat.deencompanion.ui.components.SectionHeader
import com.pilotothegreat.deencompanion.ui.components.ShapeBadge
import com.pilotothegreat.deencompanion.ui.components.groupedRowColors
import com.pilotothegreat.deencompanion.ui.navigation.LocalBottomBarPadding
import com.pilotothegreat.deencompanion.ui.navigation.ReaderKey
import com.pilotothegreat.deencompanion.ui.theme.Spacing
import com.pilotothegreat.deencompanion.ui.theme.UthmanicHafs
import java.util.Locale
import org.koin.androidx.compose.koinViewModel

@Composable
fun QuranScreen(onOpenReader: (ReaderKey) -> Unit, viewModel: QuranViewModel = koinViewModel()) {
    val quran by viewModel.quran.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val lastReadPage by viewModel.lastReadPage.collectAsStateWithLifecycle()
    val surahCards by viewModel.surahCards.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var startingKhatma by rememberSaveable { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    // The same graded frost as Today's header: what passes beneath it is blurred, most at the top.
    val header = rememberHazeState()
    // The header's own height, measured. Scaffold's padding is updated during layout without a
    // recomposition, so a list that read it on the first frame kept no room for the header on a device.
    var headerPx by remember { mutableIntStateOf(0) }
    Scaffold(
        // The sky behind the tabs shows through; see SkyWash.
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                colors = com.pilotothegreat.deencompanion.ui.components.glassBarColors(),
                modifier = Modifier.onSizeChanged { headerPx = it.height },
                title = { Text(stringResource(R.string.quran)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        val headerTop = with(LocalDensity.current) { headerPx.toDp() }.coerceAtLeast(padding.calculateTopPadding())
        // The list runs the full height under the header and the controls, which
        // float over it on the frost, so its rows slide beneath them and fade instead of being cut off.
        val density = LocalDensity.current
        var controlsHeight by remember { mutableIntStateOf(0) }
        val listTop = headerTop + with(density) { controlsHeight.toDp() }
        val loaded = quran
        Box(Modifier.padding(bottom = padding.calculateBottomPadding()).fillMaxSize()) {
            Box(Modifier.fillMaxSize().hazeSource(header)) {
                CompositionLocalProvider(LocalListTop provides listTop) {
                    when {
                        loaded == null -> LoadingBox(Modifier.padding(top = listTop))
                        query.isNotBlank() -> SearchResults(results, loaded, onOpenReader)
                        // Nothing for the beat it takes to read the position and the plan, rather than a list that jumps.
                        tab == 0 && surahCards == null -> Unit
                        tab == 0 -> surahCards?.let { cards ->
                            SurahList(loaded, cards.lastReadPage, cards.khatma, onOpenReader, viewModel::cancelKhatma, scrollBehavior.state) { startingKhatma = true }
                        }
                        tab == 1 -> JuzList(loaded, onOpenReader)
                        else -> BookmarkList(bookmarks, loaded, onOpenReader, viewModel::removeBookmark)
                    }
                }
            }
            HeaderFrost(header, listTop, rememberFrostReveal(scrollBehavior.state))
            Column(Modifier.padding(top = headerTop).onSizeChanged { controlsHeight = it.height }) {
                SearchField(
                    query = query,
                    onQueryChange = viewModel::onQueryChange,
                    placeholder = stringResource(R.string.search_quran_hint, com.pilotothegreat.deencompanion.core.text.Numerals.localize("2:255", currentLocale())),
                    modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.small),
                )
                if (loaded != null && query.isBlank()) {
                    ConnectedChoice(
                        options = listOf(0, 1, 2),
                        selected = tab,
                        onSelect = { tab = it },
                        label = {
                            when (it) {
                                0 -> stringResource(R.string.surahs)
                                1 -> stringResource(R.string.juz_tab)
                                else -> stringResource(R.string.bookmarks)
                            }
                        },
                        // Tighter than a button's usual padding, so a longer label such as Bookmarks fits a third of the row.
                        contentPadding = PaddingValues(horizontal = Spacing.small),
                        modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.small),
                    )
                }
            }
        }
    }

    if (startingKhatma) {
        StartKhatmaDialog(
            currentPage = lastReadPage,
            onStart = { days, fromPage ->
                viewModel.startKhatma(days, fromPage)
                startingKhatma = false
            },
            onDismiss = { startingKhatma = false },
        )
    }
}

@Composable
private fun SurahList(
    quran: Quran,
    lastReadPage: Int,
    khatma: KhatmaProgress?,
    onOpenReader: (ReaderKey) -> Unit,
    onCancelKhatma: () -> Unit,
    bar: androidx.compose.material3.TopAppBarState,
    onStartKhatma: () -> Unit,
) {
    val locale = currentLocale()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    listState.HoldTopOnInsert()
    listState.ScrollToTopOnReselect(com.pilotothegreat.deencompanion.ui.navigation.TopLevel.QURAN, bar)
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = Spacing.large, end = Spacing.large, top = Spacing.medium + LocalListTop.current, bottom = Spacing.xxlarge + LocalBottomBarPadding.current),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        if (lastReadPage > 0) {
            item(key = "continue") {
                val firstVerse = quran.pages[lastReadPage - 1].verses.first()
                ContinueReadingCard(
                    page = lastReadPage,
                    surahName = surahName(quran.surah(firstVerse.surah), locale),
                    locale = locale,
                    onClick = { onOpenReader(ReaderKey(lastReadPage)) },
                    modifier = Modifier.animateItem().padding(bottom = Spacing.medium),
                )
            }
        }
        item(key = "khatma") {
            // One row, and only the one that applies: a running plan, or the offer to start one.
            if (khatma != null) {
                KhatmaCard(
                    progress = khatma,
                    onOpen = { onOpenReader(ReaderKey(it)) },
                    onCancel = onCancelKhatma,
                    modifier = Modifier.animateItem().padding(bottom = Spacing.medium),
                )
            } else {
                StartKhatmaRow(onStart = onStartKhatma, modifier = Modifier.animateItem().padding(bottom = Spacing.medium))
            }
        }
        itemsIndexed(quran.surahs, key = { _, surah -> surah.number }) { index, surah ->
            SegmentedListItem(
                colors = groupedRowColors(),
                onClick = { onOpenReader(ReaderKey(quran.pageOf(surah.number, 1))) },
                shapes = ListItemDefaults.segmentedShapes(index, quran.surahs.size),
                modifier = Modifier.animateItem(),
                leadingContent = { ShapeBadge(Formatters.number(surah.number, locale)) },
                supportingContent = { Text(surahDetails(surah, locale)) },
                trailingContent = if (locale.isArabic) {
                    null
                } else {
                    {
                        Text(
                            surah.nameArabic,
                            fontFamily = UthmanicHafs,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            ) {
                Text(surahName(surah, locale), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/**
 * The thirty ajza, each with where it begins, as a printed mushaf's index and Quran for Android's
 * Juz' tab list them: many read by the juz, and finding one meant searching for it by name.
 */
@Composable
private fun JuzList(quran: Quran, onOpenReader: (ReaderKey) -> Unit) {
    val locale = currentLocale()
    val starts = remember { MushafLayout.juzStarts.let { s -> (0 until s.size / 2).map { s[it * 2] to s[it * 2 + 1] } } }
    LazyColumn(
        contentPadding = PaddingValues(start = Spacing.large, end = Spacing.large, top = Spacing.medium + LocalListTop.current, bottom = Spacing.xxlarge + LocalBottomBarPadding.current),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(starts, key = { index, _ -> index }) { index, (surah, ayah) ->
            val page = quran.pageOf(surah, ayah)
            SegmentedListItem(
                colors = groupedRowColors(),
                onClick = { onOpenReader(ReaderKey(page)) },
                shapes = ListItemDefaults.segmentedShapes(index, starts.size),
                leadingContent = { ShapeBadge(Formatters.number(index + 1, locale)) },
                supportingContent = {
                    Text(stringResource(R.string.page_of_surah, Formatters.number(page, locale), verseReference(quran.surah(surah), ayah, locale)))
                },
            ) {
                Text(stringResource(R.string.juz_number, Formatters.number(index + 1, locale)), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(page: Int, surahName: String, locale: Locale, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(Modifier.padding(Spacing.xlarge), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.large)) {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.continue_reading), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.page_of_surah, Formatters.number(page, locale), surahName), style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun BookmarkList(
    bookmarks: List<Bookmark>,
    quran: Quran,
    onOpenReader: (ReaderKey) -> Unit,
    onRemove: (Bookmark) -> Unit,
) {
    if (bookmarks.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.BookmarkBorder,
            title = stringResource(R.string.no_bookmarks),
            body = stringResource(R.string.no_bookmarks_body),
        )
        return
    }
    val locale = currentLocale()
    LazyColumn(
        contentPadding = PaddingValues(start = Spacing.large, end = Spacing.large, top = Spacing.medium + LocalListTop.current, bottom = Spacing.xxlarge + LocalBottomBarPadding.current),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(bookmarks, key = { _, b -> "${b.surah}:${b.ayah}" }) { index, bookmark ->
            val surah = quran.surah(bookmark.surah)
            SegmentedListItem(
                colors = groupedRowColors(),
                onClick = { onOpenReader(ReaderKey(quran.pageOf(bookmark.surah, bookmark.ayah), bookmark.surah, bookmark.ayah)) },
                shapes = ListItemDefaults.segmentedShapes(index, bookmarks.size),
                modifier = Modifier.animateItem(),
                supportingContent = {
                    Text(
                        quran.verse(bookmark.surah, bookmark.ayah)?.text.orEmpty(),
                        fontFamily = UthmanicHafs,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    )
                },
                trailingContent = {
                    IconButton(onClick = { onRemove(bookmark) }) {
                        Icon(Icons.Rounded.BookmarkRemove, contentDescription = stringResource(R.string.remove_bookmark))
                    }
                },
            ) {
                Text(verseReference(surah, bookmark.ayah, locale), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SearchResults(results: QuranSearchResults?, quran: Quran, onOpenReader: (ReaderKey) -> Unit) {
    when {
        results == null -> LoadingBox()
        results.isEmpty -> EmptyState(icon = Icons.Rounded.SearchOff, title = stringResource(R.string.no_results))
        else -> {
            val locale = currentLocale()
            val highlight = SpanStyle(
                background = MaterialTheme.colorScheme.tertiaryContainer,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            LazyColumn(
                contentPadding = PaddingValues(start = Spacing.large, end = Spacing.large, top = LocalListTop.current, bottom = Spacing.xxlarge + LocalBottomBarPadding.current),
                verticalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                // What the query named outright comes first: someone who typed "ayat al kursi" is not
                // looking for a list of everywhere those words appear.
                if (results.destinations.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.jump_to), Modifier.padding(start = 0.dp)) }
                    itemsIndexed(results.destinations, key = { _, d -> "jump-${d.destination}" }) { index, found ->
                        DestinationRow(
                            found = found,
                            quran = quran,
                            locale = locale,
                            shapes = ListItemDefaults.segmentedShapes(index, results.destinations.size),
                            onOpenReader = onOpenReader,
                        )
                    }
                }
                if (results.surahs.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.surahs), Modifier.padding(start = 0.dp)) }
                    itemsIndexed(results.surahs, key = { _, s -> "surah-${s.number}" }) { index, surah ->
                        SegmentedListItem(
                            colors = groupedRowColors(),
                            onClick = { onOpenReader(ReaderKey(quran.pageOf(surah.number, 1))) },
                            shapes = ListItemDefaults.segmentedShapes(index, results.surahs.size),
                            modifier = Modifier.animateItem(),
                            leadingContent = { ShapeBadge(Formatters.number(surah.number, locale)) },
                            supportingContent = { Text(surahDetails(surah, locale)) },
                        ) { Text(surahName(surah, locale)) }
                    }
                }
                if (results.verses.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.ayahs), Modifier.padding(start = 0.dp)) }
                    itemsIndexed(results.verses, key = { _, m -> "verse-${m.verse.surah}:${m.verse.number}" }) { _, match ->
                        val verse = match.verse
                        Card(
                            onClick = { onOpenReader(ReaderKey(quran.pageOf(verse.surah, verse.number), verse.surah, verse.number)) },
                            modifier = Modifier.animateItem(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            Column(Modifier.padding(Spacing.large), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                                Text(
                                    verseReference(quran.surah(verse.surah), verse.number, locale),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    highlighted(verse.text, match.arabicMatch, highlight),
                                    fontFamily = UthmanicHafs,
                                    fontSize = 22.sp,
                                    lineHeight = 40.sp,
                                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (!locale.isArabic || match.translationMatch != null) {
                                    Text(
                                        highlighted(verse.standaloneTranslation, match.translationMatch, highlight),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * One place the query named: a passage by its name, an ayah, a surah, a juz or a page.
 *
 * The line underneath says where it is, because "Ayat al-Kursi" is a name and "Al-Baqarah 2:255" is
 * the place, and someone reading the list is choosing between places.
 */
@Composable
private fun DestinationRow(
    found: ResolvedDestination,
    quran: Quran,
    locale: Locale,
    shapes: ListItemShapes,
    onOpenReader: (ReaderKey) -> Unit,
) {
    val destination = found.destination
    val verse = found.verse
    val title = when (destination) {
        is QuranDestination.Ayah -> destination.passage?.let { stringResource(it.label) }
            ?: verseReference(quran.surah(destination.surah), destination.ayah, locale)
        is QuranDestination.SurahStart -> surahName(quran.surah(destination.surah), locale)
        is QuranDestination.Page -> stringResource(R.string.page_tab) + " " + Formatters.number(destination.number, locale)
        is QuranDestination.Juz -> stringResource(R.string.juz_number, Formatters.number(destination.number, locale))
    }
    val subtitle = when (destination) {
        is QuranDestination.Ayah -> {
            val surah = quran.surah(destination.surah)
            val passage = destination.passage
            if (passage != null && !passage.isSingleAyah) {
                "${surahName(surah, locale)} " + stringResource(
                    R.string.ayah_range,
                    Formatters.number(surah.number, locale),
                    Formatters.number(passage.ayah, locale),
                    Formatters.number(passage.lastAyah, locale),
                )
            } else {
                verseReference(surah, destination.ayah, locale).takeIf { passage != null }
                    ?: verse?.standaloneTranslation.orEmpty()
            }
        }
        is QuranDestination.SurahStart -> surahDetails(quran.surah(destination.surah), locale)
        is QuranDestination.Page, is QuranDestination.Juz ->
            verse?.let { verseReference(quran.surah(it.surah), it.number, locale) }.orEmpty()
    }
    val icon = when (destination) {
        is QuranDestination.Ayah -> if (destination.passage != null) Icons.Rounded.Star else Icons.AutoMirrored.Rounded.MenuBook
        is QuranDestination.SurahStart -> Icons.AutoMirrored.Rounded.MenuBook
        is QuranDestination.Page, is QuranDestination.Juz -> Icons.Rounded.Bookmarks
    }
    SegmentedListItem(
        onClick = {
            onOpenReader(ReaderKey(found.page, verse?.surah ?: 0, verse?.number ?: 0))
        },
        shapes = shapes,
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        leadingContent = { Icon(icon, contentDescription = null) },
        supportingContent = if (subtitle.isBlank()) null else {
            { Text(subtitle, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        },
    ) { Text(title, style = MaterialTheme.typography.titleMedium) }
}

private fun highlighted(text: String, range: IntRange?, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(text)
    if (range != null) addStyle(style, range.first, range.last + 1)
}

@Composable
internal fun surahName(surah: Surah, locale: Locale): String =
    if (locale.isArabic) stringResource(R.string.surah_title, surah.nameArabic) else surah.nameEnglish

@Composable
internal fun surahDetails(surah: Surah, locale: Locale): String {
    val revelation = stringResource(if (surah.revelation == Revelation.MECCAN) R.string.meccan else R.string.medinan)
    val verses = pluralStringResource(R.plurals.verse_count, surah.verses.size, Formatters.number(surah.verses.size, locale))
    return "$revelation · $verses"
}

@Composable
internal fun verseReference(surah: Surah, ayah: Int, locale: Locale): String =
    "${surahName(surah, locale)} ${Formatters.number(surah.number, locale)}:${Formatters.number(ayah, locale)}"
