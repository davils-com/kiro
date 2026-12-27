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

package com.davils.kiro.ui.components.editable

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.isSubmit
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.FieldText
import com.davils.kiro.ui.components.primitive.textfield.TextFieldCore
import com.davils.kiro.ui.components.primitive.textfield.collectFieldState
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

private val editKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.F2)

/**
 * A text that becomes an input in place, such as the title of a document or the name of a row.
 *
 * A click on the text, or Enter or F2 while it has the focus, starts editing. Enter keeps what was typed, Escape drops
 * it and restores the text, and leaving the input keeps or drops it as [options] say. The text and the input have the
 * same height, padding and text style, so nothing around them moves, and after Enter or Escape the focus is back on the
 * text. With `hasControls` a button beside the text starts editing and two buttons keep and drop it; they are reached
 * with the pointer, the keys above do the same.
 *
 * What is typed belongs to the [value] it was typed over: when [value] changes while the text is edited, the input
 * shows the new text and what was typed is dropped. Give an editable that shows one record after another a `key` of the
 * record.
 *
 * @param value the text.
 * @param onValueChange called with the new text when an edit is kept and changed it.
 * @param modifier the modifier of the editable.
 * @param placeholder the text shown while [value] is empty, or `null` for none.
 * @param options how editing starts and ends, and whether the buttons are shown.
 * @param enabled whether the text can be edited.
 * @param style the look, the icons and the texts; `editableStyle(EditableSize.Lg)` gives another size.
 * @since 1.0.0
 */
@Composable
public fun Editable(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    options: EditableOptions = EditableOptions(),
    enabled: Boolean = true,
    style: EditableStyle = editableStyle(),
) {
    val session = remember { EditSession() }
    session.follow(value)
    val focus = remember { FocusRequester() }
    var width by remember { mutableIntStateOf(0) }
    val begin = { session.begin(value) }
    val leave = { isKept: Boolean, isReturning: Boolean ->
        val kept = session.finish(isKept = isKept, isReturning = isReturning)
        if (kept != null) onValueChange(kept)
    }
    LaunchedEffect(key1 = session.isEditing, key2 = session.isReturning) {
        if (!session.isEditing && session.isReturning) {
            focus.requestFocus()
            session.returned()
        }
    }
    LaunchedEffect(enabled) { if (!enabled) leave(false, false) }
    Row(
        modifier = modifier.alpha(disabledAlphaOf(isDisabled = !enabled, alpha = style.disabledAlpha)),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (session.isEditing) {
            true -> {
                EditableInput(
                    session = session,
                    placeholder = placeholder,
                    minWidth = with(LocalDensity.current) { width.toDp() },
                    isSubmittedOnBlur = options.isSubmittedOnBlur,
                    style = style,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                    onLeave = leave,
                )
            }

            false -> {
                EditablePreview(
                    text = value.ifEmpty { placeholder.orEmpty() },
                    isPlaceholder = value.isEmpty(),
                    enabled = enabled,
                    activation = options.activation,
                    style = style,
                    modifier = Modifier
                        .weight(weight = 1f, fill = false)
                        .onSizeChanged { size -> width = size.width }
                        .focusRequester(focus),
                    onEdit = begin,
                )
            }
        }
        if (options.hasControls) {
            EditableControls(
                isEditing = session.isEditing,
                enabled = enabled,
                style = style,
                onEdit = begin,
                onLeave = leave,
            )
        }
    }
}

