// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.ui

import android.os.Build
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.pilotothegreat.deencompanion.ui.components.LocalGlassBackdrop
import com.pilotothegreat.deencompanion.ui.components.LocalChrome
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.produceState
import java.time.LocalDate
import com.pilotothegreat.deencompanion.core.prayer.DaySchedule
import com.pilotothegreat.deencompanion.ui.components.LocalFrost
import com.pilotothegreat.deencompanion.ui.home.LocalSky
import com.pilotothegreat.deencompanion.ui.home.rememberSky
import com.pilotothegreat.deencompanion.ui.home.SkyWash
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.pilotothegreat.deencompanion.ui.theme.Spacing
import com.pilotothegreat.deencompanion.BuildConfig
import com.pilotothegreat.deencompanion.R
import com.pilotothegreat.deencompanion.ui.settings.WhatsNewSheet
import com.pilotothegreat.deencompanion.ui.settings.UpdatePrompt
import com.pilotothegreat.deencompanion.data.update.UpdateChecker
import com.pilotothegreat.deencompanion.ui.navigation.UpdateKey
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.setValue
import com.pilotothegreat.deencompanion.data.settings.AppSettings
import com.pilotothegreat.deencompanion.ui.athkar.AthkarScreen
import com.pilotothegreat.deencompanion.ui.athkar.AthkarEditorScreen
import com.pilotothegreat.deencompanion.ui.athkar.AthkarSessionScreen
import com.pilotothegreat.deencompanion.ui.hadith.HadithBookScreen
import com.pilotothegreat.deencompanion.ui.hadith.HadithScreen
import com.pilotothegreat.deencompanion.ui.home.HomeScreen
import com.pilotothegreat.deencompanion.ui.location.LocationPickerScreen
import com.pilotothegreat.deencompanion.ui.theme.LocalAccessibility
import com.pilotothegreat.deencompanion.ui.navigation.AthkarEditorKey
import com.pilotothegreat.deencompanion.ui.navigation.AthkarKey
import com.pilotothegreat.deencompanion.ui.navigation.AthkarSessionKey
import com.pilotothegreat.deencompanion.ui.navigation.FloatingBarClearance
import com.pilotothegreat.deencompanion.ui.navigation.FloatingNavBar
import com.pilotothegreat.deencompanion.ui.navigation.LocalTabReselect
import com.pilotothegreat.deencompanion.ui.navigation.HadithBookKey
import com.pilotothegreat.deencompanion.ui.navigation.HadithKey
import com.pilotothegreat.deencompanion.ui.navigation.HomeKey
import com.pilotothegreat.deencompanion.ui.navigation.LocalBottomBarPadding
import com.pilotothegreat.deencompanion.ui.navigation.LocationKey
import com.pilotothegreat.deencompanion.ui.navigation.Navigator
import com.pilotothegreat.deencompanion.ui.onboarding.SetupSheet
import com.pilotothegreat.deencompanion.ui.navigation.QiblaKey
import com.pilotothegreat.deencompanion.ui.navigation.QuranKey
import com.pilotothegreat.deencompanion.ui.navigation.ReaderKey
import com.pilotothegreat.deencompanion.ui.navigation.ReliabilityKey
import com.pilotothegreat.deencompanion.ui.navigation.SettingsKey
import com.pilotothegreat.deencompanion.ui.navigation.TopLevel
import com.pilotothegreat.deencompanion.ui.qibla.QiblaScreen
import com.pilotothegreat.deencompanion.ui.quran.QuranScreen
import com.pilotothegreat.deencompanion.ui.reader.ReaderScreen
import com.pilotothegreat.deencompanion.ui.reliability.ReliabilityScreen
import com.pilotothegreat.deencompanion.ui.settings.SettingsScreen
import com.pilotothegreat.deencompanion.ui.settings.SettingsViewModel
import org.koin.androidx.compose.koinViewModel
/**
 * App shell over the Nav3 back stack. Phones get a floating pill bar that hides while scrolling;
 * wider windows keep a navigation rail. [destination] is a screen requested by a notification or widget.
 */
