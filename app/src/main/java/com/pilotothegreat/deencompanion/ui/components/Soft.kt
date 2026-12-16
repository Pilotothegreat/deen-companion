// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.pilotothegreat.deencompanion.ui.theme.rememberReducedMotion
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The sky behind the tabs, for frosted surfaces to blur; null where there is none, as on pushed screens. */
val LocalFrost = staticCompositionLocalOf<HazeState?> { null }

/**
 * Space a list leaves at its top for the header and any controls floating over it: the list runs up
 * under them, so its rows slide beneath the frost instead of being cut off at a line.
 */
val LocalListTop = androidx.compose.runtime.compositionLocalOf { 0.dp }

/**
 * The same sky and screen, captured as a layer the floating bar can bend and not only blur: real refraction at its
 * rim, as Android 13 and later can draw it. Null below that, and where the person asked for a plainer look.
 */
val LocalGlassBackdrop = staticCompositionLocalOf<com.kyant.backdrop.backdrops.LayerBackdrop?> { null }

/** The sky and the screen over it together, for the floating bar to blur, as a phone's dock blurs its wallpaper. */
val LocalChrome = staticCompositionLocalOf<HazeState?> { null }

/**
 * Frosted glass: the sky behind blurred, a pale veil of the page's own colour over it, and a fine light
 * edge along the top, as light catches the rim of a pane. Below Android 12, and anywhere without a sky
 * behind, it is the same veil, opaque enough to read on.
 */
@Composable
fun Modifier.frost(shape: Shape, veil: Float = 0.62f): Modifier {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val surface = colors.surfaceContainerLow
    val rim = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = if (dark) 0.16f else 0.7f), Color.White.copy(alpha = if (dark) 0.04f else 0.18f)),
    )
    val state = LocalFrost.current
    val glass = if (state == null) {
        Modifier.clip(shape).background(surface.copy(alpha = 0.94f))
    } else {
        val style = remember(surface, veil) {
            HazeBlurStyle {
                blurRadius(28.dp)
                backgroundColor(surface)
                noiseFactor(0.06f)
                colorEffects(listOf(HazeColorEffect.tint(surface.copy(alpha = veil))))
                fallbackColorEffect(HazeColorEffect.tint(surface.copy(alpha = 0.92f)))
            }
        }
        Modifier
            .clip(shape)
            .hazeBlur(input = HazeInput.Backdrop(state), style = style, performanceMode = HazePerformanceMode.Adaptive)
    }
    return this.then(glass).border(1.dp, rim, shape)
}

/**
 * A soft bloom: a ring of rounded petals that opens out from the middle and fades, for the small
 * completions worth a moment — a prayer marked, a round of tasbih, a list of athkar finished. It plays
 * once each time [key] changes after the first, and not at all under reduced motion.
 */
@Composable
fun Bloom(key: Any?, color: Color, modifier: Modifier = Modifier, play: Boolean = true, onArrival: Boolean = false) {
    val still = rememberReducedMotion()
    val progress = remember { Animatable(1f) }
    val first = remember { mutableListOf(true) }
    LaunchedEffect(key) {
        if (first[0]) {
            first[0] = false
            if (!onArrival) return@LaunchedEffect
        }
        if (still || !play) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(BLOOM_MS, easing = FastOutSlowInEasing))
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val fade = 1f - p
        // Drawn past its own bounds: the petals open out over the row around it.
        val reach = size.minDimension * (0.3f + 0.75f * p)
        rotate(p * 40f) {
            for (i in 0 until PETALS) {
                val angle = 2 * PI * i / PETALS
                val at = Offset(center.x + (reach * cos(angle)).toFloat(), center.y + (reach * sin(angle)).toFloat())
                val r = size.minDimension * (if (i % 2 == 0) 0.09f else 0.06f) * (1f - 0.4f * p)
                drawCircle(color.copy(alpha = 0.85f * fade), r, at)
            }
        }
        drawCircle(color.copy(alpha = 0.22f * fade), reach * 0.8f, center)
    }
}

