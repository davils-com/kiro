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

package com.davils.kiro.ui.core.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors of one status, such as a critical one.
 *
 * @property solid the color of a filled surface that shows the status, such as a button or a dot.
 * @property onSolid the color of text and icons on [solid].
 * @property soft the color of a quiet surface that shows the status, such as an alert.
 * @property content the color of text and icons that show the status on a neutral or a [soft] surface.
 * @property stroke the color of the border of a [soft] surface.
 * @since 1.0.0
 */
@Immutable
public class StatusColor(
    public val solid: Color,
    public val onSolid: Color,
    public val soft: Color,
    public val content: Color,
    public val stroke: Color,
) {
    /**
     * Returns a copy of this [StatusColor] with the given values replaced and every other value kept.
     *
     * @param solid the new value of [solid].
     * @param onSolid the new value of [onSolid].
     * @param soft the new value of [soft].
     * @param content the new value of [content].
     * @param stroke the new value of [stroke].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        solid: Color = this.solid,
        onSolid: Color = this.onSolid,
        soft: Color = this.soft,
        content: Color = this.content,
        stroke: Color = this.stroke,
    ): StatusColor = StatusColor(
        solid = solid,
        onSolid = onSolid,
        soft = soft,
        content = content,
        stroke = stroke,
    )

    override fun equals(other: Any?): Boolean = other is StatusColor && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StatusColor(" +
        "solid=$solid, " +
        "onSolid=$onSolid, " +
        "soft=$soft, " +
        "content=$content, " +
        "stroke=$stroke)"

    private fun values(): List<Any?> = listOf(
        solid,
        onSolid,
        soft,
        content,
        stroke,
    )
}
