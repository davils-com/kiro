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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The controls of a [NodeCanvas] on a panel: zoom in, zoom out, fit every node into view and reset the view.
 *
 * Place it in the overlay of the canvas, for example aligned to a corner.
 *
 * @param state the state of the canvas the controls change.
 * @param modifier the modifier of the panel.
 * @param style the look of the canvas, which also gives the icons and the names of the controls.
 * @since 1.0.0
 */
@Composable
public fun CanvasControls(state: NodeCanvasState, modifier: Modifier = Modifier, style: CanvasStyle = canvasStyle()) {
    Column(modifier = modifier.panel(style.panel), verticalArrangement = Arrangement.spacedBy(style.controlGap)) {
        Control(icon = style.zoomInIcon, label = style.zoomInLabel, style = style) { state.zoomIn() }
        Control(icon = style.zoomOutIcon, label = style.zoomOutLabel, style = style) { state.zoomOut() }
        Control(icon = style.fitIcon, label = style.fitLabel, style = style) { state.fit() }
        Control(icon = style.resetIcon, label = style.resetLabel, style = style) { state.reset() }
    }
}

/**
 * A panel above a [NodeCanvas] for a legend, details of a node or actions.
 *
 * Place it in the overlay of the canvas, for example aligned to a corner.
 *
 * @param modifier the modifier of the panel.
 * @param style the look of the canvas, which also gives the look of the panel.
 * @param content the content of the panel.
 * @since 1.0.0
 */
@Composable
public fun CanvasPanel(
    modifier: Modifier = Modifier,
    style: CanvasStyle = canvasStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.panel(style.panel), content = content)
}

@Composable
private fun Control(icon: IconGraphic, label: String, style: CanvasStyle, onClick: () -> Unit) {
    Tooltip(tooltip = { Text(text = label) }) {
        Button(
            onClick = onClick,
            modifier = Modifier.semantics { contentDescription = label },
            style = style.control,
        ) { Icon(icon = icon, placement = IconPlacement.Inline) }
    }
}
