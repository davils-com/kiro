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

package com.davils.kiro.translation.core.format

import com.davils.kiro.translation.core.format.internal.DateFormatter
import com.davils.kiro.translation.core.format.internal.Isolation
import com.davils.kiro.translation.core.format.internal.ListFormatter
import com.davils.kiro.translation.core.format.internal.NumberFormatter
import com.davils.kiro.translation.core.format.internal.OffsetFormatter
import com.davils.kiro.translation.core.format.internal.RelativeFormatter
import com.davils.kiro.translation.core.format.internal.TimeFormatter
import com.davils.kiro.translation.core.format.internal.Weekdays
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.locale.TextDirection
import com.davils.kiro.translation.core.number.CurrencyStyle
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.translation.core.number.internal.NumberSymbols
import com.davils.kiro.translation.core.plural.PluralCategory
import com.davils.kiro.translation.core.plural.PluralRules
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.UtcOffset

/**
 * Writes numbers, money, dates, times and lists as a language does, with the data of CLDR, the same on every platform.
 *
 * Immutable and thread-safe.
 *
 * @property language the language.
 * @property region the region whose formats are used, such as `DE` for English texts with German dates, or `null` for
 *   the one of the language. A region the language has no data for changes nothing.
 * @property isDraftAllowed whether messages may show a translation that was not reviewed.
 * @since 1.0.0
 */
