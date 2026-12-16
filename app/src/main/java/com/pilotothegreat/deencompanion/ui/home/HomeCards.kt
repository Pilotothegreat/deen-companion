// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.ui.home

import com.pilotothegreat.deencompanion.ui.components.frost
import androidx.compose.foundation.layout.requiredSize
import com.pilotothegreat.deencompanion.ui.components.Bloom
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shadow
import com.pilotothegreat.deencompanion.ui.components.groupedRowColors
import com.pilotothegreat.deencompanion.ui.common.rememberHaptics
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.pilotothegreat.deencompanion.ui.components.MorphBadge
import com.pilotothegreat.deencompanion.ui.components.squashOnPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pilotothegreat.deencompanion.ui.theme.Spacing
import com.pilotothegreat.deencompanion.R
import com.pilotothegreat.deencompanion.core.moment.MomentKind
import com.pilotothegreat.deencompanion.core.moment.Moment
import com.pilotothegreat.deencompanion.core.athkar.AthkarCategory
import com.pilotothegreat.deencompanion.core.athkar.DayProgress
import com.pilotothegreat.deencompanion.core.prayer.Prayer
import com.pilotothegreat.deencompanion.core.prayer.PrayerSchedule
import com.pilotothegreat.deencompanion.core.qibla.QiblaMath
import com.pilotothegreat.deencompanion.core.text.Inspiration
import com.pilotothegreat.deencompanion.data.settings.SavedLocation
import com.pilotothegreat.deencompanion.ui.athkar.athkarIcon
import com.pilotothegreat.deencompanion.ui.common.Formatters
import com.pilotothegreat.deencompanion.ui.common.icon
import com.pilotothegreat.deencompanion.ui.common.isArabic
import com.pilotothegreat.deencompanion.ui.common.nameRes
import com.pilotothegreat.deencompanion.ui.location.locationStatus
import com.pilotothegreat.deencompanion.ui.quran.verseReference
import com.pilotothegreat.deencompanion.ui.theme.Amiri
import com.pilotothegreat.deencompanion.ui.theme.UthmanicHafs
import com.pilotothegreat.deencompanion.ui.theme.animatedPolygonShape
import com.pilotothegreat.deencompanion.ui.theme.rememberReducedMotion
import com.pilotothegreat.deencompanion.ui.theme.shape
import java.util.Locale
import kotlin.math.roundToInt

/** Next prayer with a live countdown; the shape morphs as each prayer arrives. */
@Composable
fun NextPrayerHero(countdown: Countdown, locale: Locale, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val next = countdown.next
    val name = stringResource(next.prayer.nameRes)
    val remaining = Formatters.countdown(countdown.remaining, locale)
    val adhanTime = Formatters.time(context, next.adhan.toLocalTime(), locale)
    val iqama = next.iqama?.takeIf { it != next.adhan }
    val shape = animatedPolygonShape(next.prayer.shape)
    val countdownDescription = stringResource(R.string.cd_countdown, name, remaining)

    val sky = LocalSky.current
    if (sky == null) {
        PlainHero(name, remaining, countdownDescription, adhanTime, iqama, context, locale, shape, next.prayer, modifier)
        return
    }
    // The next prayer, written on the sky of this moment: it is the one bright thing on Today.
    val onSky = TextStyle(color = Color.White, shadow = Shadow(Color.Black.copy(alpha = 0.28f), blurRadius = 12f))
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .semantics(mergeDescendants = true) {},
    ) {
        SkyCanvas(sky, Modifier.matchParentSize())
        // A minimum height and not a fixed one, so a larger text size grows the card instead of cutting the
        // countdown; and the text sits in the middle of it, with the same room above and below.
        Column(
            Modifier.fillMaxWidth().heightIn(min = 232.dp).padding(Spacing.xxlarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.hair, Alignment.CenterVertically),
        ) {
            Text(stringResource(R.string.next_prayer_label), style = MaterialTheme.typography.labelLarge.merge(onSky).copy(color = Color.White.copy(alpha = 0.86f)))
            Text(name, style = MaterialTheme.typography.headlineMediumEmphasized.merge(onSky))
            Odometer(
                text = remaining,
                style = MaterialTheme.typography.displayMediumEmphasized.copy(fontFeatureSettings = "tnum").merge(onSky),
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = countdownDescription
                    liveRegion = LiveRegionMode.Polite
                },
            )
            val times = buildString {
                append(stringResource(R.string.adhan_at, adhanTime))
                if (iqama != null) append(" · ").append(stringResource(R.string.iqama_at, Formatters.time(context, iqama.toLocalTime(), locale)))
            }
            Text(times, style = MaterialTheme.typography.bodyLarge.merge(onSky).copy(color = Color.White.copy(alpha = 0.92f)))
        }
    }
}