@Composable
fun DeenApp(settings: AppSettings, destination: NavKey? = null, onDestinationOpened: () -> Unit = {}) {
    // First run: a single sheet over Today asking for what the app needs, rather than a tour in
    // front of it. Someone upgrading has already made these choices, and a saved location is the
    // proof: asking them again would be the update introducing itself as a stranger.
    var setup by rememberSaveable(settings.onboardingCompleted) {
        mutableStateOf(!settings.onboardingCompleted && settings.location.isDefault)
    }
    var openCityPicker by rememberSaveable { mutableStateOf(false) }
    if (setup) {
        val setupViewModel: SettingsViewModel = koinViewModel()
        fun finish(shareUsage: Boolean, withCityPicker: Boolean) {
            setupViewModel.setAnalytics(shareUsage)
            setupViewModel.completeOnboarding()
            openCityPicker = withCityPicker
            setup = false
        }
        SetupSheet(onChooseCity = { finish(shareUsage = false, withCityPicker = true) }, onDone = { finish(it, withCityPicker = false) })
    }

    // Once, on the first launch of a new version. A changelog that keeps reappearing is an advert.
    val versionCode = BuildConfig.VERSION_CODE
    var showWhatsNew by rememberSaveable(versionCode) {
        mutableStateOf(!setup && settings.lastSeenVersionCode in 1 until versionCode)
    }
    val settingsViewModel: SettingsViewModel = koinViewModel()
    LaunchedEffect(versionCode) { settingsViewModel.markVersionSeen(versionCode) }
    if (showWhatsNew) {
        WhatsNewSheet(
            version = BuildConfig.VERSION_NAME,
            notes = stringResource(R.string.whats_new_body),
            onDismiss = { showWhatsNew = false },
        )
    }
    // The update pop-up, over whatever is open: raised by Today when an update has earned it, and by
    // the update notification.
    var showUpdate by rememberSaveable { mutableStateOf(false) }
    val updateState by settingsViewModel.updateState.collectAsStateWithLifecycle()
    (updateState as? UpdateChecker.State.Available)?.takeIf { showUpdate && !setup }?.let { available ->
        UpdatePrompt(available, settingsViewModel, onDismiss = { showUpdate = false })
    }

    // A stack per tab, each saved across process death like the single one it replaces.
    val stacks = TopLevel.entries.associateWith { rememberNavBackStack(it.key) }
    val currentTab = rememberSaveable { mutableStateOf(TopLevel.HOME) }
    val navigator = remember(currentTab) { Navigator(stacks, currentTab) }
    LaunchedEffect(destination) {
        when (destination) {
            null -> return@LaunchedEffect
            UpdateKey -> {
                // The notification's check may be a day old; look again so the dialog has the notes.
                if (updateState !is UpdateChecker.State.Available) settingsViewModel.checkForUpdates()
                showUpdate = true
            }
            else -> navigator.open(destination)
        }
        onDestinationOpened()
    }
    // "Choose a city" during first run lands on the picker rather than dropping someone on Today
    // beside the very prompt they just answered.
    LaunchedEffect(openCityPicker) {
        if (openCityPicker) {
            navigator.navigate(LocationKey)
            openCityPicker = false
        }
    }

    val adaptive = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    val compact = adaptive == NavigationSuiteType.ShortNavigationBarCompact ||
        adaptive == NavigationSuiteType.ShortNavigationBarMedium ||
        adaptive == NavigationSuiteType.NavigationBar
    val onTopLevel = navigator.isOnTopLevel
    val floatingBar = compact && onTopLevel
    val railType = if (!compact && onTopLevel) adaptive else NavigationSuiteType.None
    val barScroll = FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = FloatingToolbarExitDirection.Bottom)
    // Every screen change, including coming back to a tab, starts with the bar showing.
    LaunchedEffect(navigator.visible.last()) { barScroll.state.offset = 0f }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // Navigation is the one place the app kept moving in Simple mode: the theme swaps the motion
    // scheme, but a transition spec is read once when the entry is declared, so it never noticed.
    val pagesDue by settingsViewModel.khatmaPagesDue.collectAsStateWithLifecycle()
    val stillMotion = LocalAccessibility.current.reduceMotion
    val tabMotion = if (stillMotion) StillTabTransition else TabTransition

    NavigationSuiteScaffold(
        navigationSuiteType = railType,
        navigationItems = {
            TopLevel.entries.forEach { tab ->
                val selected = navigator.currentTab == tab
                NavigationSuiteItem(
                    selected = selected,
                    onClick = { navigator.selectTab(tab) },
                    icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                    navigationSuiteType = railType,
                )
            }
        },
    ) {
        // The sky over the day, behind every tab: what the frosted cards and the floating bar blur.
        val frost = rememberHazeState()
        val chrome = rememberHazeState()
        val zone = settings.zone
        val config = settings.prayerConfig
        val today by produceState(DaySchedule.forDate(LocalDate.now(zone), config), zone, config) {
            while (true) {
                value = DaySchedule.forDate(LocalDate.now(zone), config)
                kotlinx.coroutines.delay(60_000)
            }
        }
        val sky by rememberSky(today, zone)
        val paper = MaterialTheme.colorScheme.background
        val glassBackdrop = rememberLayerBackdrop {
            drawRect(paper)
            drawContent()
        }
        // Refraction needs a runtime shader, which Android 13 brings; someone who asked for a plainer look gets the frost.
        val accessibility = LocalAccessibility.current
        val liquid = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !accessibility.simpleMode && !accessibility.highContrast
        CompositionLocalProvider(
            LocalGlassBackdrop provides glassBackdrop.takeIf { liquid },
            LocalBottomBarPadding provides if (floatingBar) FloatingBarClearance else 0.dp,
            LocalFrost provides frost,
            LocalChrome provides chrome,
            LocalSky provides sky,
            LocalTabReselect provides navigator.reselected,
        ) {
            Box(Modifier.fillMaxSize().nestedScroll(barScroll)) {
              // Everything the bar floats over, and not the bar itself: the page paints its own colour under it so
              // the glass never samples a transparent pixel.
              Box(Modifier.fillMaxSize().then(if (liquid) Modifier.layerBackdrop(glassBackdrop) else Modifier)) {
                SkyWash(
                    sky = sky,
                    paper = MaterialTheme.colorScheme.background,
                    dark = MaterialTheme.colorScheme.background.luminance() < 0.5f,
                    modifier = Modifier.fillMaxSize().hazeSource(frost).hazeSource(chrome),
                )
                val entryProvider = entryProvider {
                        entry<HomeKey>(metadata = tabMotion) {
                            HomeScreen(
                                onOpenSettings = { navigator.navigate(SettingsKey) },
                                onOpenQibla = { navigator.navigate(QiblaKey) },
                                onOpenLocation = { navigator.navigate(LocationKey) },
                                onOpenAthkar = { navigator.navigate(AthkarSessionKey(it)) },
                                onOpenReliability = { navigator.navigate(ReliabilityKey) },
                                onOpenReader = navigator::navigate,
                                onUpdateAvailable = { showUpdate = true },
                            )
                        }
                        entry<QuranKey>(metadata = tabMotion) { QuranScreen(onOpenReader = navigator::navigate) }
                        entry<ReaderKey> { key -> ReaderScreen(key, onBack = navigator::back) }
                        entry<AthkarKey>(metadata = tabMotion) {
                            AthkarScreen(
                                onOpenCategory = { navigator.navigate(AthkarSessionKey(it)) },
                                onEditList = { navigator.navigate(AthkarEditorKey(it)) },
                            )
                        }
                        entry<AthkarSessionKey> { key ->
                            AthkarSessionScreen(key, onBack = navigator::back, onEdit = { navigator.navigate(AthkarEditorKey(key.categoryId)) })
                        }
                        entry<AthkarEditorKey> { key ->
                            AthkarEditorScreen(key, onBack = navigator::back, onDeleted = { navigator.open(AthkarKey) })
                        }
                        entry<HadithKey>(metadata = tabMotion) {
                            HadithScreen(onOpenBook = { navigator.navigate(HadithBookKey(it)) })
                        }
                        entry<HadithBookKey> { key -> HadithBookScreen(key, onBack = navigator::back) }
                        entry<QiblaKey> { QiblaScreen(onBack = navigator::back) }
                        entry<SettingsKey> {
                            SettingsScreen(
                                settings = settings,
                                onBack = navigator::back,
                                onOpenLocation = { navigator.navigate(LocationKey) },
                                onOpenReliability = { navigator.navigate(ReliabilityKey) },
                            )
                        }
                        entry<LocationKey> { LocationPickerScreen(onBack = navigator::back) }
                        entry<ReliabilityKey> {
                            val viewModel: SettingsViewModel = koinViewModel()
                            ReliabilityScreen(canScheduleExact = viewModel.canScheduleExactAlarms(), onBack = navigator::back)
                        }
                    }
                // Each stack is decorated on its own, so a tab that is not on screen keeps its
                // screens' saved state and view models until it is shown again.
                val entries = stacks.mapValues { (_, stack) ->
                    rememberDecoratedNavEntries(
                        backStack = stack,
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider,
                    )
                }
                val home = entries.getValue(TopLevel.HOME)
                NavDisplay(
                    // The screens are what the floating bar blurs as they pass under it.
                    modifier = Modifier.fillMaxSize().hazeSource(chrome),
                    entries = if (navigator.currentTab == TopLevel.HOME) home else home.take(1) + entries.getValue(navigator.currentTab),
                    onBack = navigator::back,
                    transitionSpec = { sharedAxis(forward = true, rtl = rtl, still = stillMotion) },
                    popTransitionSpec = { sharedAxis(forward = false, rtl = rtl, still = stillMotion) },
                    predictivePopTransitionSpec = { _ -> predictiveBack(still = stillMotion) },
                )
              }
                AnimatedVisibility(
                    visible = floatingBar,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    FloatingNavBar(
                        current = navigator.currentTab,
                        onSelect = navigator::selectTab,
                        scrollBehavior = barScroll,
                        badges = mapOf(TopLevel.QURAN to pagesDue),
                        modifier = Modifier.navigationBarsPadding().padding(bottom = Spacing.large),
                    )
                }
            }
        }
    }
}

