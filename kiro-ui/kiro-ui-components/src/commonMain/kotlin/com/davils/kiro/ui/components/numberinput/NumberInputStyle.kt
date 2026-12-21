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

package com.davils.kiro.ui.components.numberinput

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.inputgroup.InputGroupStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the texts and the number format of a [NumberInput].
 *
 * @property group the look of the field, which is an input group.
 * @property button the look of the buttons that lower and raise the number.
 * @property decrementIcon the icon of the button that lowers the number.
 * @property incrementIcon the icon of the button that raises the number.
 * @property decrementLabel the spoken label of the button that lowers the number.
 * @property incrementLabel the spoken label of the button that raises the number.
 * @property largeSteps how many steps Page Up and Page Down change the number by.
 * @property format writes a number as the text of the field.
 * @property parse reads the text of the field as a number, or `null` if it is none.
 * @since 1.0.0
 */
@Immutable
public class NumberInputStyle(
    public val group: InputGroupStyle,
    public val button: ButtonStyle,
    public val decrementIcon: IconGraphic,
    public val incrementIcon: IconGraphic,
    public val decrementLabel: String,
    public val incrementLabel: String,
    public val largeSteps: Int,
    public val format: (value: Double) -> String,
    public val parse: (text: String) -> Double?,
) {
    /**
     * Returns a copy of this [NumberInputStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        group: InputGroupStyle = this.group,
        button: ButtonStyle = this.button,
        decrementIcon: IconGraphic = this.decrementIcon,
        incrementIcon: IconGraphic = this.incrementIcon,
        decrementLabel: String = this.decrementLabel,
        incrementLabel: String = this.incrementLabel,
        largeSteps: Int = this.largeSteps,
        format: (value: Double) -> String = this.format,
        parse: (text: String) -> Double? = this.parse,
    ): NumberInputStyle = NumberInputStyle(
        group = group,
        button = button,
        decrementIcon = decrementIcon,
        incrementIcon = incrementIcon,
        decrementLabel = decrementLabel,
        incrementLabel = incrementLabel,
        largeSteps = largeSteps,
        format = format,
        parse = parse,
    )

    override fun equals(other: Any?): Boolean = other is NumberInputStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NumberInputStyle(" +
        "group=$group, " +
        "button=$button, " +
        "decrementIcon=$decrementIcon, " +
        "incrementIcon=$incrementIcon, " +
        "decrementLabel=$decrementLabel, " +
        "incrementLabel=$incrementLabel, " +
        "largeSteps=$largeSteps, " +
        "format=$format, " +
        "parse=$parse)"

    private fun values(): List<Any?> = listOf(
        group,
        button,
        decrementIcon,
        incrementIcon,
        decrementLabel,
        incrementLabel,
        largeSteps,
        format,
        parse,
    )
}
