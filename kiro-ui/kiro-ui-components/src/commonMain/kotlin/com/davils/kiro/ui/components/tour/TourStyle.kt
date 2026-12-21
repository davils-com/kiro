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

package com.davils.kiro.ui.components.tour

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the motion and the texts of a [Tour].
 *
 * @property scrim the color laid over the page around the target.
 * @property cutoutPadding the space between the target and the edge of the cut-out.
 * @property cutoutRadius the corner radius of the cut-out.
 * @property cutoutBorder the line around the cut-out.
 * @property cutoutAnimation the animation of the cut-out from one target to the next.
 * @property panel the panel that describes the step.
 * @property width the width of the panel, which grows with the text.
 * @property offset the distance between the cut-out and the panel.
 * @property margin the distance the panel keeps from the edges of the tour.
 * @property gap the space between the text and the footer of the panel.
 * @property textStyle the text style of the panel.
 * @property headerGap the space between the title and the description, and between them and the close button.
 * @property titleStyle the text style of the title.
 * @property descriptionStyle the text style of the description.
 * @property descriptionColor the color of the description.
 * @property progressStyle the text style of the progress.
 * @property progressColor the color of the progress.
 * @property footerGap the space between the progress and the buttons of the footer.
 * @property back the look of the button that shows the step before.
 * @property next the look of the button that shows the next step and ends the tour on the last one.
 * @property close the look of the button that closes the tour.
 * @property closeIcon the icon of the button that closes the tour.
 * @property backLabel the label of the button that shows the step before.
 * @property nextLabel the label of the button that shows the next step.
 * @property finishLabel the label of that button on the last step.
 * @property closeLabel the spoken label of the button that closes the tour.
 * @property progress the text of the progress, from the number of the step and the number of steps.
 * @since 1.0.0
 */
@Immutable
public class TourStyle(
    public val scrim: Color,
    public val cutoutPadding: Dp,
    public val cutoutRadius: Dp,
    public val cutoutBorder: Border,
    public val cutoutAnimation: AnimationSpec<Rect>,
    public val panel: PanelStyle,
    public val width: Dp,
    public val offset: Dp,
    public val margin: Dp,
    public val gap: Dp,
    public val textStyle: TextStyle,
    public val headerGap: Dp,
    public val titleStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val progressStyle: TextStyle,
    public val progressColor: Color,
    public val footerGap: Dp,
    public val back: ButtonStyle,
    public val next: ButtonStyle,
    public val close: ButtonStyle,
    public val closeIcon: IconGraphic,
    public val backLabel: String,
    public val nextLabel: String,
    public val finishLabel: String,
    public val closeLabel: String,
    public val progress: (current: Int, total: Int) -> String,
) {
    /**
     * Returns a copy of this [TourStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        scrim: Color = this.scrim,
        cutoutPadding: Dp = this.cutoutPadding,
        cutoutRadius: Dp = this.cutoutRadius,
        cutoutBorder: Border = this.cutoutBorder,
        cutoutAnimation: AnimationSpec<Rect> = this.cutoutAnimation,
        panel: PanelStyle = this.panel,
        width: Dp = this.width,
        offset: Dp = this.offset,
        margin: Dp = this.margin,
        gap: Dp = this.gap,
        textStyle: TextStyle = this.textStyle,
        headerGap: Dp = this.headerGap,
        titleStyle: TextStyle = this.titleStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        progressStyle: TextStyle = this.progressStyle,
        progressColor: Color = this.progressColor,
        footerGap: Dp = this.footerGap,
        back: ButtonStyle = this.back,
        next: ButtonStyle = this.next,
        close: ButtonStyle = this.close,
        closeIcon: IconGraphic = this.closeIcon,
        backLabel: String = this.backLabel,
        nextLabel: String = this.nextLabel,
        finishLabel: String = this.finishLabel,
        closeLabel: String = this.closeLabel,
        progress: (current: Int, total: Int) -> String = this.progress,
    ): TourStyle = TourStyle(
        scrim = scrim,
        cutoutPadding = cutoutPadding,
        cutoutRadius = cutoutRadius,
        cutoutBorder = cutoutBorder,
        cutoutAnimation = cutoutAnimation,
        panel = panel,
        width = width,
        offset = offset,
        margin = margin,
        gap = gap,
        textStyle = textStyle,
        headerGap = headerGap,
        titleStyle = titleStyle,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        progressStyle = progressStyle,
        progressColor = progressColor,
        footerGap = footerGap,
        back = back,
        next = next,
        close = close,
        closeIcon = closeIcon,
        backLabel = backLabel,
        nextLabel = nextLabel,
        finishLabel = finishLabel,
        closeLabel = closeLabel,
        progress = progress,
    )

    override fun equals(other: Any?): Boolean = other is TourStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TourStyle(" +
        "scrim=$scrim, " +
        "cutoutPadding=$cutoutPadding, " +
        "cutoutRadius=$cutoutRadius, " +
        "cutoutBorder=$cutoutBorder, " +
        "cutoutAnimation=$cutoutAnimation, " +
        "panel=$panel, " +
        "width=$width, " +
        "offset=$offset, " +
        "margin=$margin, " +
        "gap=$gap, " +
        "textStyle=$textStyle, " +
        "headerGap=$headerGap, " +
        "titleStyle=$titleStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "progressStyle=$progressStyle, " +
        "progressColor=$progressColor, " +
        "footerGap=$footerGap, " +
        "back=$back, " +
        "next=$next, " +
        "close=$close, " +
        "closeIcon=$closeIcon, " +
        "backLabel=$backLabel, " +
        "nextLabel=$nextLabel, " +
        "finishLabel=$finishLabel, " +
        "closeLabel=$closeLabel, " +
        "progress=$progress)"

    private fun values(): List<Any?> = listOf(
        scrim,
        cutoutPadding,
        cutoutRadius,
        cutoutBorder,
        cutoutAnimation,
        panel,
        width,
        offset,
        margin,
        gap,
        textStyle,
        headerGap,
        titleStyle,
        descriptionStyle,
        descriptionColor,
        progressStyle,
        progressColor,
        footerGap,
        back,
        next,
        close,
        closeIcon,
        backLabel,
        nextLabel,
        finishLabel,
        closeLabel,
        progress,
    )
}
