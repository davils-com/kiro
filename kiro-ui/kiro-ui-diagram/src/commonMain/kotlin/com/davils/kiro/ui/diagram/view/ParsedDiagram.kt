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

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.diagram.model.internal.DiagramModel

/**
 * A diagram that was read by [DiagramParser] and can be drawn.
 *
 * @property source the text of the diagram.
 * @property title the title that the text gives the diagram, or null.
 * @property description the description for a screen reader that the text gives the diagram, or null.
 * @property model what the diagram shows.
 * @since 1.0.0
 */
@Immutable
public class ParsedDiagram internal constructor(
    public val source: String,
    public val title: String?,
    public val description: String?,
    internal val model: DiagramModel,
) {
    override fun equals(other: Any?): Boolean = other is ParsedDiagram && source == other.source

    override fun hashCode(): Int = source.hashCode()

    override fun toString(): String = "ParsedDiagram(source=$source)"
}
