// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.pilotothegreat.deencompanion.ui.common.Formatters
import com.pilotothegreat.deencompanion.ui.theme.Spacing
import com.pilotothegreat.deencompanion.ui.theme.rememberReducedMotion
import java.util.Locale
import com.pilotothegreat.deencompanion.R

/**
 * Colours for a row of a segmented group. The rows take a container tone of their own, so a group
 * reads as one block lifted off the page; on the plain surface they vanished into it.
 */
@Composable
fun groupedRowColors(
    // A touch translucent, so the time of day behind the tabs glows faintly through a list.
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) = ListItemDefaults.segmentedColors(containerColor = containerColor, contentColor = contentColor)

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.semantics { heading() }.padding(start = Spacing.xlarge, end = Spacing.xlarge, top = Spacing.xxlarge, bottom = Spacing.small),
    )
}

private const val BANNER_ACTION_CHARS = 8
private const val BANNER_FONT_SCALE = 1.15f

/** Explains why a permission helps and offers a single action to grant it. */
@Composable
fun PermissionCard(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    onSecondaryAction: () -> Unit = {},
) {
    Card(
        // Frosted, like every card over the sky; the request reads, it does not shout.
        modifier = modifier.fillMaxWidth().frost(MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        // One short action: a banner, text then the action on the same row. Stacked, this card was as tall as the sky
        // card and pushed the prayer times below the fold for as long as the permission stayed ungranted. A longer
        // label ("Open settings") or larger text would squeeze the words into a sliver, so those stack.
        val banner = secondaryActionLabel == null && actionLabel.length <= BANNER_ACTION_CHARS && LocalDensity.current.fontScale <= BANNER_FONT_SCALE
        if (banner) {
            Row(
                Modifier.padding(start = Spacing.xlarge, top = Spacing.large, end = Spacing.large, bottom = Spacing.large),
                horizontalArrangement = Arrangement.spacedBy(Spacing.large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(body, style = MaterialTheme.typography.bodyMedium)
                }
                FilledTonalButton(onClick = onAction) { Text(actionLabel) }
            }
        } else {
            Column(Modifier.padding(Spacing.xlarge), verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.large), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null)
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    if (secondaryActionLabel != null) TextButton(onClick = onSecondaryAction) { Text(secondaryActionLabel) }
                    FilledTonalButton(onClick = onAction) { Text(actionLabel) }
                }
            }
        }
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, modifier: Modifier = Modifier, body: String? = null) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (body != null) {
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
}

/** Full-width pill search field with a clear button. */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    // The field keeps its own text state; the screen's query is kept in step both ways, so a query
    // set from outside (a cleared search, a restored screen) shows up in the field too.
    val text = rememberTextFieldState(query)
    val latestQuery by rememberUpdatedState(query)
    val latestOnChange by rememberUpdatedState(onQueryChange)
    LaunchedEffect(text) {
        snapshotFlow { text.text.toString() }.collect { if (it != latestQuery) latestOnChange(it) }
    }
    LaunchedEffect(query) {
        if (text.text.toString() != query) text.setTextAndPlaceCursorAtEnd(query)
    }
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        SearchBarDefaults.InputField(
            textFieldState = text,
            searchBarState = rememberSearchBarState(),
            onSearch = {},
            placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { text.clearText() }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear_search))
                    }
                }
            },
        )
    }
}

/** Small expressive badge, e.g. a surah number. */
@Composable
fun ShapeBadge(
    text: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Surface(shape = shape, color = containerColor, contentColor = contentColor, modifier = modifier.size(44.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelLargeEmphasized)
        }
    }
}

/**
 * A count that rolls to its next value: the new number rises in as a count grows and drops in as it
 * falls, so a tap is seen to move something. Under reduce-motion it simply changes.
 */
@Composable
fun RollingNumber(value: Int, locale: Locale, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val still = rememberReducedMotion()
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (still) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val direction = if (targetState > initialState) 1 else -1
                val slide = spring<IntOffset>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)
                (slideInVertically(slide) { direction * it / 2 } + fadeIn(tween(120))) togetherWith
                    (slideOutVertically(slide) { -direction * it / 2 } + fadeOut(tween(90))) using SizeTransform(clip = false)
            }
        },
        contentAlignment = Alignment.Center,
        label = "rollingNumber",
        modifier = modifier,
    ) { Text(Formatters.number(it, locale), style = style, color = color) }
}

/**
 * A tab's top bar over the sky: clear while the page is at the top, and a near-opaque wash of the page
 * once content scrolls under it, so titles stay readable over the list.
 */
@androidx.compose.runtime.Composable
fun skyBarColors() = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
    containerColor = androidx.compose.ui.graphics.Color.Transparent,
    scrolledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
)

/** A header that is glass: clear in itself, with the frost drawn by [glass] over what scrolls beneath. */
@androidx.compose.runtime.Composable
fun glassBarColors() = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
    containerColor = androidx.compose.ui.graphics.Color.Transparent,
    scrolledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
)
