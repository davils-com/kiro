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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.field.isWrongInField
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.menu.HighlightAnnouncement
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.FieldText
import com.davils.kiro.ui.components.primitive.textfield.TextFieldCore
import com.davils.kiro.ui.components.primitive.textfield.collectFieldState
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

private const val SEPARATOR: String = ", "

/**
 * A field that turns what is typed into tags, such as the topics of an article or the recipients of a message.
 *
 * Enter or the delimiter adds what was typed as a tag, and a pasted text is split at the delimiter and at line breaks.
 * A tag that is there already, one beyond the highest number and one the options refuse is not added: it stays in the
 * input and the field says so. Backspace in the empty input highlights the last tag and removes it when pressed
 * again; while the input is empty the arrow keys move the highlight through the tags, Delete removes the highlighted
 * one and Escape lets go of it. Every tag has a button that removes it with the pointer. The focus stays in the input
 * all the time, and the field announces every tag that is added or removed.
 *
 * @param tags the tags, in the order they are shown.
 * @param onTagsChange called with the new tags when one is added or removed.
 * @param modifier the modifier of the field.
 * @param placeholder the text shown while there is no tag and nothing is typed, or `null` for none.
 * @param options the highest number of tags, the delimiter, the check of a tag and whether all can be removed at once.
 * @param enabled whether tags can be added and removed.
 * @param isInvalid whether the field shows the invalid state.
 * @param style the look and the texts of the field.
 * @since 1.0.0
 */
