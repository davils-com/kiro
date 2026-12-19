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

package com.davils.kiro.translation.core.plural

import com.davils.kiro.translation.core.fixture.Comparison
import com.davils.kiro.translation.core.number.Decimal
import com.ibm.icu.number.Precision
import com.ibm.icu.text.PluralRules.PluralType
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigDecimal
import com.ibm.icu.number.NumberFormatter as IcuNumbers
import com.ibm.icu.text.PluralRules as IcuRules

private val WHOLE: List<String> = (0..210).map(Int::toString) + listOf("1000", "1001", "1000000", "2000000", "1000001")

private val FRACTIONS: List<String> = (0..25).map { tenth -> "${tenth / 10}.${tenth % 10}" } +
    listOf(
        "1.00",
        "1.10",
        "0.05",
    )

class PluralSamplesTest : FunSpec({
    test("every language counts and orders as ICU does") {
        val types = mapOf(PluralType.CARDINAL to WHOLE + FRACTIONS, PluralType.ORDINAL to WHOLE)
        Comparison.differing { formats, locale ->
            types.entries.flatMap { (type, numbers) ->
                val rules =
                    formats.language.cardinals.takeIf { type == PluralType.CARDINAL } ?: formats.language.ordinals
                val icu = IcuRules.forLocale(locale, type)
                numbers.map { number ->
                    val exact = BigDecimal(number)
                    val formatted = IcuNumbers.withLocale(locale).precision(Precision.fixedFraction(exact.scale()))
                    rules.categoryOf(Decimal.of(number)).id to icu.select(formatted.format(exact))
                }
            }
        } shouldBe emptySet()
    }
})
