/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.davils.kiro.translation.core.search.TextSearch
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.menu.HighlightAnnouncement
import com.davils.kiro.ui.components.menu.intent.pointerTracking
import com.davils.kiro.ui.components.sidebar.LocalIconCollapsed
import com.davils.kiro.ui.components.sidebar.SidebarMenuButton
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.translation.text

/**
 * The hits of a search of a sidebar, in place of its menu while something is typed into the [SidebarSearchField] that
 * shares its [state].
 *
 * At most [SidebarSearchOptions.limit] hits are shown, each with the characters that match and the path to it. The
 * count of the hits is announced, and so is the hit the arrow keys move to. While the sidebar is collapsed to its
 * icons, each hit is a button with its icon.
 *
 * @param T the type of the values of the hits.
 * @param hits everything that can be found; the filter of [options] picks what is shown.
 * @param query what is typed.
 * @param state joins the hits with their field.
 * @param onSelect called with the value of the hit that is clicked or taken with Enter.
 * @param modifier the modifier of the hits.
 * @param options the texts and the limits of the search.
 * @param style the look of the search.
 * @since 1.0.0
 */
@Composable
public fun <T> SidebarSearchHits(
    hits: List<SidebarSearchHit<T>>,
    query: String,
    state: SidebarSearchState<T>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    options: SidebarSearchOptions<T> = SidebarSearchOptions(),
    style: SidebarSearchStyle = sidebarSearchStyle(),
) {
    val shown = remember(hits, query, options) {
        val matching = options.filter.matching(query = query, hits = hits)
        matching.take(options.limit)
    }
    val results = ComponentTexts.search.results(shown.size.toLong()).text()
    SideEffect { state.offer(query = query, hits = shown, onSelect = onSelect) }
    DisposableEffect(state) { onDispose(state::withdraw) }
    val marked = shown.find { hit -> hit.value == state.highlighted }
    HighlightAnnouncement(text = marked?.label, isPointed = !state.isMoved, subject = marked?.value)
    Column(
        modifier = modifier.fillMaxWidth().announced(results),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        if (shown.isEmpty()) Nothing(text = options.emptyText ?: ComponentTexts.command.empty.text(), style = style)
        shown.forEach { hit ->
            key(hit.value) {
                HitRow(
                    hit = hit,
                    search = TextSearch(query),
                    isMarked = hit.value == marked?.value,
                    style = style,
                    onPoint = { state.point(hit.value) },
                ) { onSelect(hit.value) }
            }
        }
    }
}

@Composable
private fun Nothing(text: String, style: SidebarSearchStyle) {
    if (LocalIconCollapsed.current) return
    Text(
        text = text,
        modifier = Modifier.padding(style.emptyPadding),
        style = style.emptyStyle,
        color = style.emptyColor,
    )
}

@Composable
private fun <T> HitRow(
    hit: SidebarSearchHit<T>,
    search: TextSearch,
    isMarked: Boolean,
    style: SidebarSearchStyle,
    onPoint: () -> Unit,
    onClick: () -> Unit,
) {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(isMarked) { if (isMarked) requester.bringIntoView() }
    SidebarMenuButton(
        onClick = onClick,
        modifier = Modifier.bringIntoViewRequester(requester).pointerTracking { _ -> onPoint() },
        isActive = isMarked,
        tooltip = hit.label,
    ) { HitContent(hit = hit, search = search, style = style) }
}

@Composable
private fun <T> InlineScope.HitContent(hit: SidebarSearchHit<T>, search: TextSearch, style: SidebarSearchStyle) {
    val icon = hit.icon
    val isCollapsed = LocalIconCollapsed.current
    icon?.let { graphic -> Icon(icon = graphic, placement = IconPlacement.Inline) }
    if (isCollapsed && icon == null) Text(hit.label.take(1))
    if (isCollapsed) return
    val path = hit.path.joinToString(separator = style.pathSeparator)
    Column(modifier = Modifier.weight(1f).padding(vertical = style.hitPadding)) {
        BasicText(
            text = markedOf(label = hit.label, search = search, match = style.match),
            style = LocalTextStyle.current.copy(color = LocalContentColor.current),
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
        if (path.isNotEmpty()) {
            Text(
                text = path,
                style = style.pathStyle,
                color = style.pathColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun markedOf(label: String, search: TextSearch, match: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(label)
    search.find(label)?.let { found ->
        addStyle(style = match, start = found.range.first, end = found.range.last + 1)
    }
}
