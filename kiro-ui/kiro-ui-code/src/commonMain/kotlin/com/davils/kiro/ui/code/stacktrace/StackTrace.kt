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

package com.davils.kiro.ui.code.stacktrace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.copy.CodeCopyButton
import com.davils.kiro.ui.code.disclosure.DisclosureContent
import com.davils.kiro.ui.code.disclosure.DisclosureKeys
import com.davils.kiro.ui.code.disclosure.DisclosureRow
import com.davils.kiro.ui.code.disclosure.DisclosureState
import com.davils.kiro.ui.code.disclosure.DisclosureStyleKey
import com.davils.kiro.ui.code.disclosure.PressableRow
import com.davils.kiro.ui.code.disclosure.rememberDisclosureKeys
import com.davils.kiro.ui.code.disclosure.rememberDisclosureState
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.text.LongText
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf

/**
 * A card for an error and the stack of calls that led to it: the type and the message of the error, a button that
 * copies the whole trace, and the frames in a list that can be shown and hidden.
 *
 * The card shows what it is given and reads no file. Each frame shows its function and where it was in the code;
 * frames of libraries are shown in subtle text, and each run of them is folded into one row until it is opened. When
 * [onFrameClick] is set, every frame is a button that calls it, such as to open the file at the line.
 *
 * @param type the type of the error, such as `IllegalStateException`.
 * @param message the message of the error; an empty message is left out.
 * @param frames the frames, from the innermost call outwards.
 * @param modifier the modifier of the card.
 * @param onFrameClick called with the frame that was pressed, or `null` if the frames cannot be pressed.
 * @param framesState whether the frames are shown, remembered and shown by default.
 * @param libraryKeys which runs of frames of libraries are opened, by the position of their first frame as text;
 * remembered and none by default.
 * @param style the look and the texts of the card.
 * @since 1.0.0
 */
@Composable
public fun StackTrace(
    type: String,
    message: String,
    frames: List<StackFrame>,
    modifier: Modifier = Modifier,
    onFrameClick: ((StackFrame) -> Unit)? = null,
    framesState: DisclosureState = rememberDisclosureState(isInitiallyExpanded = true),
    libraryKeys: DisclosureKeys = rememberDisclosureKeys(),
    style: StackTraceStyle = stackTraceStyle(),
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Header(type = type, message = message, frames = frames, style = style)
        if (frames.isNotEmpty()) {
            Frames(frames = frames, state = framesState, keys = libraryKeys, onFrameClick = onFrameClick, style = style)
        }
    }
}

@Composable
private fun Header(type: String, message: String, frames: List<StackFrame>, style: StackTraceStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = type, style = style.typeStyle, color = style.typeColor)
            if (message.isNotEmpty()) LongText(text = message, style = style.messageStyle, color = style.messageColor)
        }
        CodeCopyButton(style = style.copyButton) { traceTextOf(type = type, message = message, frames = frames) }
    }
}

@Composable
private fun Frames(
    frames: List<StackFrame>,
    state: DisclosureState,
    keys: DisclosureKeys,
    onFrameClick: ((StackFrame) -> Unit)?,
    style: StackTraceStyle,
) {
    val runs by remember(frames) { derivedStateOf { runsOf(frames) } }
    Column(modifier = Modifier.fillMaxWidth()) {
        DisclosureRow(
            isExpanded = state.isExpanded,
            onToggle = state::toggle,
            style = style.disclosure,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = style.framesLabel(frames.size), style = style.framesStyle, color = style.framesColor)
        }
        DisclosureContent(isExpanded = state.isExpanded, style = style.disclosure) {
            Column(modifier = Modifier.fillMaxWidth().padding(start = style.frameIndent)) {
                runs.forEach { run -> Run(run = run, keys = keys, onFrameClick = onFrameClick, style = style) }
            }
        }
    }
}

@Composable
private fun Run(run: FrameRun, keys: DisclosureKeys, onFrameClick: ((StackFrame) -> Unit)?, style: StackTraceStyle) {
    if (!run.isLibrary) {
        run.frames.forEach { frame -> Frame(frame = frame, onFrameClick = onFrameClick, style = style) }
        return
    }
    val isExpanded = keys.isExpanded(run.key)
    DisclosureRow(
        isExpanded = isExpanded,
        onToggle = { keys.toggle(run.key) },
        style = style.disclosure,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = style.libraryLabel(run.frames.size), style = style.framesStyle, color = style.framesColor)
    }
    DisclosureContent(isExpanded = isExpanded, style = style.disclosure) {
        run.frames.forEach { frame -> Frame(frame = frame, onFrameClick = onFrameClick, style = style) }
    }
}

@Composable
private fun Frame(frame: StackFrame, onFrameClick: ((StackFrame) -> Unit)?, style: StackTraceStyle) {
    if (onFrameClick == null) {
        val padding = Modifier.padding(style.frame.padding)
        Row(modifier = Modifier.fillMaxWidth().then(padding), verticalAlignment = Alignment.CenterVertically) {
            FrameText(frame = frame, style = style)
        }
        return
    }
    PressableRow(onClick = { onFrameClick(frame) }, style = style.frame, modifier = Modifier.fillMaxWidth()) {
        FrameText(frame = frame, style = style)
    }
}

@Composable
private fun FrameText(frame: StackFrame, style: StackTraceStyle) {
    val color = style.libraryColor.takeIf { frame.isLibrary } ?: style.functionColor
    Column(verticalArrangement = Arrangement.spacedBy(style.frameGap)) {
        Text(text = frame.function, style = style.functionStyle, color = color)
        locationOf(frame)?.let { location ->
            Text(text = location, style = style.locationStyle, color = style.locationColor)
        }
    }
}

internal fun defaultStackTraceStyle(theme: Theme): StackTraceStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.stackTrace
    val formats = theme.formats
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    val copy = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default)
    val disclosure = theme.components.resolve(DisclosureStyleKey, theme).resolve(theme)
    return StackTraceStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        typeStyle = theme.codeStyleOf(size = scale.sm, weight = FontWeight.Medium),
        typeColor = colors.status.critical.content,
        messageStyle = theme.textStyleOf(size = scale.sm),
        messageColor = colors.content.strong,
        copyButton = copy.copy(copyLabel = texts.copy.text(formats)),
        disclosure = disclosure,
        framesLabel = { count -> texts.frames(count = count.toLong()).text(formats) },
        libraryLabel = { count -> texts.libraryFrames(count = count.toLong()).text(formats) },
        framesStyle = theme.textStyleOf(size = scale.sm),
        framesColor = colors.content.default,
        frame = disclosure.copy(minHeight = theme.sizes.xs.height),
        functionStyle = theme.codeStyleOf(size = scale.xs),
        functionColor = colors.content.default,
        libraryColor = colors.content.subtle,
        locationStyle = theme.codeStyleOf(size = scale.xs),
        locationColor = colors.content.subtle,
        frameGap = theme.spacing(steps = 0.5f),
        frameIndent = theme.spacing(steps = 1.5f),
    )
}
