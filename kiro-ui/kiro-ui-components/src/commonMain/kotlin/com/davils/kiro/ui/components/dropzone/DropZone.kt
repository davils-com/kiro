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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.drag.DropFilter
import com.davils.kiro.ui.transfer.drag.TransferAction
import com.davils.kiro.ui.transfer.drag.dropTarget
import kotlinx.coroutines.delay

/**
 * An area a person drops files, texts, links or images on, or pastes them into.
 *
 * Nobody has to drag: the area takes the focus, pastes the clipboard with the keys of the system, offers the same to a
 * screen reader and opens a choice, such as the file dialog of the application, when it is clicked and [onBrowse] is
 * set.
 *
 * The area only copies: the source of a drag never hears that its content was moved, so that it keeps what the
 * application may still refuse or fail to read.
 *
 * @param accepts what the area takes.
 * @param onTransfer called with what was dropped or pasted, on the thread of the user interface; it returns whether
 * the application takes it. Check the number, the endings and the sizes of files here, and read them in a coroutine.
 * @param modifier the modifier of the area, which fills the available width.
 * @param state what the area shows; through it the application refuses a content later.
 * @param enabled whether the area takes anything.
 * @param onBrowse called when the person clicks the area, such as to open the file dialog of
 * [com.davils.kiro.ui.transfer.picker.LocalFilePicker], or `null` for an area that cannot be clicked.
 * @param style the look of the area with its texts.
 * @param content the parts of the area, a [DropZoneIcon], a [DropZoneTitle] and a [DropZoneDescription] by default.
 * @since 1.0.0
 */
@Composable
public fun DropZone(
    accepts: DropFilter,
    onTransfer: (TransferContent) -> Boolean,
    modifier: Modifier = Modifier,
    state: DropZoneState = rememberDropZoneState(),
    enabled: Boolean = true,
    onBrowse: (() -> Unit)? = null,
    style: DropZoneStyle = dropZoneStyle(),
    content: @Composable DropZoneScope.() -> Unit = {
        DropZoneIcon()
        DropZoneTitle()
        DropZoneDescription()
    },
) {
    val source = remember { MutableInteractionSource() }
    val interaction = source.collectInteractionState(isDisabled = !enabled)
    val status = statusOf(state = state, enabled = enabled)
    val colors = animated(
        colors = style.colorsOf(status = status, isHovered = interaction.isHovered && onBrowse != null),
        style = style,
    )
    val take = { received: TransferContent ->
        val isTaken = onTransfer(received)
        if (!isTaken) state.refuse()
        isTaken
    }
    val paste = pasteOf(accepts = accepts, state = state, onPaste = take)
    LaunchedEffect(state, state.refusals) {
        delay(style.refusedDuration)
        state.settle()
    }
    val target = Modifier.dropTarget(
        accepts = accepts,
        state = state.target,
        isEnabled = enabled,
        onRefuse = { state.refuse() },
        onDrop = { drop -> take(drop.content) && drop.action != TransferAction.Move },
    )
    Column(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .heightIn(min = style.minHeight.scaledWithText())
                .alpha(style.disabledAlpha.takeUnless { enabled } ?: 1f)
                .then(target)
                .surface(shape = style.shape, color = colors.container, ring = ringOf(interaction, style))
                .dashed(style = style, color = colors.border)
                .hoverable(interactionSource = source, enabled = enabled)
                .pasteKeys(enabled = enabled, onPaste = paste)
                .then(focusOf(source = source, enabled = enabled, onBrowse = onBrowse))
                .semantics(mergeDescendants = true) { described(enabled = enabled, style = style, onPaste = paste) }
                .padding(style.padding),
        ),
        verticalArrangement = Arrangement.spacedBy(style.gap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val parts = DropZoneScopeImpl(
            columnScope = this,
            status = status,
            colors = colors,
            isBrowsable = onBrowse != null,
            style = style,
        )
        CompositionLocalProvider(LocalContentColor provides colors.content) { parts.content() }
    }
}
