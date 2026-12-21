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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.separator.SeparatorStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.announced

/**
 * The text of an [ActionBar] that says how many things are selected, such as "Selected: 3".
 *
 * The text is announced when it appears and whenever the count changes.
 *
 * @param count how many things are selected.
 * @param modifier the modifier of the text.
 * @param style the style that gives the text, its color and its text style.
 * @since 1.0.0
 */
@Composable
public fun ActionBarSelection(count: Int, modifier: Modifier = Modifier, style: ActionBarStyle = actionBarStyle()) {
    val text = style.selection(count)
    Text(
        text = text,
        modifier = modifier.announced(text).padding(horizontal = style.selectionPadding),
        style = style.selectionTextStyle,
        color = style.selectionColor,
    )
}

/**
 * The fine line that sets two groups of parts of an [ActionBar] apart.
 *
 * @param modifier the modifier of the line.
 * @param style the style that gives the height, the thickness and the color of the line.
 * @since 1.0.0
 */
@Composable
public fun ActionBarSeparator(modifier: Modifier = Modifier, style: ActionBarStyle = actionBarStyle()) {
    Separator(
        modifier = modifier.height(style.separatorHeight),
        orientation = Orientation.Vertical,
        style = SeparatorStyle(thickness = style.separatorThickness, color = style.separatorColor),
    )
}

/**
 * The button that closes an [ActionBar], named by the close label of the style.
 *
 * @param onClick called when the button is pressed.
 * @param modifier the modifier of the button.
 * @param style the style that gives the look, the icon and the spoken label of the button.
 * @since 1.0.0
 */
@Composable
public fun ActionBarClose(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ActionBarStyle = actionBarStyle(),
) {
    Button(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = style.closeLabel },
        style = style.close,
    ) {
        Icon(icon = style.closeIcon, placement = IconPlacement.Inline)
    }
}
