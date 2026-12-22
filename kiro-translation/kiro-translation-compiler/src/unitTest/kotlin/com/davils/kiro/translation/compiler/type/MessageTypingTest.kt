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

package com.davils.kiro.translation.compiler.type

import com.davils.kiro.translation.compiler.fixture.codes
import com.davils.kiro.translation.compiler.fixture.compiled
import com.davils.kiro.translation.compiler.fixture.file
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val TEXT: String = "v: String"

private const val WHOLE: String = "v: Long"

private const val NUMBER: String = "v: Decimal"

private const val MOMENT: String = "v: LocalDateTime"

private val TYPES: Map<String, String> = mapOf(
    "{\$v}" to TEXT,
    "{\$v :string}" to TEXT,
    "{\$v :integer}" to WHOLE,
    "{\$v :offset add=1}" to WHOLE,
    "{\$v :number}" to NUMBER,
    "{\$v :integer} {\$v :number}" to NUMBER,
    "{\$v :percent}" to NUMBER,
    "{\$v :currency}" to "v: Money",
    "{\$v :currency currency=EUR}" to NUMBER,
    "{\$v :unit unit=kilometer}" to NUMBER,
    "{\$v :date}" to "v: LocalDate",
    "{\$v :time}" to "v: LocalTime",
    "{\$v :datetime}" to MOMENT,
    "{\$v :date} {\$v :time}" to MOMENT,
    "{\$v :kiro:list}" to "v: List<String>",
    "{\$v :kiro:relative unit=day}" to WHOLE,
    "{\$user-name}" to "userName: String",
    "{\$class}" to "`class`: String",
)

private val CODE: Map<String, String> = mapOf(
    "{\$v}" to "formats.isolated(value0)",
    "{\$v :number minimumFractionDigits=2 useGrouping=never signDisplay=exceptZero}" to
        "formats.number(value0, NumberStyle(minimumFractionDigits = 2, grouping = Grouping.Never, " +
        "sign = SignDisplay.ExceptZero))",
    "{\$v :number roundingMode=halfEven roundingIncrement=5 maximumFractionDigits=2 " +
        "trailingZeroDisplay=stripIfInteger}" to
        "formats.number(value0, NumberStyle(maximumFractionDigits = 2, trailingZeros = TrailingZeros.StripIfInteger, " +
        "rounding = RoundingMode.HalfEven, increment = 5))",
    "{\$v :integer}{\$v :unit unit=day unitDisplay=long}" to
        "formats.unit(value0, MeasureUnit.Day, FormatWidth.Long, NumberStyle.Default)",
    "{\$v :currency currencyDisplay=never currencySign=accounting fractionDigits=0}" to
        "formats.currency(value0, CurrencyStyle(display = CurrencyDisplay.Hidden, sign = CurrencySign.Accounting, " +
        "number = NumberStyle(minimumFractionDigits = 0, maximumFractionDigits = 0)))",
    "{\$v :currency currency=EUR}" to "formats.currency(Money(value0, \"EUR\"), CurrencyStyle())",
    "{\$v :date fields=year-month-day-weekday length=long}" to
        "formats.date(value0, DateStyle(fields = DateFields.YearMonthDayWeekday, length = DateLength.Long))",
    "{\$v :date fields=day-weekday}" to "DateStyle(fields = DateFields.DayWeekday)",
    "{\$v :time precision=second hour12=true}" to
        "formats.time(value0, TimeStyle(precision = TimePrecision.Second, hours = HourCycle.TwelveHours))",
    "{\$v :datetime dateLength=short timePrecision=hour}" to
        "formats.dateTime(value0, DateStyle(length = DateLength.Short), TimeStyle(precision = TimePrecision.Hour))",
    "{\$v :kiro:list type=or width=short}" to
        "formats.list(value0.map { item -> formats.isolated(item) }, ListStyle(ListKind.Or, FormatWidth.Short))",
    "{\$v :kiro:relative unit=day numeric=always width=narrow}" to
        "formats.relative(value0, RelativeUnit.Day, RelativeStyle(RelativeNumeric.Always, FormatWidth.Narrow))",
    "{|2026-12-31| :date}" to "formats.date(LocalDate.parse(\"2026-12-31\"), DateStyle())",
    "{|2026-12-31T18:30:00| :datetime}" to "formats.dateTime(LocalDateTime.parse(\"2026-12-31T18:30:00\")",
    "{5 :integer} {1.5 :number}" to
        """formats.number(5L, NumberStyle.Integer) + " " + formats.number(Decimal.of("1.5")""",
    "{007 :integer} {-9223372036854775808 :integer}" to
        """formats.number(7L, NumberStyle.Integer) + " " + formats.number(Long.MIN_VALUE, NumberStyle.Integer)""",
    ".local \$w = {5 :number minimumFractionDigits=2} {{{\$w :offset add=1}}}" to
        "formats.number((5L + 1L), NumberStyle.Integer)",
    "{0.5 :percent}" to "formats.percent(Decimal.of(\"0.5\"), NumberStyle.Default)",
)

