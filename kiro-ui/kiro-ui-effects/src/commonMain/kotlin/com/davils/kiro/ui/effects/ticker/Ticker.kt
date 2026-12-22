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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.TrendingDown
import com.davils.kiro.ui.icons.lucide.TrendingUp

private const val TABULAR: String = "tnum"

/**
 * The quote of an instrument as a market shows it: its symbol, its price and how far the price moved, in the color and
 * with the icon of its direction. The digits of the price and of the change roll to their new values when they change.
 *
 * The price and the change are written in the language of the theme. A screen reader hears one sentence, such as
 * "KIRO: 128.40, up +1.25%", and is not told about every change. The digits jump when the theme asks for reduced
 * motion.
 *
 * @param symbol the symbol of the instrument, such as `KIRO`.
 * @param price the current price.
 * @param modifier the modifier of the ticker.
 * @param change how far the price moved as a ratio, `0.0125` for 1.25 %, or `null` to show the price alone.
 * @param style the look, the motion and the texts of the ticker.
 * @since 1.0.0
 */
@Composable
public fun Ticker(
    symbol: String,
    price: Double,
    modifier: Modifier = Modifier,
    change: Double? = null,
    style: TickerStyle = tickerStyle(),
) {
    val trend = change?.let(::trendOf)
    val priceText = style.price(price)
    val changeText = change?.let(style.change)
    val spoken = style.description(symbol, priceText, changeText, trend ?: TickerTrend.Steady)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = symbol, style = style.symbolStyle, color = style.symbolColor)
        RollingText(text = priceText, look = style.priceStyle.copy(color = style.priceColor), roll = style.roll)
        if (trend != null && changeText != null) TickerChange(text = changeText, trend = trend, style = style)
    }
}

@Composable
private fun TickerChange(text: String, trend: TickerTrend, style: TickerStyle) {
    val color = colorOf(trend = trend, style = style)
    Icon(
        icon = iconOf(trend = trend, style = style),
        contentDescription = null,
        style = IconStyle(size = style.iconSize, color = color),
    )
    RollingText(text = text, look = style.changeStyle.copy(color = color), roll = style.roll)
}

private fun colorOf(trend: TickerTrend, style: TickerStyle): Color = when (trend) {
    TickerTrend.Rising -> style.risingColor
    TickerTrend.Falling -> style.fallingColor
    TickerTrend.Steady -> style.steadyColor
}

private fun iconOf(trend: TickerTrend, style: TickerStyle): IconGraphic = when (trend) {
    TickerTrend.Rising -> style.risingIcon
    TickerTrend.Falling -> style.fallingIcon
    TickerTrend.Steady -> style.steadyIcon
}

internal fun defaultTickerStyle(theme: Theme): TickerStyle {
    val texts = TickerTexts(theme.formats)
    val scale = theme.typography.scale
    val colors = theme.colors
    val numbers = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium).copy(fontFeatureSettings = TABULAR)
    return TickerStyle(
        gap = theme.sizes.sm.gap,
        symbolStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.SemiBold),
        symbolColor = colors.content.strong,
        priceStyle = numbers,
        priceColor = colors.content.default,
        changeStyle = numbers,
        risingColor = colors.status.success.content,
        fallingColor = colors.status.critical.content,
        steadyColor = colors.content.subtle,
        risingIcon = Lucide.TrendingUp,
        fallingIcon = Lucide.TrendingDown,
        steadyIcon = Lucide.Minus,
        iconSize = theme.sizes.sm.icon,
        roll = theme.motion.tweenOf(duration = theme.motion.durations.long, easing = theme.motion.easings.emphasized),
        price = texts::priceOf,
        change = texts::changeOf,
        description = texts::spoken,
    )
}
