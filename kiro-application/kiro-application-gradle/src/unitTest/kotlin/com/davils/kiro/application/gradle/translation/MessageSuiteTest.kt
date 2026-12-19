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
import com.davils.kiro.application.gradle.fixture.SuiteCase
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val FEWEST: Int = 90

private val FILES: List<String> = listOf(
    "syntax",
    "fallback",
    "pattern-selection",
    "functions/currency",
    "functions/date",
    "functions/datetime",
    "functions/integer",
    "functions/number",
    "functions/offset",
    "functions/percent",
    "functions/string",
    "functions/time",
)

private fun yamlOf(text: String): String {
    val escaped = text.map { character ->
        val isPlain = character in ' '..'~' && character !in "\"\\"
        character.toString().takeIf { isPlain } ?: "\\u%04X".format(character.code)
    }
    return escaped.joinToString(separator = "", prefix = "\"", postfix = "\"")
}

private fun kotlinOf(text: String): String = yamlOf(text).replace(oldValue = "$", newValue = "\\$")

private fun mainOf(cases: List<SuiteCase>): String {
    val checks = cases.mapIndexed { index, case ->
        val arguments = case.arguments.joinToString(prefix = "(", postfix = ")").takeIf { case.arguments.isNotEmpty() }
        "    compare(${kotlinOf(case.source)}, SuiteTexts.case$index${arguments.orEmpty()}, ${kotlinOf(case.expected)})"
    }
    return """
        |package com.acme.shop
        |
        |import com.davils.kiro.translation.core.message.Message
        |import com.davils.kiro.translation.core.number.Decimal
        |
        |private fun compare(source: String, message: Message, expected: String) {
        |    val text = message.text(ShopLanguages.source)
        |    if (text != expected) println("WRONG " + source + " -> " + text + " instead of " + expected)
        |}
        |
        |fun main() {
        |${checks.joinToString("\n")}
        |    println("COMPARED ${cases.size}")
        |}
    """.trimMargin()
}

class MessageSuiteTest : FunSpec({
    test("the generated code shows what the official suite of MessageFormat 2 expects") {
        val cases = FILES.flatMap(SuiteCase::load)
        val consumer = Consumer.create()
        val texts = cases.mapIndexed { index, case -> "case$index: ${yamlOf(case.source)}" }
        consumer.write(path = "build.gradle", content = Shop.build("suite"))
        consumer.write(path = "src/main/translations/suite/en.yaml", content = texts.joinToString("\n"))
        consumer.write(path = "src/main/kotlin/com/acme/shop/Main.kt", content = mainOf(cases))

        val shown = consumer.build("start").output

        cases.size shouldBeGreaterThan FEWEST
        shown shouldNotContain "WRONG"
        shown shouldContain "COMPARED ${cases.size}"
    }
})
