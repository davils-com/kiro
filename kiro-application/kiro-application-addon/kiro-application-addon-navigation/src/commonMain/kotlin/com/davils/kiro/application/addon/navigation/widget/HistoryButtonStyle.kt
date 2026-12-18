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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a [BackButton] and a [ForwardButton].
 *
 * @property button the style of the button.
 * @property backIcon the icon of a back button, and of a forward button in a right-to-left layout.
 * @property forwardIcon the icon of a forward button, and of a back button in a right-to-left layout.
 * @since 1.0.0
 */
@Immutable
public class HistoryButtonStyle(
    public val button: ButtonStyle,
    public val backIcon: IconGraphic,
    public val forwardIcon: IconGraphic,
) {
    /**
     * Returns a copy of this [HistoryButtonStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        button: ButtonStyle = this.button,
        backIcon: IconGraphic = this.backIcon,
        forwardIcon: IconGraphic = this.forwardIcon,
    ): HistoryButtonStyle = HistoryButtonStyle(
        button = button,
        backIcon = backIcon,
        forwardIcon = forwardIcon,
    )

    override fun equals(other: Any?): Boolean = other is HistoryButtonStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HistoryButtonStyle(" +
        "button=$button, " +
        "backIcon=$backIcon, " +
        "forwardIcon=$forwardIcon)"

    private fun values(): List<Any?> = listOf(
        button,
        backIcon,
        forwardIcon,
    )
}
