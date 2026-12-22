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

package com.davils.kiro.ui.components.hovercard

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.overlay.Placement
import kotlin.time.Duration

/**
 * The look and timing of a [HoverCard].
 *
 * @property panel the panel of the card: its colors, shape, ring, shadow and padding.
 * @property width the width of the card.
 * @property placement where the card sits relative to its trigger unless the caller says otherwise.
 * @property textStyle the text style of the content of the card.
 * @property openDelay how long the pointer has to hover before the card appears.
 * @property closeDelay how long the card stays after the pointer has left the trigger and the card.
 * @since 1.0.0
 */
@Immutable
public class HoverCardStyle(
    public val panel: PanelStyle,
    public val width: Dp,
    public val placement: Placement,
    public val textStyle: TextStyle,
    public val openDelay: Duration,
    public val closeDelay: Duration,
) {
    /**
     * Returns a copy of this [HoverCardStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        panel: PanelStyle = this.panel,
        width: Dp = this.width,
        placement: Placement = this.placement,
        textStyle: TextStyle = this.textStyle,
        openDelay: Duration = this.openDelay,
        closeDelay: Duration = this.closeDelay,
    ): HoverCardStyle = HoverCardStyle(
        panel = panel,
        width = width,
        placement = placement,
        textStyle = textStyle,
        openDelay = openDelay,
        closeDelay = closeDelay,
    )

    override fun equals(other: Any?): Boolean = other is HoverCardStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HoverCardStyle(" +
        "panel=$panel, " +
        "width=$width, " +
        "placement=$placement, " +
        "textStyle=$textStyle, " +
        "openDelay=$openDelay, " +
        "closeDelay=$closeDelay)"

    private fun values(): List<Any?> = listOf(
        panel,
        width,
        placement,
        textStyle,
        openDelay,
        closeDelay,
    )
}
