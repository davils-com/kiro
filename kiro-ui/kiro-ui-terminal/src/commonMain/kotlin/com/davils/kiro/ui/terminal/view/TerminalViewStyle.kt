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

package com.davils.kiro.ui.terminal.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.scrollarea.ScrollAreaStyle
import com.davils.kiro.ui.core.color.TerminalColors

/**
 * The look of a [TerminalView].
 *
 * @property colors the colors of the terminal, its cursor and what is selected.
 * @property match the colors of what a search found.
 * @property currentMatch the colors of the place a search stands at.
 * @property badges the colors of the signs beside the lines.
 * @property text the font and its size. The width of a zero is the width of a cell, so the font has to give every
 *   letter the same one.
 * @property lineHeight the height of a line as a part of the height of the font.
 * @property hasLigatures whether the font may join signs, such as `->` to an arrow.
 * @property cursorWidth how thick a cursor is that is no block.
 * @property padding the space around the lines.
 * @property scroll the look of the scroll bar.
 * @throws IllegalArgumentException if [lineHeight] is not between a half and three.
 * @since 1.0.0
 */
@Immutable
public class TerminalViewStyle(
    public val colors: TerminalColors,
    public val match: TerminalMarkColors,
    public val currentMatch: TerminalMarkColors,
    public val badges: TerminalBadgeColors,
    public val text: TextStyle,
    public val lineHeight: Float,
    public val hasLigatures: Boolean,
    public val cursorWidth: Dp,
    public val padding: Dp,
    public val scroll: ScrollAreaStyle,
) {
    init {
        require(lineHeight in LINE_HEIGHTS) { "A line is between a half and three times as high as its font" }
    }

    /**
     * Returns a copy of this [TerminalViewStyle] with the given values replaced and every other value kept.
     *
     * @param colors the new value of [colors].
     * @param match the new value of [match].
     * @param currentMatch the new value of [currentMatch].
     * @param badges the new value of [badges].
     * @param text the new value of [text].
     * @param lineHeight the new value of [lineHeight].
     * @param hasLigatures the new value of [hasLigatures].
     * @param cursorWidth the new value of [cursorWidth].
     * @param padding the new value of [padding].
     * @param scroll the new value of [scroll].
     * @return the copy.
     * @throws IllegalArgumentException if [lineHeight] is not between a half and three.
     * @since 1.0.0
     */
    public fun copy(
        colors: TerminalColors = this.colors,
        match: TerminalMarkColors = this.match,
        currentMatch: TerminalMarkColors = this.currentMatch,
        badges: TerminalBadgeColors = this.badges,
        text: TextStyle = this.text,
        lineHeight: Float = this.lineHeight,
        hasLigatures: Boolean = this.hasLigatures,
        cursorWidth: Dp = this.cursorWidth,
        padding: Dp = this.padding,
        scroll: ScrollAreaStyle = this.scroll,
    ): TerminalViewStyle = TerminalViewStyle(
        colors = colors,
        match = match,
        currentMatch = currentMatch,
        badges = badges,
        text = text,
        lineHeight = lineHeight,
        hasLigatures = hasLigatures,
        cursorWidth = cursorWidth,
        padding = padding,
        scroll = scroll,
    )

    override fun equals(other: Any?): Boolean = other is TerminalViewStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TerminalViewStyle(" +
        "colors=$colors, " +
        "match=$match, " +
        "currentMatch=$currentMatch, " +
        "badges=$badges, " +
        "text=$text, " +
        "lineHeight=$lineHeight, " +
        "hasLigatures=$hasLigatures, " +
        "cursorWidth=$cursorWidth, " +
        "padding=$padding, " +
        "scroll=$scroll)"

    private fun values(): List<Any> = listOf(
        colors,
        match,
        currentMatch,
        badges,
        text,
        lineHeight,
        hasLigatures,
        cursorWidth,
        padding,
        scroll,
    )

    private companion object {
        val LINE_HEIGHTS: ClosedFloatingPointRange<Float> = 0.5f..3f
    }
}