/**
 * Switching tabs fades through: the old tab fades out, the new one fades and grows in. The new tab
 * starts at once rather than after the old one has gone; waiting made every tab a beat late.
 *
 * Nothing here reads the motion scheme, because a transition spec is read once when the entry is
 * declared. Reduce-motion is honoured by [still] instead, which the navigator swaps in wholesale —
 * the theme could switch the scheme all it liked and the app still slid and scaled its way between
 * every screen in Simple mode.
 */
private val TabTransition: Map<String, Any> = NavDisplay.transitionSpec {
    (fadeIn(tween(durationMillis = 180, delayMillis = 30)) + scaleIn(spring(stiffness = Spring.StiffnessMedium), initialScale = 0.97f)) togetherWith
        fadeOut(tween(durationMillis = 70))
}

/** The same, with the movement taken out: a plain cross-fade, short enough not to be a wait. */
private val StillTabTransition: Map<String, Any> = NavDisplay.transitionSpec {
    fadeIn(tween(durationMillis = 120)) togetherWith fadeOut(tween(durationMillis = 90))
}

/** Shared-axis slide on a spring for opening and closing screens; mirrored in right-to-left layouts. */
private fun sharedAxis(forward: Boolean, rtl: Boolean, still: Boolean): ContentTransform {
    if (still) return still()
    val direction = (if (forward) 1 else -1) * (if (rtl) -1 else 1)
    val slide = spring<IntOffset>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
    return (slideInHorizontally(slide) { direction * it / 5 } + fadeIn(tween(durationMillis = 180, delayMillis = 30))) togetherWith
        (slideOutHorizontally(slide) { -direction * it / 5 } + fadeOut(tween(durationMillis = 80)))
}

/** While swiping back, the leaving screen shrinks away and the previous one fades in. */
private fun predictiveBack(still: Boolean): ContentTransform =
    if (still) still() else fadeIn(tween(durationMillis = 200)) togetherWith (scaleOut(targetScale = 0.9f) + fadeOut())

/** No movement at all: what "reduce motion" has to mean if it is to mean anything. */
private fun still(): ContentTransform =
    fadeIn(tween(durationMillis = 120)) togetherWith fadeOut(tween(durationMillis = 90))
