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

package com.davils.kiro.ui.effects.ticker

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the motion and the texts of a [Ticker].
 *
 * @property gap the space between the symbol, the price, the icon and the change.
 * @property symbolStyle the text style of the symbol.
 * @property symbolColor the color of the symbol.
 * @property priceStyle the text style of the price.
 * @property priceColor the color of the price.
 * @property changeStyle the text style of the change.
 * @property risingColor the color of the icon and the change of a price that rose.
 * @property fallingColor the color of the icon and the change of a price that fell.
 * @property steadyColor the color of the icon and the change of a price that did not move.
 * @property risingIcon the icon of a price that rose.
 * @property fallingIcon the icon of a price that fell.
 * @property steadyIcon the icon of a price that did not move.
 * @property iconSize the size of the icon.
 * @property roll the animation of a digit that rolls to its new value.
 * @property price writes the price.
 * @property change writes the change, a ratio, with its sign.
 * @property description the sentence a screen reader hears, from the symbol, the written price, the written change or
 * `null` without one, and the trend.
 * @since 1.0.0
 */
@Immutable
public class TickerStyle(
    public val gap: Dp,
    public val symbolStyle: TextStyle,
    public val symbolColor: Color,
    public val priceStyle: TextStyle,
    public val priceColor: Color,
    public val changeStyle: TextStyle,
    public val risingColor: Color,
    public val fallingColor: Color,
    public val steadyColor: Color,
    public val risingIcon: IconGraphic,
    public val fallingIcon: IconGraphic,
    public val steadyIcon: IconGraphic,
    public val iconSize: Dp,
    public val roll: AnimationSpec<Float>,
    public val price: (price: Double) -> String,
    public val change: (change: Double) -> String,
    public val description: (symbol: String, price: String, change: String?, trend: TickerTrend) -> String,
) {
    /**
     * Returns a copy of this [TickerStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        symbolStyle: TextStyle = this.symbolStyle,
        symbolColor: Color = this.symbolColor,
        priceStyle: TextStyle = this.priceStyle,
        priceColor: Color = this.priceColor,
        changeStyle: TextStyle = this.changeStyle,
        risingColor: Color = this.risingColor,
        fallingColor: Color = this.fallingColor,
        steadyColor: Color = this.steadyColor,
        risingIcon: IconGraphic = this.risingIcon,
        fallingIcon: IconGraphic = this.fallingIcon,
        steadyIcon: IconGraphic = this.steadyIcon,
        iconSize: Dp = this.iconSize,
        roll: AnimationSpec<Float> = this.roll,
        price: (price: Double) -> String = this.price,
        change: (change: Double) -> String = this.change,
        description: (symbol: String, price: String, change: String?, trend: TickerTrend) -> String = this.description,
    ): TickerStyle = TickerStyle(
        gap = gap,
        symbolStyle = symbolStyle,
        symbolColor = symbolColor,
        priceStyle = priceStyle,
        priceColor = priceColor,
        changeStyle = changeStyle,
        risingColor = risingColor,
        fallingColor = fallingColor,
        steadyColor = steadyColor,
        risingIcon = risingIcon,
        fallingIcon = fallingIcon,
        steadyIcon = steadyIcon,
        iconSize = iconSize,
        roll = roll,
        price = price,
        change = change,
        description = description,
    )

    override fun equals(other: Any?): Boolean = other is TickerStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TickerStyle(" +
        "gap=$gap, " +
        "symbolStyle=$symbolStyle, " +
        "symbolColor=$symbolColor, " +
        "priceStyle=$priceStyle, " +
        "priceColor=$priceColor, " +
        "changeStyle=$changeStyle, " +
        "risingColor=$risingColor, " +
        "fallingColor=$fallingColor, " +
        "steadyColor=$steadyColor, " +
        "risingIcon=$risingIcon, " +
        "fallingIcon=$fallingIcon, " +
        "steadyIcon=$steadyIcon, " +
        "iconSize=$iconSize, " +
        "roll=$roll, " +
        "price=$price, " +
        "change=$change, " +
        "description=$description)"

    private fun values(): List<Any?> = listOf(
        gap,
        symbolStyle,
        symbolColor,
        priceStyle,
        priceColor,
        changeStyle,
        risingColor,
        fallingColor,
        steadyColor,
        risingIcon,
        fallingIcon,
        steadyIcon,
        iconSize,
        roll,
        price,
        change,
        description,
    )
}
