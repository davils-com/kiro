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
package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.desktop.texts.DesktopTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun PassphraseForm(question: PassphraseQuestion) {
    val entry = remember(question) { PassphraseEntry(question) }
    val texts = DesktopTexts.passphrase
    val length = texts.length(length = question.request.minimumLength.toLong())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event -> isPressed(event, setOf(Key.Escape), entry::cancel) }
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Introduction(entry.isNew)
        Entry(
            label = texts.label,
            value = entry.text,
            isFocused = true,
            hint = length.takeIf { entry.isNew },
            error = texts.wrong.takeIf { entry.isWrong },
            onChange = { text -> entry.text = text },
            onSubmit = entry::submit,
        )
        if (entry.isNew) {
            Entry(
                label = texts.repeat,
                value = entry.repeated,
                error = texts.different.takeIf { entry.isDifferent },
                onChange = { text -> entry.repeated = text },
                onSubmit = entry::submit,
            )
        }
        Actions(entry)
    }
}

@Composable
private fun Introduction(isNew: Boolean) {
    val texts = DesktopTexts.passphrase
    val title = texts.create.takeIf { isNew } ?: texts.unlock
    val hint = texts.createHint.takeIf { isNew } ?: texts.unlockHint
    val theme = Theme.current
    Text(
        text = title.text(),
        modifier = Modifier.semantics { heading() },
        style = TextStyle(fontSize = theme.typography.scale.lg.fontSize, fontWeight = FontWeight.SemiBold),
    )
    Text(text = hint.text(), color = theme.colors.content.subtle)
}

@Composable
private fun Actions(entry: PassphraseEntry) {
    val texts = DesktopTexts.passphrase
    val submit = texts.save.takeIf { entry.isNew } ?: texts.open
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space = 8.dp, alignment = Alignment.End),
    ) {
        Button(onClick = entry::cancel, variant = ButtonVariant.Outline) { Text(texts.cancel.text()) }
        Button(onClick = entry::submit) { Text(submit.text()) }
    }
}

@Composable
private fun Entry(
    label: Message,
    value: String,
    isFocused: Boolean = false,
    hint: Message? = null,
    error: Message? = null,
    onChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (isFocused) focus.requestFocus() }
    Field(isInvalid = error != null, isRequired = true) {
        FieldLabel(label.text())
        Input(
            value = value,
            onValueChange = onChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focus)
                .onPreviewKeyEvent { event -> isPressed(event, setOf(Key.Enter, Key.NumPadEnter), onSubmit) },
            options = InputOptions(
                isSecure = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            ),
        )
        hint?.let { text -> FieldDescription(text.text()) }
        FieldError(listOfNotNull(error?.text()))
    }
}

private fun isPressed(event: KeyEvent, keys: Set<Key>, action: () -> Unit): Boolean {
    val isPressed = event.key in keys && event.type == KeyEventType.KeyDown
    if (isPressed) action()
    return isPressed
}
