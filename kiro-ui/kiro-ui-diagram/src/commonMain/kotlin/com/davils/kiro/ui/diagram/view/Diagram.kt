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

package com.davils.kiro.ui.diagram.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.code.text.LongText
import com.davils.kiro.ui.diagram.drawing.internal.DiagramDrawing
import com.davils.kiro.ui.diagram.drawing.internal.PieDiagram
import com.davils.kiro.ui.diagram.drawing.internal.rememberDrawing
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.speech.internal.rememberSpeech
import com.davils.kore.core.outcome.fold

/**
 * Shows a diagram in the notation of Mermaid: a flowchart, a state diagram, a sequence diagram or a pie chart.
 *
 * A diagram that cannot be read, or that is larger than a window can hold, shows its source, so nothing gets lost. A
 * screen reader says the diagram link by link, or the description that its text gives with `accDescr`. The diagram is
 * as large as it needs to be; put a large one into a [com.davils.kiro.ui.components.scrollarea.ScrollArea] with a
 * label, so that the keyboard scrolls it as well.
 *
 * @param source the text of the diagram, such as `flowchart LR` and its lines.
 * @param modifier the modifier of the diagram.
 * @param style the look of the diagram.
 * @since 1.0.0
 */
@Composable
public fun Diagram(source: String, modifier: Modifier = Modifier, style: DiagramStyle = diagramStyle()) {
    val parsed = remember(source) { DiagramParser.parse(source) }
    parsed.fold(
        onSuccess = { diagram -> Diagram(diagram = diagram, modifier = modifier, style = style) },
        onFailure = { LongText(text = source, modifier = modifier, style = style.sourceStyle) },
    )
}

/**
 * Shows a diagram that was read before, or its source if the diagram is larger than a window can hold.
 *
 * @param diagram the diagram.
 * @param modifier the modifier of the diagram.
 * @param style the look of the diagram.
 * @since 1.0.0
 */
@Composable
public fun Diagram(diagram: ParsedDiagram, modifier: Modifier = Modifier, style: DiagramStyle = diagramStyle()) {
    val spoken = rememberSpeech(diagram)
    val drawing = diagram.model.takeUnless { model -> model is PieModel }?.let { model ->
        rememberDrawing(model = model, style = style)
    }
    if (drawing?.isDrawable == false) {
        val named = modifier.semantics(mergeDescendants = true) { contentDescription = spoken }
        LongText(text = diagram.source, modifier = named, style = style.sourceStyle)
        return
    }
    val described = Modifier.clearAndSetSemantics {
        contentDescription = spoken
        role = Role.Image
    }
    Column(
        modifier = modifier.then(described),
        verticalArrangement = Arrangement.spacedBy(style.spacing.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        diagram.title?.let { title ->
            LongText(text = title, style = style.textStyle.copy(color = style.node.color))
        }
        (diagram.model as? PieModel)?.let { model -> PieDiagram(model = model, style = style) }
        drawing?.let { shown -> DrawnDiagram(shown) }
    }
}

@Composable
private fun DrawnDiagram(drawing: DiagramDrawing) {
    val size = with(LocalDensity.current) { drawing.size.toDpSize() }
    Spacer(modifier = Modifier.size(size).drawBehind { drawing.draw(this) })
}