@Composable
public fun TagsInput(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    options: TagsInputOptions = TagsInputOptions(),
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    style: TagsInputStyle = tagsInputStyle(),
) {
    val initial = style
    val session = remember { TagSession(initial) }
    val editor = remember(options) { TagEditor(options) }
    session.bind(tags = tags, editor = editor, style = style, onTagsChange = onTagsChange)
    val focus = remember { FocusRequester() }
    val source = remember { MutableInteractionSource() }
    val isWrong = isWrongInField(isInvalid)
    val state = source.collectFieldState(isDisabled = !enabled, isInvalid = isWrong)
    val colors = style.colors.animate(state = state, animation = style.colorAnimation)
    val alpha = disabledAlphaOf(isDisabled = !enabled, alpha = style.disabledAlpha)
    val surface = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    val tap = Modifier.pointerInput(focus, enabled) { if (enabled) detectTapGestures { focus.requestFocus() } }
    HighlightAnnouncement(text = session.highlighted?.let(tags::getOrNull), isPointed = false)
    Row(
        modifier = modifier.then(
            Modifier
                .graphicsLayer { this.alpha = alpha }
                .semantics { if (!enabled) disabled() }
                .fillMaxWidth()
                .heightIn(min = style.height.scaledWithText())
                .then(surface)
                .hoverable(interactionSource = source, enabled = enabled)
                .announced(session.said)
                .pointerHoverIcon(PointerIcon.Text.takeIf { enabled } ?: PointerIcon.Default)
                .then(tap)
                .padding(horizontal = style.horizontalPadding, vertical = style.verticalPadding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            TagFlow(
                tags = tags,
                session = session,
                placeholder = placeholder,
                control = TagControl(isEnabled = enabled, isInvalid = isInvalid),
                style = style,
                source = source,
                focus = focus,
            )
        }
        if (options.isClearable && tags.isNotEmpty()) {
            Button(
                onClick = session::clear,
                modifier = Modifier.semantics { contentDescription = style.clearLabel },
                enabled = enabled,
                style = style.clearButton,
            ) {
                Icon(icon = style.clearIcon, placement = IconPlacement.Inline)
            }
        }
    }
}

@Composable
private fun RowScope.TagFlow(
    tags: List<String>,
    session: TagSession,
    placeholder: String?,
    control: TagControl,
    style: TagsInputStyle,
    source: MutableInteractionSource,
    focus: FocusRequester,
) {
    FlowRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalArrangement = Arrangement.spacedBy(style.gap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        tags.forEachIndexed { index, tag ->
            TagsInputTag(
                text = tag,
                onRemove = { session.remove(index) },
                isHighlighted = index == session.highlighted,
                enabled = control.isEnabled,
                style = style.tag,
            )
        }
        TagEntry(
            session = session,
            placeholder = placeholder.takeIf { tags.isEmpty() },
            spoken = SpokenTags(tags = tags.joinToString(separator = SEPARATOR), fallback = placeholder),
            control = control,
            style = style,
            source = source,
            modifier = Modifier.weight(1f).focusRequester(focus),
        )
    }
}

@Composable
private fun TagEntry(
    session: TagSession,
    placeholder: String?,
    spoken: SpokenTags,
    control: TagControl,
    style: TagsInputStyle,
    source: MutableInteractionSource,
    modifier: Modifier,
) {
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val handlers = remember(session, isReversed) { handlersOf(session = session, isReversed = isReversed) }
    val keys = Modifier.onPreviewKeyEvent { event ->
        val handler = handlers[event.key]?.takeIf { control.isEnabled && event.type == KeyEventType.KeyDown }
        handler?.invoke() == true
    }
    val onTyped = remember(session, session.commits) { { typed: String -> session.typed(typed) } }
    TextFieldCore(
        text = FieldText(value = session.text, onValueChange = onTyped, placeholder = placeholder),
        modifier = modifier.then(
            Modifier
                .widthIn(min = style.inputMinWidth.scaledWithText())
                .heightIn(min = style.tag.height.scaledWithText())
                .then(keys)
                .fieldControl(
                    value = spoken.tags.ifEmpty { null },
                    fallback = spoken.fallback,
                    isInvalid = control.isInvalid,
                ),
        ),
        enabled = control.isEnabled,
        options = InputOptions(),
        isSingleLine = true,
        padding = PaddingValues(horizontal = style.inputPadding),
        style = style.text,
        interactionSource = source,
    )
}

private fun handlersOf(session: TagSession, isReversed: Boolean): Map<Key, () -> Boolean> {
    val forward = Key.DirectionLeft.takeIf { isReversed } ?: Key.DirectionRight
    val backward = Key.DirectionRight.takeIf { isReversed } ?: Key.DirectionLeft
    return mapOf(
        Key.Enter to session::submit,
        Key.NumPadEnter to session::submit,
        Key.Backspace to session::erase,
        Key.Delete to session::delete,
        Key.Escape to session::release,
        forward to { session.step(isForward = true) },
        backward to { session.step(isForward = false) },
    )
}

/**
 * A tag of a [TagsInput]: a short text with a button that removes it.
 *
 * A tags input shows its tags itself; use this one for a row of removable tags of your own, such as the filters above
 * a list. The button is named after the tag and takes no focus: in a tags input the keys of the input remove a tag.
 *
 * @param text the text of the tag.
 * @param onRemove called when the button of the tag is pressed.
 * @param modifier the modifier of the tag.
 * @param isHighlighted whether the tag shows the highlight of the keys.
 * @param enabled whether the tag can be removed.
 * @param style the look of the tag.
 * @since 1.0.0
 */
@Composable
public fun TagsInputTag(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    enabled: Boolean = true,
    style: TagsInputTagStyle = tagsInputStyle().tag,
) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isDisabled = !enabled)
    val label = style.removeLabel(text)
    val click = Modifier.clickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onRemove,
    )
    val remove = Modifier
        .size(style.height.scaledWithText())
        .semantics { contentDescription = label }
        .pressableCursor(enabled = enabled)
        .hoverable(interactionSource = source, enabled = enabled)
        .focusProperties { canFocus = false }
        .then(click)
    val face = Modifier.surface(
        shape = style.shape,
        color = style.highlightContainer.takeIf { isHighlighted } ?: style.container,
        border = style.highlightBorder.takeIf { isHighlighted } ?: style.border,
    )
    Row(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.height.scaledWithText())
                .then(face)
                .padding(start = style.startPadding),
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = style.textStyle,
            color = style.highlightContent.takeIf { isHighlighted } ?: style.content,
            maxLines = 1.linesScaledWithText(),
        )
        Box(modifier = remove, contentAlignment = Alignment.Center) {
            Icon(
                icon = style.removeIcon,
                contentDescription = null,
                style = IconStyle(
                    size = style.removeIconSize,
                    color = style.highlightContent.takeIf { isHighlighted } ?: style.removeColor.resolve(state),
                ),
            )
        }
    }
}
