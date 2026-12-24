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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.checkbox.CheckboxStyle
import com.davils.kiro.ui.components.prose.ProseStyle
import com.davils.kiro.ui.components.table.TableStyle
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.markdown.document.CalloutKind

/**
 * How a Markdown document looks.
 *
 * @property prose the look of the texts, headings, lists, quotes, code blocks and lines.
 * @property heading5Style the text style of a heading of the fifth level.
 * @property heading6Style the text style of a heading of the sixth level.
 * @property table the look of the tables.
 * @property cellMaxWidth the width at which the text of a table cell breaks.
 * @property checkbox the look of the boxes of tasks.
 * @property callouts the look of each kind of callout.
 * @property calloutShape the shape of a callout.
 * @property calloutPadding the padding around the content of a callout.
 * @property calloutGap the gap between the icon and the title and below them.
 * @property calloutTitleStyle the text style of the title of a callout.
 * @property imageShape the shape an image is cut to.
 * @property imageGap the gap between images that stand side by side.
 * @property sourceStyle the text style of what is shown as its source, such as HTML.
 * @property sourceColor the color of what is shown as its source.
 * @property footnoteTitleStyle the text style of the title above the footnotes.
 * @property footnoteStyle the text style of the footnotes.
 * @property footnoteBackIcon the icon of the button that leads from a footnote back to the text.
 * @property referenceStyle the look of the mark of a footnote in a text.
 * @property label the spoken name of a [LazyMarkdown], where the Tab key stops while it scrolls.
 * @since 1.0.0
 */
@Immutable
public class MarkdownStyle(
    public val prose: ProseStyle,
    public val heading5Style: TextStyle,
    public val heading6Style: TextStyle,
    public val table: TableStyle,
    public val cellMaxWidth: Dp,
    public val checkbox: CheckboxStyle,
    public val callouts: Map<CalloutKind, CalloutStyle>,
    public val calloutShape: Shape,
    public val calloutPadding: Dp,
    public val calloutGap: Dp,
    public val calloutTitleStyle: TextStyle,
    public val imageShape: Shape,
    public val imageGap: Dp,
    public val sourceStyle: TextStyle,
    public val sourceColor: Color,
    public val footnoteTitleStyle: TextStyle,
    public val footnoteStyle: TextStyle,
    public val footnoteBackIcon: IconGraphic,
    public val referenceStyle: SpanStyle,
    public val label: String,
) {
    /**
     * Returns a copy of this [MarkdownStyle] with the given values replaced and every other value kept.
     *
     * @param prose the new value of [prose].
     * @param heading5Style the new value of [heading5Style].
     * @param heading6Style the new value of [heading6Style].
     * @param table the new value of [table].
     * @param cellMaxWidth the new value of [cellMaxWidth].
     * @param checkbox the new value of [checkbox].
     * @param callouts the new value of [callouts].
     * @param calloutShape the new value of [calloutShape].
     * @param calloutPadding the new value of [calloutPadding].
     * @param calloutGap the new value of [calloutGap].
     * @param calloutTitleStyle the new value of [calloutTitleStyle].
     * @param imageShape the new value of [imageShape].
     * @param imageGap the new value of [imageGap].
     * @param sourceStyle the new value of [sourceStyle].
     * @param sourceColor the new value of [sourceColor].
     * @param footnoteTitleStyle the new value of [footnoteTitleStyle].
     * @param footnoteStyle the new value of [footnoteStyle].
     * @param footnoteBackIcon the new value of [footnoteBackIcon].
     * @param referenceStyle the new value of [referenceStyle].
     * @param label the new value of [label].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        prose: ProseStyle = this.prose,
        heading5Style: TextStyle = this.heading5Style,
        heading6Style: TextStyle = this.heading6Style,
        table: TableStyle = this.table,
        cellMaxWidth: Dp = this.cellMaxWidth,
        checkbox: CheckboxStyle = this.checkbox,
        callouts: Map<CalloutKind, CalloutStyle> = this.callouts,
        calloutShape: Shape = this.calloutShape,
        calloutPadding: Dp = this.calloutPadding,
        calloutGap: Dp = this.calloutGap,
        calloutTitleStyle: TextStyle = this.calloutTitleStyle,
        imageShape: Shape = this.imageShape,
        imageGap: Dp = this.imageGap,
        sourceStyle: TextStyle = this.sourceStyle,
        sourceColor: Color = this.sourceColor,
        footnoteTitleStyle: TextStyle = this.footnoteTitleStyle,
        footnoteStyle: TextStyle = this.footnoteStyle,
        footnoteBackIcon: IconGraphic = this.footnoteBackIcon,
        referenceStyle: SpanStyle = this.referenceStyle,
        label: String = this.label,
    ): MarkdownStyle = MarkdownStyle(
        prose = prose,
        heading5Style = heading5Style,
        heading6Style = heading6Style,
        table = table,
        cellMaxWidth = cellMaxWidth,
        checkbox = checkbox,
        callouts = callouts,
        calloutShape = calloutShape,
        calloutPadding = calloutPadding,
        calloutGap = calloutGap,
        calloutTitleStyle = calloutTitleStyle,
        imageShape = imageShape,
        imageGap = imageGap,
        sourceStyle = sourceStyle,
        sourceColor = sourceColor,
        footnoteTitleStyle = footnoteTitleStyle,
        footnoteStyle = footnoteStyle,
        footnoteBackIcon = footnoteBackIcon,
        referenceStyle = referenceStyle,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is MarkdownStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MarkdownStyle(" +
        "prose=$prose, " +
        "heading5Style=$heading5Style, " +
        "heading6Style=$heading6Style, " +
        "table=$table, " +
        "cellMaxWidth=$cellMaxWidth, " +
        "checkbox=$checkbox, " +
        "callouts=$callouts, " +
        "calloutShape=$calloutShape, " +
        "calloutPadding=$calloutPadding, " +
        "calloutGap=$calloutGap, " +
        "calloutTitleStyle=$calloutTitleStyle, " +
        "imageShape=$imageShape, " +
        "imageGap=$imageGap, " +
        "sourceStyle=$sourceStyle, " +
        "sourceColor=$sourceColor, " +
        "footnoteTitleStyle=$footnoteTitleStyle, " +
        "footnoteStyle=$footnoteStyle, " +
        "footnoteBackIcon=$footnoteBackIcon, " +
        "referenceStyle=$referenceStyle, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        prose,
        heading5Style,
        heading6Style,
        table,
        cellMaxWidth,
        checkbox,
        callouts,
        calloutShape,
        calloutPadding,
        calloutGap,
        calloutTitleStyle,
        imageShape,
        imageGap,
        sourceStyle,
        sourceColor,
        footnoteTitleStyle,
        footnoteStyle,
        footnoteBackIcon,
        referenceStyle,
        label,
    )
}
