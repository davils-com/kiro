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

package com.davils.kiro.ui.components.hint

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.kbd.KbdGroup
import com.davils.kiro.ui.components.kbd.KbdStyleKey
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.components.tooltip.TooltipStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private const val GAP_STEPS: Float = 2f

/**
 * A short note about its trigger, shown beside it while the pointer is over the trigger or the keyboard is on it, with
 * the keys of a shortcut beside the text.
 *
 * The hint is a tooltip: it does not take the focus, a press on the trigger and the Escape key hide it, and a screen
 * reader says its text and its keys as the description of the trigger when the keyboard reaches it.
 *
 * @param text the text of the hint.
 * @param modifier the modifier of the box around the trigger.
 * @param keys the keys of the shortcut that does the same as the trigger, such as `Ctrl` and `S`, or none.
 * @param placement the side of the trigger the hint opens on and its alignment along that side.
 * @param style the look and the spoken text of the hint.
 * @param shortcut what is shown beside the text, by default the [keys] as a [HintShortcut].
 * @param trigger the content the hint describes.
 * @since 1.0.0
 */
@Composable
public fun Hint(
    text: String,
    modifier: Modifier = Modifier,
    keys: List<String> = emptyList(),
    placement: Placement = Placement(side = Side.Top),
    style: HintStyle = hintStyle(),
    shortcut: @Composable RowScope.() -> Unit = { HintShortcut(keys = keys, style = style) },
    trigger: @Composable () -> Unit,
) {
    Tooltip(
        tooltip = {
            Text(text = text)
            shortcut()
        },
        modifier = modifier,
        placement = placement,
        label = style.description(text, keys),
        style = style.bubble,
        trigger = trigger,
    )
}

/**
 * The keys of the shortcut of a [Hint], each as a key of the keyboard.
 *
 * @param keys the keys of the shortcut; nothing is shown without one.
 * @param modifier the modifier of the group of keys.
 * @param style the style of the hint, which gives the look of the keys.
 * @since 1.0.0
 */
@Composable
public fun HintShortcut(keys: List<String>, modifier: Modifier = Modifier, style: HintStyle = hintStyle()) {
    if (keys.isEmpty()) return
    KbdGroup(modifier = modifier, style = style.keys) {
        keys.forEach { key -> Kbd(style = style.keys) { Text(text = key) } }
    }
}

internal fun defaultHintStyle(theme: Theme): HintStyle {
    val tooltips = theme.components.resolve(TooltipStyleKey, theme)
    val keys = theme.components.resolve(KbdStyleKey, theme)
    val bubble = tooltips.resolve(theme)
    val spoken = HintText(theme.formats)
    return HintStyle(
        bubble = bubble.copy(gap = theme.spacing(GAP_STEPS)),
        keys = keys.resolve(theme).copy(container = bubble.content, content = bubble.container),
        description = spoken::of,
    )
}
