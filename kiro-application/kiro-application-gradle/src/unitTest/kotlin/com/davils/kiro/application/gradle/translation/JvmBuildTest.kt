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

package com.davils.kiro.application.gradle.translation

import com.davils.kiro.application.gradle.fixture.Consumer
import com.davils.kiro.application.gradle.fixture.Shop
import com.davils.kiro.application.gradle.fixture.outcomeOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.gradle.testkit.runner.TaskOutcome

private const val GENERATE: String = ":kiroTranslationsGenerate"

private const val REVIEW: String = "kiroTranslationsReview"

private const val START: String = "start"

private const val CONFIGURATION_CACHE: String = "--configuration-cache"

private const val BUILD_CACHE: String = "--build-cache"

private const val MAIN: String = """
package com.acme.shop

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.translation.core.tag.LanguageTag
import kotlinx.datetime.LocalDateTime

fun main() {
    val price = Money(Decimal.of("1234.5"), "EUR")
    val due = LocalDateTime.parse("2026-12-31T18:30")
    val host = ShopTexts.InvitedHost.Female
    ShopLanguages.all.forEach { language ->
        println(language.toString() + ": " + ShopTexts.cart.title.text(language) + " in " + language.nativeName)
        listOf(0L, 1L, 1234L).forEach { count -> println(ShopTexts.cart.items(count).text(language)) }
        println(ShopTexts.cart.total(price).text(language))
        listOf(1L, 2L, 5L).forEach { count -> println(ShopTexts.invited(host, count, "Ada").text(language)) }
        println(ShopTexts.due(due, 1).text(language))
    }
    println(ShopTexts.due(due, 3).text(Formats(ShopLanguages.source, region = "DE")))
    println(ShopLanguages.negotiate(listOf("fr", "gsw-CH").map(LanguageTag::of)))
}
"""

private val SHOWN: List<String> = listOf(
    "en: Cart",
    "Your cart is empty",
    "1 item",
    "1,234 items",
    "Total: €1,234.50",
    "Ada came to her party",
    "Ada and 1 other came to her party",
    "Ada and 4 others came to her party",
    "Due December 31, 2026 at 6:30\u202FPM, tomorrow",
    "de: Warenkorb in Deutsch",
    "Dein Warenkorb ist leer",
    "1.234 Artikel",
    "Summe: 1.234,50\u00A0€",
    "Fällig am 31. Dezember 2026 um 18:30, morgen",
    "bar: Einkaufswagerl in Boarisch",
    "Due 31 December 2026 at 18:30, in 3 days",
    "\nde\n",
)

class JvmBuildTest : FunSpec({
    test("a JVM project shows its messages in every language, after they were reviewed") {
        val consumer = Consumer.create(isInProcess = false)
        consumer.write(path = "build.gradle", content = Shop.build("jvm"))
        consumer.write(path = "src/main/kotlin/com/acme/shop/Main.kt", content = MAIN)
        Shop.write(consumer = consumer, folder = "src/main/translations")

        consumer.fail("check").output shouldContain "run kiroTranslationsReview"
        consumer.build(REVIEW).outcomeOf(":$REVIEW") shouldBe TaskOutcome.SUCCESS
        val lines = consumer.build(START, CONFIGURATION_CACHE).output.lineSequence()
        val shown = lines.joinToString(separator = "\n")

        SHOWN.forEach { text -> shown shouldContain text }
        consumer.build(START, CONFIGURATION_CACHE).outcomeOf(GENERATE) shouldBe TaskOutcome.UP_TO_DATE
        val moved = consumer.copy()
        val _ = moved.build("clean", BUILD_CACHE)
        consumer.build("clean", START, BUILD_CACHE).outcomeOf(GENERATE) shouldBe TaskOutcome.SUCCESS
        moved.build(START, BUILD_CACHE).outcomeOf(GENERATE) shouldBe TaskOutcome.FROM_CACHE
    }
})
