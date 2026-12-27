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

package com.davils.kiro.ui.ai.picker

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogHeader
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.initialFocus
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

@Composable
internal fun PickerDialog(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    entries: List<PickerEntry>,
    selected: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier,
    look: PickerLook,
    row: @Composable RowScope.(key: String) -> Unit,
) {
    val state = remember { PickerState() }
    LaunchedEffect(open) { if (!open) state.reset() }
    Dialog(open = open, onOpenChange = onOpenChange, modifier = modifier, style = look.dialog) {
        DialogHeader(style = look.dialog) { DialogTitle(text = look.title, style = look.dialog) }
        val find = { groupsOf(entries = entries, query = state.query) }
        val groups = find()
        val shown = groups.flatMap(PickerGroup::entries)
        val listed = shown.map(PickerEntry::key)
        remember(listed) { state.follow(listed) }
        val choose = { key: String ->
            onSelect(key)
            onOpenChange(false)
        }
        val keys = PickerKeys(state = state, entries = { find().flatMap(PickerGroup::entries) }, onChoose = choose)
        Input(
            value = state.query,
            onValueChange = state::type,
            modifier = Modifier
                .fillMaxWidth()
                .initialFocus()
                .onPreviewKeyEvent(keys::handle),
            placeholder = look.placeholder,
            style = look.search,
        )
        HighlightSpeech(text = shown.getOrNull(state.highlighted)?.label, isMoved = state.isMoved)
        PickerList(groups = groups, shown = shown, motion = state.motion, look = look) { entry, index ->
            PickerRow(
                entry = entry,
                index = index,
                isSelected = entry.key == selected,
                state = state,
                look = look,
                onChoose = choose,
                row = row,
            )
        }
    }
}

@Composable
private fun PickerList(
    groups: List<PickerGroup>,
    shown: List<PickerEntry>,
    motion: PointerMotion,
    look: PickerLook,
    item: @Composable (entry: PickerEntry, index: Int) -> Unit,
) {
    val results = look.results(shown.size)
    ScrollArea(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = look.listMaxHeight.scaledWithText())
            .onGloballyPositioned { area -> motion.area = area }
            .pointerInput(motion) { watchMotion(motion) }
            .announced(results),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(look.listGap)) {
            if (shown.isEmpty()) {
                Text(
                    text = look.emptyText,
                    modifier = Modifier.fillMaxWidth().padding(vertical = look.headingPadding),
                    style = look.emptyStyle.copy(textAlign = TextAlign.Center),
                    color = look.emptyColor,
                )
            }
            val starts = groups.runningFold(0) { start, group -> start + group.entries.size }
            groups.forEachIndexed { position, group ->
                Text(
                    text = group.name,
                    modifier = Modifier
                        .semantics { heading() }
                        .padding(horizontal = look.rowPadding, vertical = look.headingPadding),
                    style = look.headingStyle,
                    color = look.headingColor,
                )
                group.entries.forEachIndexed { offset, entry ->
                    key(entry.key) { item(entry, starts[position] + offset) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PickerRow(
    entry: PickerEntry,
    index: Int,
    isSelected: Boolean,
    state: PickerState,
    look: PickerLook,
    onChoose: (String) -> Unit,
    row: @Composable RowScope.(key: String) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val isHighlighted = state.highlighted == index
    val requester = remember { BringIntoViewRequester() }
    val place by rememberUpdatedState(index)
    LaunchedEffect(key1 = isHighlighted, key2 = state.isPointed) {
        if (isHighlighted && !state.isPointed) requester.bringIntoView()
    }
    val fill = look.rowHighlight.takeIf { isHighlighted } ?: Color.Transparent
    val ring = look.focusRing.takeIf { isFocusVisible }
    val choosing = Modifier.selectable(
        selected = isSelected,
        interactionSource = source,
        indication = null,
        role = Role.RadioButton,
        onClick = { onChoose(entry.key) },
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = look.rowHeight.scaledWithText())
            .bringIntoViewRequester(requester)
            .surface(shape = look.rowShape, color = fill, ring = ring)
            .pointerInput(state) { awaitMotion(state.motion) { state.point(place) } }
            .pointerHoverIcon(PointerIcon.Hand)
            .focusAnchor()
            .then(choosing)
            .padding(horizontal = look.rowPadding),
        horizontalArrangement = Arrangement.spacedBy(look.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        row(entry.key)
        val check = look.checkColor.takeIf { isSelected } ?: Color.Transparent
        CompositionLocalProvider(LocalContentColor provides check) {
            Icon(icon = look.checkIcon, contentDescription = null, style = IconStyle(size = look.iconSize))
        }
    }
}

@Composable
private fun HighlightSpeech(text: String?, isMoved: Boolean) {
    val announcer = LocalAnnouncer.current
    LaunchedEffect(text, isMoved) {
        if (isMoved) text?.let { label -> announcer.announce(text = label, urgency = Urgency.Assertive) }
    }
}
