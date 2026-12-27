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

package com.davils.kiro.ui.ai.suggestion

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

/**
 * Lays out suggestions in one row that scrolls sideways when it does not fit, such as the questions a person can ask
 * to begin a conversation.
 *
 * @param modifier the modifier of the row.
 * @param style the style whose gap separates the pills and whose padding keeps their focus rings visible.
 * @param content the suggestions, usually [Suggestion]s.
 * @since 1.0.0
 */
@Composable
public fun Suggestions(
    modifier: Modifier = Modifier,
    style: SuggestionStyle = suggestionStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.then(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(style.padding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Shows one suggestion as a pill that hands its text back when it is pressed, so that the caller can put it into the
 * composer or send it at once.
 *
 * @param suggestion the text of the suggestion, which the pill shows and hands back.
 * @param onClick called with [suggestion] when the pill is pressed.
 * @param modifier the modifier of the pill.
 * @param enabled whether the pill can be pressed.
 * @param style the look of the pill.
 * @param content what the pill shows, the text of the suggestion by default; it may add an icon.
 * @since 1.0.0
 */
@Composable
public fun Suggestion(
    suggestion: String,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: SuggestionStyle = suggestionStyle(),
    content: @Composable InlineScope.() -> Unit = { Text(suggestion) },
) {
    val guard = rememberPressGuard(subject = suggestion, canRest = false)
    Button(
        onClick = { guard.act { onClick(suggestion) } },
        modifier = modifier.guardedBy(guard),
        variant = ButtonVariant.Outline,
        size = ButtonSize.Sm,
        enabled = enabled,
        style = style.button,
        content = content,
    )
}

internal fun defaultSuggestionStyle(theme: Theme): SuggestionStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return SuggestionStyle(
        button = buttons.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm).copy(shape = CircleShape),
        gap = theme.spacing(steps = 2f),
        padding = theme.spacing(steps = 1f),
    )
}