private const val PETALS = 10
private const val BLOOM_MS = 720

/**
 * Glass for the app's chrome — the floating bar, a header — in the manner of a phone's dock: whatever
 * passes behind is blurred deep and soft, a translucent tint of the page lies over it so labels stay
 * readable, and a fine rim of light runs round the edge, brightest along the top.
 */
@Composable
fun Modifier.glass(state: HazeState?, shape: Shape, tint: Float = 0.5f, rim: Boolean = true): Modifier {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val base = if (dark) colors.surfaceContainerHigh else colors.surfaceContainerLow
    val edge = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = if (dark) 0.22f else 0.85f), Color.White.copy(alpha = if (dark) 0.05f else 0.25f)),
    )
    val surface = if (state == null) {
        Modifier.clip(shape).background(base.copy(alpha = 0.95f))
    } else {
        val style = remember(base, tint) {
            HazeBlurStyle {
                blurRadius(34.dp)
                backgroundColor(base)
                noiseFactor(0.08f)
                colorEffects(listOf(HazeColorEffect.tint(base.copy(alpha = tint))))
                fallbackColorEffect(HazeColorEffect.tint(base.copy(alpha = 0.94f)))
            }
        }
        Modifier.clip(shape).hazeBlur(input = HazeInput.Backdrop(state), style = style, performanceMode = HazePerformanceMode.Adaptive)
    }
    return if (rim) this.then(surface).border(1.dp, edge, shape) else this.then(surface)
}

/**
 * The frost behind a tab's header, as the Material 3 Expressive reference apps draw it: a layer over the list and under
 * the title that runs from the very top of the screen, status bar and all, to the bar's lower edge.
 * What scrolls beneath it is blurred fully at the top and less and less further down, and the veil over
 * the blur thins with it, so the header melts into the page with no edge at all.
 *
 * Lay it over the page's content, after it, with the height the scaffold gives the top bar.
 */
@Composable
fun HeaderFrost(state: HazeState, barHeight: androidx.compose.ui.unit.Dp, reveal: () -> Float = { 1f }) {
    // Full frost through the whole bar, status bar and the line of text at its foot included, then a fade
    // that runs on below the bar for [HEADER_FADE]. The fade had been inside the bar, and so lay under
    // its last line of text, which showed the rows beneath it sharp; a fade that starts at the bar's own
    // edge also reads as a line across the page. The layout still reports the bar's height, so nothing
    // moves: only the frost is drawn past it.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val barPx = with(density) { barHeight.roundToPx() }
    val fadePx = with(density) { HEADER_FADE.roundToPx() }
    val total = barPx + fadePx
    val solid = if (total == 0) 1f else barPx.toFloat() / total
    androidx.compose.foundation.layout.Box(
        Modifier
            .fillMaxWidth()
            // Strength follows the scroll ([reveal], 0 to 1): a page at rest has nothing under its header to
            // frost, and a veil drawn over empty sky or the top of the first card is only a smudge.
            .graphicsLayer { alpha = reveal() }
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minHeight = total, maxHeight = total))
                layout(placeable.width, barPx) { placeable.place(0, 0) }
            }
            .headerFrost(state, solid),
    )
}

/** How far the frost carries on, fading, below a header's own edge. */
private val HEADER_FADE = 40.dp

