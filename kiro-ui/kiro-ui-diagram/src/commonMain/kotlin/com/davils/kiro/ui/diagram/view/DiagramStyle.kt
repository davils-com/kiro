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
import androidx.compose.ui.text.TextStyle

/**
 * The look of a [Diagram].
 *
 * @property node the look of nodes, states and participants.
 * @property group the look of groups and frames.
 * @property note the look of notes.
 * @property line the look of links and messages.
 * @property spacing the distances.
 * @property textStyle the text of the shapes.
 * @property labelStyle the text of links, notes and groups.
 * @property sourceStyle the text of a diagram that cannot be read.
 * @property label the spoken name of a diagram in Markdown that is wider than its page, where the Tab key stops.
 * @since 1.0.0
 */
@Immutable
public class DiagramStyle(
    public val node: DiagramShapeStyle,
    public val group: DiagramShapeStyle,
    public val note: DiagramShapeStyle,
    public val line: DiagramLineStyle,
    public val spacing: DiagramSpacing,
    public val textStyle: TextStyle,
    public val labelStyle: TextStyle,
    public val sourceStyle: TextStyle,
    public val label: String,
) {
    /**
     * Returns a copy of this [DiagramStyle] with the given values replaced and every other value kept.
     *
     * @param node the new value of [node].
     * @param group the new value of [group].
     * @param note the new value of [note].
     * @param line the new value of [line].
     * @param spacing the new value of [spacing].
     * @param textStyle the new value of [textStyle].
     * @param labelStyle the new value of [labelStyle].
     * @param sourceStyle the new value of [sourceStyle].
     * @param label the new value of [label].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        node: DiagramShapeStyle = this.node,
        group: DiagramShapeStyle = this.group,
        note: DiagramShapeStyle = this.note,
        line: DiagramLineStyle = this.line,
        spacing: DiagramSpacing = this.spacing,
        textStyle: TextStyle = this.textStyle,
        labelStyle: TextStyle = this.labelStyle,
        sourceStyle: TextStyle = this.sourceStyle,
        label: String = this.label,
    ): DiagramStyle = DiagramStyle(
        node = node,
        group = group,
        note = note,
        line = line,
        spacing = spacing,
        textStyle = textStyle,
        labelStyle = labelStyle,
        sourceStyle = sourceStyle,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is DiagramStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DiagramStyle(" +
        "node=$node, " +
        "group=$group, " +
        "note=$note, " +
        "line=$line, " +
        "spacing=$spacing, " +
        "textStyle=$textStyle, " +
        "labelStyle=$labelStyle, " +
        "sourceStyle=$sourceStyle, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        node,
        group,
        note,
        line,
        spacing,
        textStyle,
        labelStyle,
        sourceStyle,
        label,
    )
}
