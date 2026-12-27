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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.format.FormatWidth
import com.davils.kiro.translation.core.format.MeasureUnit
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.number.CurrencyDisplay
import com.davils.kiro.translation.core.number.CurrencySign
import com.davils.kiro.translation.core.number.CurrencyStyle
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.translation.core.number.internal.CurrencyText
import com.davils.kiro.translation.core.number.internal.Digits
import com.davils.kiro.translation.core.number.internal.NumberPattern
import com.davils.kiro.translation.core.number.internal.NumberSymbols
import com.davils.kiro.translation.core.number.internal.NumberWriter
import com.davils.kiro.translation.core.number.internal.SignedPattern
import com.davils.kiro.translation.core.plural.PluralRules
import com.davils.kore.core.annotation.DavilsInternal

private const val DECIMAL_PATTERN: String = "#,##0.###"

private const val PERCENT_PATTERN: String = "#,##0%"

private const val CURRENCY_PATTERN: String = "¤#,##0.00"

private const val PERCENT_PLACES: Int = 2

private const val CURRENCY_DIGITS: Int = 2

internal class NumberFormatter(
    private val data: LocaleData,
    private val symbols: NumberSymbols,
    private val rules: PluralRules,
) {
    private val writer: NumberWriter = NumberWriter(symbols, decimal = symbols.decimal, group = symbols.group)

    private val amounts: NumberWriter =
        NumberWriter(symbols, decimal = symbols.currencyDecimal, group = symbols.currencyGroup)

    private val counted: Counted = Counted(data)

    private val decimals: SignedPattern = SignedPattern(symbols.pattern("dec") ?: DECIMAL_PATTERN)

    private val percentages: SignedPattern = SignedPattern(symbols.pattern("pct") ?: PERCENT_PATTERN)

    fun visible(number: Decimal, style: NumberStyle): Decimal {
        val fraction = decimals.positive.minimumFraction..decimals.positive.maximumFraction
        return Digits(style = style, fraction = fraction).of(number)
    }

    fun number(number: Decimal, style: NumberStyle): String =
        written(number = visible(number = number, style = style), style = style, pattern = decimals)

    fun percent(ratio: Decimal, style: NumberStyle): String {
        val shown = visiblePercent(ratio = ratio, style = style)
        return written(number = shown, style = style, pattern = percentages)
    }

    fun visiblePercent(ratio: Decimal, style: NumberStyle): Decimal {
        val fraction = percentages.positive.minimumFraction..percentages.positive.maximumFraction
        return Digits(style = style, fraction = fraction).of(ratio.shifted(PERCENT_PLACES))
    }

    fun compact(number: Decimal, width: FormatWidth): String {
        val compact = CompactNumber(symbols = symbols, width = width).of(number)
        val category = rules.categoryOf(number = compact.shown, exponent = compact.exponent)
        val pattern = SignedPattern(compact.patternOf(category) ?: symbols.pattern("dec") ?: DECIMAL_PATTERN)
        return written(number = compact.shown, style = CompactNumber.Style, pattern = pattern)
    }

    fun currency(money: Money, style: CurrencyStyle): String {
        val digits = data.find("cur.${money.currency}.digits")?.toIntOrNull() ?: CURRENCY_DIGITS
        val shown = Digits(style = style.number, fraction = digits..digits).of(money.amount)
        val named = named(shown = shown, currency = money.currency, style = style)
        return named.takeIf { style.display == CurrencyDisplay.Name } ?: priced(shown, money.currency, style)
    }

    private fun priced(shown: Decimal, code: String, style: CurrencyStyle): String {
        val symbol = symbolOf(currency = code, display = style.display)
        val pattern = SignedPattern(currencyPatternOf(sign = style.sign, isHidden = symbol.isEmpty()))
        val chosen = pattern.patternOf(number = shown, sign = style.number.sign)
        val text = amounts.write(number = shown, style = style.number, pattern = chosen)
        if (symbol.isEmpty()) return symbols.affix(chosen.prefix) + text + symbols.affix(chosen.suffix)
        val currency = CurrencyText(symbol)
        val prefix = currency.prefix(symbols.affix(chosen.prefix))
        return prefix + text + currency.suffix(symbols.affix(chosen.suffix))
    }

    fun unit(value: Decimal, unit: MeasureUnit, width: FormatWidth, style: NumberStyle): String {
        val shown = visible(number = value, style = style)
        val text = written(number = shown, style = style, pattern = decimals)
        val category = rules.categoryOf(shown)
        val widths = listOf(width, FormatWidth.Short, FormatWidth.Long)
        val pattern = widths.firstNotNullOfOrNull { found -> counted.find("u.${unit.id}.${found.key}", category) }
        return Placeholders.fill(pattern = pattern ?: "{0} ${unit.id}", value = text)
    }

    fun counted(prefix: String, number: Decimal): String? {
        val pattern = counted.find(prefix = prefix, category = rules.categoryOf(number)) ?: return null
        return Placeholders.fill(pattern = pattern, value = number(number = number, style = NumberStyle.Default))
    }

    private fun named(shown: Decimal, currency: String, style: CurrencyStyle): String {
        val category = rules.categoryOf(shown)
        val name = counted.find("cur.$currency.name", category) ?: data.find("cur.$currency.name") ?: currency
        val pattern = counted.find("p.unit", category) ?: "{0} {1}"
        val text = written(number = shown, style = style.number, pattern = decimals, writer = amounts)
        return Placeholders.fill(pattern = pattern, first = text, second = name)
    }

    private fun symbolOf(currency: String, display: CurrencyDisplay): String = when (display) {
        CurrencyDisplay.Symbol -> data.find("cur.$currency.sym") ?: currency
        CurrencyDisplay.NarrowSymbol -> data.find("cur.$currency.nar") ?: symbolOf(currency, CurrencyDisplay.Symbol)
        CurrencyDisplay.Code, CurrencyDisplay.Name -> currency
        CurrencyDisplay.Hidden -> ""
    }

    private fun currencyPatternOf(sign: CurrencySign, isHidden: Boolean): String {
        val name = when (sign) {
            CurrencySign.Standard -> "cur"
            CurrencySign.Accounting -> "acc"
        }
        val hidden = symbols.pattern("$name.none").takeIf { isHidden }
        return hidden ?: symbols.pattern(name) ?: CURRENCY_PATTERN
    }

    private fun written(
        number: Decimal,
        style: NumberStyle,
        pattern: SignedPattern,
        writer: NumberWriter = this.writer,
    ): String {
        val chosen: NumberPattern = pattern.patternOf(number = number, sign = style.sign)
        val text = writer.write(number = number, style = style, pattern = chosen).takeIf { chosen.hasDigits }
        return symbols.affix(chosen.prefix) + text.orEmpty() + symbols.affix(chosen.suffix)
    }
}
