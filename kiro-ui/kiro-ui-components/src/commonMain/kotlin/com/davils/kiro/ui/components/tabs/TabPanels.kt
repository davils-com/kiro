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

package com.davils.kiro.ui.components.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.content.LocalTextStyle

internal fun <T> panelsOf(
    entries: List<TabEntry<T>>,
    current: Int,
    orientation: Orientation,
    style: TabsStyle,
): @Composable () -> Unit {
    val isKeeping = entries.any { entry -> entry.isContentKept }
    if (!isKeeping) return { TabPanel(entry = entries.getOrNull(current), style = style) }
    return { KeptPanels(entries = entries, current = current, orientation = orientation, style = style) }
}

@Composable
private fun <T> TabPanel(entry: TabEntry<T>?, style: TabsStyle) {
    val content = entry?.content ?: return
    key(entry.value) { CompositionLocalProvider(LocalTextStyle provides style.contentTextStyle, content = content) }
}

@Composable
private fun <T> KeptPanels(entries: List<TabEntry<T>>, current: Int, orientation: Orientation, style: TabsStyle) {
    val seen = remember { mutableSetOf<T>() }
    val open = entries.getOrNull(current)
    open?.let { entry -> seen += entry.value }
    val held = entries.filter { entry -> entry.isContentKept && entry.value in seen }
    val kept = entries.filter { entry -> entry == open || entry in held }
    val shown = kept.indexOf(open)
    Layout(
        content = {
            kept.forEachIndexed { index, entry ->
                key(entry.value) {
                    KeptPanel(isShown = index == shown, orientation = orientation, style = style) {
                        TabPanel(entry = entry, style = style)
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val panel = measurables.getOrNull(shown)?.measure(constraints)
        layout(width = panel?.width ?: constraints.minWidth, height = panel?.height ?: constraints.minHeight) {
            panel?.place(x = 0, y = 0)
        }
    }
}

@Composable
private fun KeptPanel(isShown: Boolean, orientation: Orientation, style: TabsStyle, content: @Composable () -> Unit) {
    val hidden = Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}
    val modifier = hidden.takeUnless { isShown } ?: Modifier
    val gap = Arrangement.spacedBy(style.gap)
    when (orientation) {
        Orientation.Horizontal -> Column(modifier = modifier, verticalArrangement = gap) { content() }
        Orientation.Vertical -> Row(modifier = modifier, horizontalArrangement = gap) { content() }
    }
}