/** Where there is no sky to draw on (a test, a preview), the hero as it was. */
@Composable
private fun PlainHero(
    name: String,
    remaining: String,
    countdownDescription: String,
    adhanTime: String,
    iqama: java.time.ZonedDateTime?,
    context: android.content.Context,
    locale: Locale,
    shape: androidx.compose.ui.graphics.Shape,
    prayer: com.pilotothegreat.deencompanion.core.prayer.Prayer,
    modifier: Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    ) {
        Row(Modifier.padding(Spacing.xxlarge), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
                Text(stringResource(R.string.next_prayer_label), style = MaterialTheme.typography.labelLarge)
                Text(name, style = MaterialTheme.typography.headlineMediumEmphasized)
                Odometer(
                    text = remaining,
                    style = MaterialTheme.typography.displayMediumEmphasized.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = countdownDescription
                        liveRegion = LiveRegionMode.Polite
                    },
                )
                Text(stringResource(R.string.adhan_at, adhanTime), style = MaterialTheme.typography.bodyLarge)
                if (iqama != null) {
                    Text(stringResource(R.string.iqama_at, Formatters.time(context, iqama.toLocalTime(), locale)), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Box(
                modifier = Modifier.size(88.dp).clip(shape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(prayer.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp))
            }
        }
    }
}

/** Each changed character rolls up into place like an odometer; plain text when animations are off. */
@Composable
private fun Odometer(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    if (rememberReducedMotion()) {
        Text(text, style = style, modifier = modifier)
        return
    }
    val slide = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    // Clock times read left to right in Arabic too.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(modifier) {
            text.forEachIndexed { index, char ->
                // Keyed from the end so the seconds keep their slot when the hours lose a digit.
                key(text.length - index) {
                    AnimatedContent(
                        targetState = char,
                        transitionSpec = {
                            (slideInVertically(slide) { it } + fadeIn()) togetherWith
                                (slideOutVertically(slide) { -it } + fadeOut()) using SizeTransform(clip = true)
                        },
                        label = "odometer",
                    ) { Text(it.toString(), style = style) }
                }
            }
        }
    }
}

/** The footprint of a row's icon button, kept for rows that have none so their neighbours line up. */
private val PrayerControlSlot = 40.dp