@Composable
private fun Modifier.headerFrost(state: HazeState, solid: Float): Modifier {
    val page = MaterialTheme.colorScheme.background
    val style = remember(page, solid) {
        val veil = Brush.verticalGradient(
            0f to page.copy(alpha = 0.9f),
            solid to page.copy(alpha = 0.8f),
            1f to page.copy(alpha = 0f),
        )
        HazeBlurStyle {
            blurRadius(24.dp)
            // Clear, not the page's colour: an opaque base under the blur does not fade with the blur,
            // and ended in a hard line under the header across the sky behind.
            backgroundColor(Color.Transparent)
            noiseFactor(0.05f)
            colorEffects(listOf(HazeColorEffect.tint(veil)))
            fallbackColorEffect(HazeColorEffect.tint(veil))
            if (progressiveBlurAvailable) {
                // The progressive blur, held at full strength through the bar.
                progressive(
                    dev.chrisbanes.haze.HazeProgressive.Brush(
                        Brush.verticalGradient(0f to Color.Black, solid to Color.Black, 1f to Color.Transparent),
                    ),
                )
            } else {
                // Without runtime shaders (Android 12) the whole effect fades instead, which reads the same.
                mask(Brush.verticalGradient(0f to Color.Black, solid to Color.Black, 1f to Color.Transparent))
            }
        }
    }
    return hazeBlur(input = HazeInput.Sources(state), style = style)
}

/**
 * Haze's progressive blur is a runtime shader, which Android has from 13 on. Robolectric's renderer
 * cannot build one either, and an exception there would end the render tests.
 */
private val progressiveBlurAvailable: Boolean =
    android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU && android.os.Build.FINGERPRINT != "robolectric"

/**
 * How much of a header's frost to show, 0 to 1: none while the page is at rest, all of it by the time content has moved
 * [distance] under the bar. Passed to [HeaderFrost] as its `reveal`.
 *
 * The bar's own scroll state is not enough on its own: it starts over when a screen is left and re-entered, while a list
 * can keep its place, so the list's position counts too.
 */
@Composable
fun rememberFrostReveal(
    bar: androidx.compose.material3.TopAppBarState,
    list: androidx.compose.foundation.lazy.LazyListState? = null,
    distance: androidx.compose.ui.unit.Dp = 24.dp,
): () -> Float {
    val px = with(androidx.compose.ui.platform.LocalDensity.current) { distance.toPx() }
    return {
        val fromBar = -bar.contentOffset / px
        val fromList = when {
            list == null -> 0f
            list.firstVisibleItemIndex > 0 -> 1f
            else -> list.firstVisibleItemScrollOffset / px
        }
        maxOf(fromBar, fromList).coerceIn(0f, 1f)
    }
}

/**
 * Keeps a list that is at its top at its top when something is inserted above it.
 *
 * A lazy list holds the item it is showing in place, so a card that arrives a beat after the list (the saved reading
 * position, the sky card once the countdown is known) lands above the viewport, behind the header, and the page opens
 * already scrolled. The same item at a larger index, with nobody scrolling, is that insertion: go back to the top.
 */
@Composable
fun androidx.compose.foundation.lazy.LazyListState.HoldTopOnInsert() {
    val list = this
    androidx.compose.runtime.LaunchedEffect(list) {
        var previous: Triple<Int, Int, Any?>? = null
        androidx.compose.runtime.snapshotFlow {
            Triple(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset, list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == list.firstVisibleItemIndex }?.key)
        }.collect { now ->
            val before = previous
            previous = now
            val pushedDown = before != null && before.first == 0 && before.second == 0 && before.third != null &&
                now.third == before.third && now.first > 0 && now.second == 0 && !list.isScrollInProgress
            if (pushedDown) list.scrollToItem(0)
        }
    }
}

/**
 * The tab's own button, pressed again on its first screen, takes the list back to its top and the
 * large title back to full size: the way a phone's status bar tap does.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun androidx.compose.foundation.lazy.LazyListState.ScrollToTopOnReselect(
    tab: com.pilotothegreat.deencompanion.ui.navigation.TopLevel,
    bar: androidx.compose.material3.TopAppBarState,
) {
    val list = this
    val reselected = com.pilotothegreat.deencompanion.ui.navigation.LocalTabReselect.current
    val reducedMotion = com.pilotothegreat.deencompanion.ui.theme.rememberReducedMotion()
    LaunchedEffect(list, tab, reducedMotion) {
        reselected.collect {
            if (it == tab) {
                bar.heightOffset = 0f
                bar.contentOffset = 0f
                if (reducedMotion) list.scrollToItem(0) else list.animateScrollToItem(0)
            }
        }
    }
}
