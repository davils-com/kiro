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

package com.davils.kiro.ui.code.sandboxrun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.console.ConsoleLog
import com.davils.kiro.ui.code.console.defaultConsoleStyle
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.primitive.durationTextOf
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.code.sandbox.SandboxStatusBadge
import com.davils.kiro.ui.code.sandbox.statusLabelOf
import com.davils.kiro.ui.code.sandbox.statusToneOf
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.PressGuard
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Play
import com.davils.kiro.ui.icons.lucide.Square
import kotlin.time.Duration

/**
 * One run of code in a sandbox: a button that starts or stops it, its state, how long it took, its exit code and the
 * messages it wrote.
 *
 * The run happens elsewhere: [status], [lines], [duration] and [exitCode] come from the caller, and the buttons only
 * report a press. While the run goes on the button stops it, otherwise it starts it; a button without its callback is
 * not shown. The button acts only on what it said when the press began and rests for a moment after it changed, so a
 * double click starts a run without stopping it. The messages show warnings and errors in their status colors with an
 * icon, follow new messages and scroll with the arrow keys, Page Up, Page Down, Home and End while they have the focus.
 *
 * @param status the state of the run, shown in a badge of its tone.
 * @param lines the messages the run wrote.
 * @param modifier the modifier of the run.
 * @param onRun called when the button that starts the run is pressed, or `null` to show no such button.
 * @param onStop called when the button that stops the run is pressed, or `null` to show no such button.
 * @param duration how long the run took or has taken so far, or `null` to show no duration.
 * @param exitCode the exit code with which the run ended, or `null` to show none.
 * @param style the look and the texts of the run.
 * @since 1.0.0
 */
@Composable
public fun SandboxRun(
    status: SandboxStatus,
    lines: List<ConsoleLine>,
    modifier: Modifier = Modifier,
    onRun: (() -> Unit)? = null,
    onStop: (() -> Unit)? = null,
    duration: Duration? = null,
    exitCode: Int? = null,
    style: SandboxRunStyle = sandboxRunStyle(),
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(style.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isRunning = status == SandboxStatus.Running
            val guard = rememberPressGuard(isRunning)
            val action = onStop.takeIf { isRunning } ?: onRun.takeIf { !isRunning }
            action?.let { act -> RunButton(onClick = act, isStop = isRunning, guard = guard, style = style) }
            SandboxStatusBadge(status = status, badge = style.badge, tone = style.statusTone, label = style.statusLabel)
            Spacer(modifier = Modifier.weight(1f))
            duration?.let { taken ->
                Text(
                    text = durationTextOf(duration = taken, formats = theme.formats),
                    style = style.metaStyle,
                    color = style.metaColor,
                )
            }
            exitCode?.let { code ->
                Text(
                    text = style.exitCodeLabel(code),
                    style = style.metaStyle,
                    color = style.successColor.takeIf { code == 0 } ?: style.failureColor,
                )
            }
        }
        ConsoleLog(lines = lines, style = style.console)
    }
}

@Composable
private fun RunButton(onClick: () -> Unit, isStop: Boolean, guard: PressGuard, style: SandboxRunStyle) {
    val icon = style.stopIcon.takeIf { isStop } ?: style.runIcon
    val label = style.stopLabel.takeIf { isStop } ?: style.runLabel
    Button(
        onClick = { guard.act(onClick) },
        modifier = Modifier.guardedBy(guard),
        variant = ButtonVariant.Outline,
        size = ButtonSize.Sm,
        style = style.action,
    ) {
        Icon(icon = icon, placement = IconPlacement.Leading)
        Text(text = label)
    }
}

internal fun defaultSandboxRunStyle(theme: Theme): SandboxRunStyle {
    val colors = theme.colors
    val texts = CodeTexts.sandboxRun
    val formats = theme.formats
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return SandboxRunStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 3f),
        gap = theme.spacing(steps = 2f),
        action = buttons.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm),
        runIcon = Lucide.Play,
        runLabel = texts.run.text(formats),
        stopIcon = Lucide.Square,
        stopLabel = texts.stop.text(formats),
        badge = theme.components.resolve(BadgeStyleKey, theme).resolve(theme, BadgeVariant.Outline),
        statusTone = { status -> statusToneOf(status = status, theme = theme) },
        statusLabel = { status -> statusLabelOf(status = status, theme = theme) },
        metaStyle = theme.codeStyleOf(size = theme.typography.scale.xs),
        metaColor = colors.content.subtle,
        exitCodeLabel = { code -> texts.exitCode(code = code.toLong()).text(formats) },
        successColor = colors.status.success.content,
        failureColor = colors.status.critical.content,
        console = defaultConsoleStyle(theme),
    )
}