@Composable
fun PrayerTimesCard(
    schedule: PrayerSchedule,
    nextPrayer: Prayer?,
    muted: Set<Prayer>,
    notificationsEnabled: Boolean,
    /** Prayers the reader has marked prayed today. */
    prayed: Set<Prayer>,
    /** Days in the last thirty on which anything was marked; 0 hides the line entirely. */
    daysObserved: Int,
    locale: Locale,
    onToggleMute: (Prayer, Boolean) -> Unit,
    onTogglePrayed: (Prayer, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val rowCount = Prayer.entries.size + 1
    val defaultColors = groupedRowColors()
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        Prayer.entries.forEachIndexed { index, prayer ->
            val isNext = prayer == nextPrayer
            // Gone for today, so it steps back and the eye goes to what is still to come. Only while
            // today's next prayer is known: after Isha nothing is dimmed rather than everything.
            val isPast = nextPrayer != null && prayer.ordinal < nextPrayer.ordinal
            val name = stringResource(prayer.nameRes)
            val adhan = schedule.adhan.getValue(prayer)
            val iqama = schedule.iqama[prayer]?.takeIf { it != adhan }
            // The highlight fades across to the next prayer when one passes.
            val container by animateColorAsState(
                if (isNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else defaultColors.containerColor,
                MaterialTheme.motionScheme.slowEffectsSpec(),
                label = "nextPrayer",
            )
            SegmentedListItem(
                shapes = ListItemDefaults.segmentedShapes(index, rowCount),
                colors = if (isNext) {
                    groupedRowColors(containerColor = container, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                } else if (isPast) {
                    groupedRowColors(containerColor = container, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    groupedRowColors(containerColor = container)
                },
                leadingContent = {
                    // Tapping the icon marks the prayer prayed. Every tap on the notification's
                    // "Prayed" has been recorded since 1.8.0 and shown nowhere; this is where it
                    // shows, and the only place it can be corrected.
                    if (prayer.isObligatory) {
                        val done = prayer in prayed
                        val mark = stringResource(R.string.mark_prayed, name)
                        Box(contentAlignment = Alignment.Center) {
                            // A soft bloom when a prayer is marked; nothing when the mark is taken back.
                            Bloom(key = done, play = done, color = MaterialTheme.colorScheme.primary, modifier = Modifier.matchParentSize())
                            IconToggleButton(
                                checked = done,
                                onCheckedChange = {
                                    haptics.toggle(it)
                                    onTogglePrayed(prayer, it)
                                },
                            ) {
                                SwapIcon(done) { on ->
                                    if (on) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = stringResource(R.string.unmark_prayed, name),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    } else {
                                        PrayerGlyph(
                                            prayer,
                                            dimmed = isPast,
                                            modifier = Modifier.size(26.dp).clearAndSetSemantics {
                                                contentDescription = mark
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Sunrise has no toggle, so it gets the toggle's footprint: the glyph and the
                        // name line up with the five prayers' above and below it.
                        Box(Modifier.size(PrayerControlSlot), contentAlignment = Alignment.Center) {
                            PrayerGlyph(prayer, dimmed = isPast, modifier = Modifier.size(26.dp))
                        }
                    }
                },
                supportingContent = iqama?.let {
                    { Text(stringResource(R.string.iqama_at, Formatters.time(context, it.toLocalTime(), locale))) }
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            Formatters.time(context, adhan.toLocalTime(), locale),
                            style = if (isNext) MaterialTheme.typography.titleMediumEmphasized else MaterialTheme.typography.titleMedium,
                        )
                        // Sunrise has no bell; its slot stays, so the times sit in one column.
                        if (!prayer.isObligatory && notificationsEnabled) Spacer(Modifier.size(PrayerControlSlot))
                        if (prayer.isObligatory && notificationsEnabled) {
                            val isMuted = prayer in muted
                            IconToggleButton(
                                checked = !isMuted,
                                onCheckedChange = {
                                    haptics.toggle(it)
                                    onToggleMute(prayer, !it)
                                },
                            ) {
                                SwapIcon(isMuted) { off ->
                                    Icon(
                                        imageVector = if (off) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                                        contentDescription = stringResource(if (off) R.string.unmute_prayer else R.string.mute_prayer, name),
                                    )
                                }
                            }
                        }
                    }
                },
            ) {
                Text(name, style = if (isNext) MaterialTheme.typography.titleMediumEmphasized else MaterialTheme.typography.titleMedium)
            }
        }
        // Night times for qiyam, after the five prayers.
        SegmentedListItem(
            colors = groupedRowColors(),
            shapes = ListItemDefaults.segmentedShapes(rowCount - 1, rowCount),
            leadingContent = {
                Box(Modifier.size(PrayerControlSlot), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null)
                }
            },
            supportingContent = {
                Text(stringResource(R.string.middle_of_night_at, Formatters.time(context, schedule.middleOfNight.toLocalTime(), locale)))
            },
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Formatters.time(context, schedule.lastThirdOfNight.toLocalTime(), locale), style = MaterialTheme.typography.titleMedium)
                    if (notificationsEnabled) Spacer(Modifier.size(PrayerControlSlot))
                }
            },
        ) {
            Text(stringResource(R.string.last_third_of_night), style = MaterialTheme.typography.titleMedium)
        }
        // Days on which anything was marked, not a score out of five. It appears only once there is
        // something to say, and it says it once, quietly.
        if (daysObserved > 0) {
            Text(
                pluralStringResource(R.plurals.days_observed, daysObserved, Formatters.number(daysObserved, locale)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = Spacing.large, top = Spacing.small),
            )
        }
    }
}

/** The athkar that fit the time of day, one tap away. */
@Composable
fun AthkarNowCard(category: AthkarCategory, progress: DayProgress, locale: Locale, onOpen: () -> Unit) {
    val fraction by animateFloatAsState(progress.fraction(category), MaterialTheme.motionScheme.slowSpatialSpec(), label = "athkarNow")
    val press = remember { MutableInteractionSource() }
    Card(
        onClick = onOpen,
        // Frosted glass over the sky: quiet, so the next prayer's sky above stays the one bright thing.
        modifier = Modifier.squashOnPress(press).frost(MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        interactionSource = press,
    ) {
        Row(Modifier.padding(Spacing.xlarge), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.large)) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                CircularWavyProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                )
                Icon(athkarIcon(category.id), contentDescription = null)
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.athkar_now), style = MaterialTheme.typography.labelLarge)
                Text(category.title(locale), style = MaterialTheme.typography.titleMediumEmphasized)
                Text(
                    if (progress.isComplete(category)) {
                        stringResource(R.string.athkar_done_today)
                    } else {
                        stringResource(
                            R.string.athkar_progress,
                            Formatters.number(progress.completedItems(category), locale),
                            Formatters.number(category.items.size, locale),
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
fun QiblaShortcut(location: SavedLocation, locale: Locale, onOpen: () -> Unit) {
    val bearing = remember(location) { QiblaMath.bearing(location.latitude, location.longitude) }
    val distance = remember(location) { QiblaMath.distanceKm(location.latitude, location.longitude) }
    val press = remember { MutableInteractionSource() }
    Card(
        onClick = onOpen,
        // Frosted glass over the sky: quiet, so the next prayer's sky above stays the one bright thing.
        modifier = Modifier.squashOnPress(press).frost(MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        interactionSource = press,
    ) {
        Row(Modifier.padding(Spacing.xlarge), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.large)) {
            // The top bar's Qibla button is this same compass in this same cookie.
            MorphBadge(
                Icons.Rounded.Explore,
                press,
                rest = MaterialShapes.Cookie7Sided,
                pressed = MaterialShapes.Cookie4Sided,
                size = 56.dp,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            )
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.qibla_compass), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(
                        R.string.qibla_summary,
                        Formatters.number(bearing.roundToInt(), locale),
                        Formatters.grouped(distance.roundToInt(), locale),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}


/**
 * One thing the engine decided is worth saying now. Every occasion, every dua for the weather and
 * every travel note uses this one card, so adding a producer never means adding a screen.
 */
@Composable
fun MomentCard(
    moment: Moment,
    locale: Locale,
    onOpen: (() -> Unit)?,
    onDismiss: (() -> Unit)?,
    modifier: Modifier = Modifier,
    /** A named answer, for the few moments that ask a question instead of stating something. */
    answer: Pair<String, () -> Unit>? = null,
    decline: Pair<String, () -> Unit>? = null,
) {
    // Frosted like the other cards on the sky; the moment's own badge carries its colour.
    val colors = CardDefaults.cardColors(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
    val glass = Modifier.frost(MaterialTheme.shapes.extraLarge)
    val press = remember { MutableInteractionSource() }
    val content: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.fillMaxWidth().padding(Spacing.xlarge), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                MorphBadge(
                    moment.kind.icon,
                    press,
                    size = 36.dp,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
                Text(stringResource(moment.title), style = MaterialTheme.typography.titleMedium)
            }
            moment.body?.let { body ->
                Text(
                    if (moment.count != null) stringResource(body, Formatters.number(moment.count, locale)) else stringResource(body),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (answer != null || decline != null || onDismiss != null) {
                Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(Spacing.hair)) {
                    decline?.let { (label, action) -> TextButton(onClick = action) { Text(label) } }
                    if (answer == null && onDismiss != null) {
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.dismiss)) }
                    }
                    answer?.let { (label, action) -> TextButton(onClick = action) { Text(label) } }
                }
            }
        }
    }
    // A card that can be sent away can be swiped away. The engine has modelled Dismissal since
    // 1.8.0 and the only way to act on it was a text button in the corner.
    val swipeable: @Composable (@Composable () -> Unit) -> Unit = { card ->
        if (onDismiss == null) {
            card()
        } else {
            val state = rememberSwipeToDismissBoxState(positionalThreshold = { it * SWIPE_AWAY })
            // Acted on once the swipe has landed, rather than vetoed mid-gesture.
            LaunchedEffect(state.currentValue) {
                if (state.currentValue != SwipeToDismissBoxValue.Settled) onDismiss()
            }
            SwipeToDismissBox(
                state = state,
                backgroundContent = {},
                content = { card() },
            )
        }
    }
    swipeable {
        if (onOpen != null) {
            Card(
                onClick = onOpen,
                modifier = modifier.squashOnPress(press).then(glass),
                shape = MaterialTheme.shapes.extraLarge,
                colors = colors,
                interactionSource = press,
                content = content,
            )
        } else {
            Card(modifier = modifier.then(glass), shape = MaterialTheme.shapes.extraLarge, colors = colors, content = content)
        }
    }
}

/** How far a card must travel before letting go sends it away. */
private const val SWIPE_AWAY = 0.5f

private val MomentKind.icon: ImageVector
    get() = when (this) {
        MomentKind.OCCASION -> Icons.Rounded.NightsStay
        MomentKind.NATURE -> Icons.Rounded.Cloud
        MomentKind.TRAVEL -> Icons.Rounded.Flight
        MomentKind.PLAN -> Icons.AutoMirrored.Rounded.MenuBook
        MomentKind.MAINTENANCE -> Icons.Rounded.Build
    }

/** An icon that changes with a small pop, the new one growing in as the old one shrinks away. */
@Composable
private fun SwapIcon(state: Boolean, content: @Composable (Boolean) -> Unit) {
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedContent(
        targetState = state,
        transitionSpec = { (scaleIn(spatial, initialScale = 0.6f) + fadeIn(effects)) togetherWith (scaleOut(effects, targetScale = 0.6f) + fadeOut(effects)) },
        label = "swapIcon",
    ) { content(it) }
}
