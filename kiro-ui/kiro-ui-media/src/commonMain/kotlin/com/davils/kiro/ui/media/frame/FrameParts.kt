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

package com.davils.kiro.ui.media.frame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.media.Framed

/**
 * Shows the header of a [Frame]: a title, an optional description below it and an optional action at its end.
 *
 * @param title the title, which is a heading to a screen reader.
 * @param modifier the modifier of the header.
 * @param description the description below the title, or `null` for none.
 * @param action the action at the end of the header, such as a button, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun FrameScope.FrameHeader(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val frameStyle = style
    val surface = Modifier.surface(shape = RectangleShape, color = frameStyle.headerContainer)
    Row(
        modifier = modifier.then(Modifier.fillMaxWidth().then(surface).padding(frameStyle.headerPadding)),
        horizontalArrangement = Arrangement.spacedBy(frameStyle.headerGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(frameStyle.headerGap)) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = frameStyle.titleStyle,
                color = frameStyle.titleColor,
            )
            description?.let { text ->
                Text(text = text, style = frameStyle.descriptionStyle, color = frameStyle.descriptionColor)
            }
        }
        action?.invoke()
    }
}

/**
 * Shows a panel of a [Frame]: a surface of its own that holds media or content and clips it to its shape.
 *
 * @param modifier the modifier of the panel.
 * @param isPadded whether the panel keeps the panel padding of the style around its content; a picture that fills
 * the panel takes none.
 * @param content the content of the panel.
 * @since 1.0.0
 */
@Composable
public fun FrameScope.FramePanel(
    modifier: Modifier = Modifier,
    isPadded: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val frameStyle = style
    val shape = frameStyle.panelShape
    val padding = frameStyle.panelPadding.takeIf { isPadded } ?: frameStyle.panelBorder.width
    val panel = modifier.then(Modifier.fillMaxWidth())
    Framed(shape = shape, color = frameStyle.panelContainer, border = frameStyle.panelBorder, modifier = panel) {
        Box(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Shows the footer of a [Frame]: a row below the panels, such as a caption or the state of what the frame shows.
 *
 * @param modifier the modifier of the footer.
 * @param content the content of the footer, from its start.
 * @since 1.0.0
 */
@Composable
public fun FrameScope.FrameFooter(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val frameStyle = style
    val surface = Modifier.surface(shape = RectangleShape, color = frameStyle.footerContainer)
    val provided = arrayOf(
        LocalContentColor provides frameStyle.footerColor,
        LocalTextStyle provides frameStyle.footerStyle,
    )
    CompositionLocalProvider(values = provided) {
        Row(
            modifier = modifier.then(Modifier.fillMaxWidth().then(surface).padding(frameStyle.footerPadding)),
            horizontalArrangement = Arrangement.spacedBy(frameStyle.footerGap),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
