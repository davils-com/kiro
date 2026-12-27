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

package com.davils.kiro.ui.components.copyfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.content.transferContent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * An icon button that copies a text to the clipboard and shows for a while whether the clipboard took it.
 *
 * After a copy the button shows the copied icon and announces it; when the clipboard refuses the text, the button
 * shows the failed icon and says so instead of claiming a copy. Both states end after the feedback duration of the
 * style. Use it beside a value of your own; a [CopyField] shows the value and this button in one field.
 *
 * @param value the text to copy.
 * @param modifier the modifier of the button.
 * @param enabled whether the button can be pressed.
 * @param style the look, the icons and the texts of the button.
 * @param secretDuration how long the clipboard keeps the text of a secret, which is also marked so that clipboard
 * managers leave it out, or `null` for a text that is no secret.
 * @param onResult called after every attempt with whether the clipboard took the text.
 * @since 1.0.0
 */
@Composable
public fun CopyButton(
    value: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: CopyButtonStyle = copyButtonStyle(),
    secretDuration: Duration? = null,
    onResult: (isCopied: Boolean) -> Unit = {},
) {
    val clipboard = LocalTransferClipboard.current
    val scope = rememberCoroutineScope()
    var phase by remember { mutableStateOf(CopyPhase.Idle) }
    var attempts by remember { mutableIntStateOf(0) }
    LaunchedEffect(key1 = phase, key2 = attempts) {
        if (phase != CopyPhase.Idle) {
            delay(style.feedbackDuration)
            phase = CopyPhase.Idle
        }
    }
    val label = labelOf(phase = phase, style = style)
    val tint = colorOf(phase = phase, style = style).takeOrElse { LocalContentColor.current }
    Button(
        onClick = {
            scope.launch {
                val content = transferContent { text(value) }
                val hidden = secretDuration?.let { duration ->
                    secretCopies.write(clipboard = clipboard, content = content, duration = duration)
                }
                val written = hidden ?: clipboard.write(content)
                phase = CopyPhase.Copied.takeIf { written.isSuccess } ?: CopyPhase.Failed
                attempts += 1
                onResult(written.isSuccess)
            }
        },
        modifier = modifier.then(
            Modifier
                .semantics { contentDescription = label }
                .announced(announcementOf(phase = phase, style = style)),
        ),
        enabled = enabled,
        style = style.button,
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) {
            Icon(icon = iconOf(phase = phase, style = style), placement = IconPlacement.Inline)
        }
    }
}

private fun labelOf(phase: CopyPhase, style: CopyButtonStyle): String = when (phase) {
    CopyPhase.Idle -> style.copyLabel
    CopyPhase.Copied -> style.copiedLabel
    CopyPhase.Failed -> style.failedLabel
}

private fun iconOf(phase: CopyPhase, style: CopyButtonStyle): IconGraphic = when (phase) {
    CopyPhase.Idle -> style.copyIcon
    CopyPhase.Copied -> style.copiedIcon
    CopyPhase.Failed -> style.failedIcon
}

private fun colorOf(phase: CopyPhase, style: CopyButtonStyle): Color = when (phase) {
    CopyPhase.Idle -> Color.Unspecified
    CopyPhase.Copied -> style.copiedColor
    CopyPhase.Failed -> style.failedColor
}

private fun announcementOf(phase: CopyPhase, style: CopyButtonStyle): String = when (phase) {
    CopyPhase.Idle -> ""
    CopyPhase.Copied -> style.copiedAnnouncement
    CopyPhase.Failed -> style.failedLabel
}

internal fun defaultCopyButtonStyle(theme: Theme): CopyButtonStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return CopyButtonStyle(
        button = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        copyIcon = Lucide.Copy,
        copiedIcon = Lucide.Check,
        failedIcon = Lucide.X,
        copiedColor = theme.colors.status.success.content,
        failedColor = theme.colors.status.critical.content,
        copyLabel = ComponentTexts.copyField.copy.text(theme.formats),
        copiedLabel = ComponentTexts.copyField.copied.text(theme.formats),
        failedLabel = ComponentTexts.copyField.failed.text(theme.formats),
        copiedAnnouncement = ComponentTexts.copyField.done.text(theme.formats),
        feedbackDuration = theme.motion.durations.confirmation,
    )
}