private const val OPERAND: String = "message.operand"

private const val VALUE: String = "message.option-value"

private const val GERMAN: String = "ShopCatalogDe"

private const val LIMIT: String = "file.limit"

private val REFUSED: Map<String, String> = mapOf(
    "{\$v :nothing}" to "message.function",
    "{\$v :number digits=2}" to "message.option",
    "{\$v :number minimumFractionDigits=a}" to VALUE,
    "{\$v :number minimumFractionDigits=\$w}" to VALUE,
    "{\$v :number minimumFractionDigits=4 maximumFractionDigits=2}" to VALUE,
    "{\$v :number minimumSignificantDigits=4 maximumSignificantDigits=2}" to VALUE,
    "{\$v :number maximumSignificantDigits=0}" to VALUE,
    "{\$v :number minimumIntegerDigits=+1}" to VALUE,
    ".local \$w = {\$v :number minimumFractionDigits=4} {{{\$w :number maximumFractionDigits=2}}}" to VALUE,
    "{\$v :unit}" to VALUE,
    "{\$v :unit unit=parsec}" to VALUE,
    "{\$v :currency currency=euro}" to VALUE,
    "{\$v :kiro:select values=one}" to VALUE,
    "{\$v :kiro:select values=|a b|}" to OPERAND,
    "{:number}" to OPERAND,
    "{a :number}" to OPERAND,
    "{|2026-02-31| :date}" to OPERAND,
    "{|31.12.2026| :date}" to OPERAND,
    "{\$v :date} {\$v :integer}" to OPERAND,
    "{\$v :number} {\$v :offset add=1}" to OPERAND,
    ".input {\$v :date} .match \$v * {{a}}" to OPERAND,
    ".local \$w = {\$v :date} {{{\$w :offset add=1}}}" to OPERAND,
    ".input {\$v :string} .input {\$v :string} {{a}}" to "message.duplicate-declaration",
    "{\$größe}" to "key.invalid",
    "{\$a-b} {\$aB}" to "key.collision",
)

private fun yaml(message: String): String = "text: '$message'"

class MessageTypingTest : FunSpec({
    test("the functions of a message give its variables their types") {
        TYPES.forEach { (message, parameter) ->
            val compiled = compiled(yaml(message))
            compiled.file("ShopTexts") shouldContain "fun text($parameter): Message"
        }
    }

    test("the options of a function become the style of its format") {
        CODE.forEach { (message, code) ->
            val compiled = compiled(yaml(message))
            compiled.file("ShopCatalogEn") shouldContain code
        }
    }

    test("what a function does not know or cannot show is refused") {
        REFUSED.forEach { (message, code) ->
            val found = compiled(yaml(message)).codes()
            found.toSet() shouldBe setOf(code)
        }
    }

    test("a translation shows a variable as the source does, or in another way its type allows") {
        val source = yaml("Due {\$day :date length=long}, {\$at :datetime}")
        val german = yaml("Fällig {\$day}, {\$at :time}")
        val compiled = compiled(english = source, "de" to german)
        compiled.codes() shouldBe emptyList()
        compiled.file(GERMAN) shouldContain "formats.date(value0, DateStyle(length = DateLength.Long))"
        compiled.file(GERMAN) shouldContain "formats.time(value1.time, TimeStyle())"
    }

    test("a translation has the variables of the source, each with its type") {
        val source = yaml("{\$name} has {\$count :integer}")
        val wrong = mapOf(
            "{\$name}" to "placeholder.missing",
            "{\$name} {\$count} {\$other}" to "placeholder.unknown",
            "{\$name} {\$count :date}" to "placeholder.type",
        )
        wrong.forEach { (message, code) ->
            val found = compiled(english = source, "de" to yaml(message)).codes()
            found.toSet() shouldBe setOf(code)
        }
    }

    test("a message has a bounded number of variables and selectors") {
        val many = (1..17).joinToString(" ") { index -> "{\$v$index}" }
        compiled(yaml(many)).codes() shouldBe listOf(LIMIT)
        val selectors = (1..5).joinToString(" ") { index -> "\$v$index" }
        val inputs = (1..5).joinToString(" ") { index -> ".input {\$v$index :string}" }
        val match = "$inputs .match $selectors * * * * * {{a}}"
        compiled(yaml(match)).codes() shouldBe listOf(LIMIT)
    }
})