@Composable
private fun EditablePreview(
    text: String,
    isPlaceholder: Boolean,
    enabled: Boolean,
    activation: EditableActivation,
    style: EditableStyle,
    modifier: Modifier,
    onEdit: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isDisabled = !enabled)
    val colors = style.colors.animate(state = state, animation = style.colorAnimation)
    val isDouble = activation == EditableActivation.DoubleClick
    val keys = Modifier.onKeyEvent { event ->
        val isEdit = enabled && event.type == KeyEventType.KeyDown && event.key in editKeys
        if (isEdit) onEdit()
        isEdit
    }
    val click = Modifier.combinedClickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClickLabel = style.editLabel,
        role = Role.Button,
        onDoubleClick = onEdit.takeIf { isDouble },
        onClick = { if (!isDouble) onEdit() },
    )
    val face = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    Box(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.height.scaledWithText())
                .then(face)
                .hoverable(interactionSource = source, enabled = enabled)
                .fieldControl(value = text.ifEmpty { null }, fallback = style.editLabel.takeIf { text.isEmpty() })
                .then(keys)
                .pointerHoverIcon(PointerIcon.Text.takeIf { enabled } ?: PointerIcon.Default)
                .focusAnchor()
                .then(click)
                .padding(horizontal = style.horizontalPadding),
        ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = style.text.textStyle,
            color = style.text.placeholderColor.takeIf { isPlaceholder } ?: colors.content,
        )
    }
}

@Composable
private fun EditableInput(
    session: EditSession,
    placeholder: String?,
    minWidth: Dp,
    isSubmittedOnBlur: Boolean,
    style: EditableStyle,
    modifier: Modifier,
    onLeave: (isKept: Boolean, isReturning: Boolean) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val focus = remember { FocusRequester() }
    var hasHeldFocus by remember { mutableStateOf(false) }
    val state = source.collectFieldState(isDisabled = false, isInvalid = false)
    val colors = style.editColors.animate(state = state, animation = style.colorAnimation)
    LaunchedEffect(Unit) { focus.requestFocus() }
    val keys = Modifier.onPreviewKeyEvent { event ->
        val isDown = event.type == KeyEventType.KeyDown
        val isSubmit = event.isSubmit
        val isCancel = isDown && event.key == Key.Escape
        if (isSubmit || isCancel) onLeave(isSubmit, true)
        isSubmit || isCancel
    }
    val blur = Modifier.onFocusChanged { focused ->
        if (!focused.hasFocus && hasHeldFocus) onLeave(isSubmittedOnBlur, false)
        hasHeldFocus = focused.hasFocus
    }
    val face = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    CompositionLocalProvider(LocalContentColor provides colors.content) {
        TextFieldCore(
            text = FieldText(
                value = session.draft,
                onValueChange = { typed -> session.draft = typed },
                placeholder = placeholder,
            ),
            modifier = modifier.then(
                Modifier
                    .widthIn(min = minWidth)
                    .heightIn(min = style.height.scaledWithText())
                    .then(face)
                    .focusRequester(focus)
                    .then(blur)
                    .then(keys)
                    .fieldControl(fallback = placeholder ?: style.editLabel),
            ),
            enabled = true,
            options = InputOptions(),
            isSingleLine = true,
            padding = PaddingValues(horizontal = style.horizontalPadding),
            style = style.text,
            interactionSource = source,
        )
    }
}

@Composable
private fun EditableControls(
    isEditing: Boolean,
    enabled: Boolean,
    style: EditableStyle,
    onEdit: () -> Unit,
    onLeave: (isKept: Boolean, isReturning: Boolean) -> Unit,
) {
    when (isEditing) {
        true -> {
            EditableAction(icon = style.submitIcon, label = style.submitLabel, enabled = true, style = style) {
                onLeave(true, true)
            }
            EditableAction(icon = style.cancelIcon, label = style.cancelLabel, enabled = true, style = style) {
                onLeave(false, true)
            }
        }

        false -> {
            EditableAction(
                icon = style.editIcon,
                label = style.editLabel,
                enabled = enabled,
                style = style,
                onClick = onEdit,
            )
        }
    }
}

@Composable
private fun EditableAction(
    icon: IconGraphic,
    label: String,
    enabled: Boolean,
    style: EditableStyle,
    onClick: () -> Unit,
) {
    val named = Modifier.semantics { contentDescription = label }
    Button(
        onClick = onClick,
        modifier = named.focusProperties { canFocus = false },
        enabled = enabled,
        style = style.button,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}