public class Formats(
    public val language: Language,
    public val region: String? = null,
    public val isDraftAllowed: Boolean = false,
) {
    private val data: LocaleData = language.dataOf(region)

    private val symbols: NumberSymbols by lazy { NumberSymbols(data = data, requested = null) }

    private val numbers: NumberFormatter by lazy { NumberFormatter(data, symbols, language.cardinals) }

    private val times: TimeFormatter by lazy { TimeFormatter(data = data, symbols = symbols) }

    private val dates: DateFormatter by lazy { DateFormatter(data = data, symbols = symbols) }

    private val isolation: Isolation = Isolation(language.direction)

    /**
     * The direction the language is written in.
     *
     * @since 1.0.0
     */
    public val direction: TextDirection get() = language.direction

    /**
     * The first day of a week in the region.
     *
     * @since 1.0.0
     */
    public val firstDayOfWeek: DayOfWeek get() = Weekdays.firstOf(data)

    /**
     * Writes a number.
     *
     * @param number the number.
     * @param style how it is shown.
     * @return the text, such as `1.234,5`.
     * @since 1.0.0
     */
    public fun number(number: Decimal, style: NumberStyle = NumberStyle.Default): String =
        numbers.number(number = number, style = style)

    /**
     * Writes a whole number.
     *
     * @param number the number.
     * @param style how it is shown.
     * @return the text, such as `1.234`.
     * @since 1.0.0
     */
    public fun number(number: Long, style: NumberStyle = NumberStyle.Default): String =
        numbers.number(number = Decimal.of(number), style = style)

    /**
     * Writes a ratio in percent.
     *
     * @param ratio the ratio, so `0.5` is shown as `50 %`.
     * @param style how it is shown; without digits after the point unless it names some.
     * @return the text.
     * @since 1.0.0
     */
    public fun percent(ratio: Decimal, style: NumberStyle = NumberStyle.Default): String =
        numbers.percent(ratio = ratio, style = style)

    /**
     * Writes a large number in short, such as `1,2 Mio.`.
     *
     * @param number the number.
     * @param width [FormatWidth.Long] for words; the others for abbreviations.
     * @return the text.
     * @since 1.0.0
     */
    public fun compact(number: Decimal, width: FormatWidth = FormatWidth.Short): String =
        numbers.compact(number = number, width = width)

    /**
     * Writes an amount of money.
     *
     * @param money the amount and its currency.
     * @param style how it is shown.
     * @return the text, such as `12,50 €`.
     * @since 1.0.0
     */
    public fun currency(money: Money, style: CurrencyStyle = CurrencyStyle.Default): String =
        numbers.currency(money = money, style = style)

    /**
     * Writes a measured value with its unit.
     *
     * @param value the value.
     * @param unit the unit.
     * @param width how much room the unit takes.
     * @param style how the number is shown.
     * @return the text, such as `5 km`.
     * @since 1.0.0
     */
    public fun unit(
        value: Decimal,
        unit: MeasureUnit,
        width: FormatWidth = FormatWidth.Short,
        style: NumberStyle = NumberStyle.Default,
    ): String = numbers.unit(value = value, unit = unit, width = width, style = style)

    /**
     * Writes a date of the Gregorian calendar.
     *
     * A year before the first one is written in every language as [LocalDate.year] counts it, with the minus sign and
     * the digits of the language: the year 0 is the first one before the era, and -5 is five years earlier.
     *
     * @param date the date.
     * @param style how it is shown.
     * @return the text, such as `31.12.2026`.
     * @since 1.0.0
     */
    public fun date(date: LocalDate, style: DateStyle = DateStyle()): String = dates.date(date = date, style = style)

    /**
     * Returns the name of a weekday as it stands alone, such as above a column: the longest form of which no name of
     * the week is longer than [length], or the narrow one when none is that short.
     *
     * @param day the weekday.
     * @param length how many characters a name may have.
     * @return the name, such as `Monday`, `Mon`, `Mo` or `M`.
     * @since 1.0.0
     */
    public fun weekday(day: DayOfWeek, length: Int = Int.MAX_VALUE): String = dates.weekday(day = day, length = length)

    /**
     * Writes a time.
     *
     * @param time the time.
     * @param style how it is shown.
     * @return the text, such as `18:30`.
     * @since 1.0.0
     */
    public fun time(time: LocalTime, style: TimeStyle = TimeStyle()): String = times.time(time = time, style = style)

    /**
     * Writes a date with a time.
     *
     * @param dateTime the date and the time.
     * @param dateStyle how the date is shown.
     * @param timeStyle how the time is shown.
     * @return the text, such as `31.12.2026, 18:30`.
     * @since 1.0.0
     */
    public fun dateTime(
        dateTime: LocalDateTime,
        dateStyle: DateStyle = DateStyle(),
        timeStyle: TimeStyle = TimeStyle(),
    ): String {
        val date = dates.date(date = dateTime.date, style = dateStyle)
        val time = times.time(time = dateTime.time, style = timeStyle)
        return dates.joined(date = date, time = time, length = dateStyle.length)
    }

    /**
     * Writes the offset of a time zone.
     *
     * @param offset the offset from UTC.
     * @return the text, such as `GMT+1`.
     * @since 1.0.0
     */
    public fun offset(offset: UtcOffset): String = OffsetFormatter(data = data, symbols = symbols).offset(offset)

    /**
     * Writes a time relative to now.
     *
     * @param amount how many units from now, negative in the past.
     * @param unit the unit.
     * @param style how it is written.
     * @return the text, such as `gestern` or `in 3 Tagen`.
     * @since 1.0.0
     */
    public fun relative(amount: Long, unit: RelativeUnit, style: RelativeStyle = RelativeStyle()): String {
        val formatter = RelativeFormatter(data = data, numbers = numbers)
        return formatter.relative(amount = amount, unit = unit, style = style)
    }

    /**
     * Writes a list.
     *
     * @param items the items, at most [com.davils.kiro.translation.core.Limits.MAX_LIST_ITEMS].
     * @param style how it is written.
     * @return the text, such as `A, B und C`, empty without an item.
     * @throws IllegalArgumentException if there are too many items.
     * @since 1.0.0
     */
    public fun list(items: List<String>, style: ListStyle = ListStyle()): String =
        ListFormatter(data = data, language = language.tag.language).list(items = items, style = style)

    /**
     * Writes the name of a language.
     *
     * @param named the language to name.
     * @return its name in [language], such as `Englisch`, or its name in itself when [language] has none for it.
     * @since 1.0.0
     */
    public fun languageName(named: Language): String = data.find("name.${named.tag}") ?: named.nativeName

    /**
     * Returns the plural category of a number as [number] shows it.
     *
     * @param number the number.
     * @param style how it is shown.
     * @param rules the rules of the language of the message, which may be a fallback of [language].
     * @return the category.
     * @since 1.0.0
     */
    @DavilsInternal
    public fun category(number: Decimal, style: NumberStyle, rules: PluralRules): PluralCategory =
        rules.categoryOf(numbers.visible(number = number, style = style))

    /**
     * Returns the plural category of a ratio as [percent] shows it.
     *
     * @param ratio the ratio.
     * @param style how it is shown.
     * @param rules the rules of the language of the message.
     * @return the category.
     * @since 1.0.0
     */
    @DavilsInternal
    public fun percentCategory(ratio: Decimal, style: NumberStyle, rules: PluralRules): PluralCategory =
        rules.categoryOf(numbers.visiblePercent(ratio = ratio, style = style))

    /**
     * Returns a value so that its direction does not change the text around it.
     *
     * @param value the value.
     * @return the value, enclosed in isolates where its direction may differ from the one of the language.
     * @since 1.0.0
     */
    @DavilsInternal
    public fun isolated(value: String): String = isolation.isolated(value)

    override fun equals(other: Any?): Boolean = other is Formats && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "Formats(language=$language, region=${region ?: "null"}, isDraftAllowed=$isDraftAllowed)"

    private fun values(): List<Any?> = listOf(language, region, isDraftAllowed)
}
