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

package com.davils.kiro.gradle.language

import com.davils.kiro.gradle.lucide.fixture.archiveOf
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File

private const val NUMBERS: String = """{"main": {"de": {"numbers": {"defaultNumberingSystem": "latn"}}}}"""

private const val TERRITORIES: String =
    """{"main": {"de": {"localeDisplayNames": {"territories": {"AT": "Österreich"}}}}}"""

private val files: Map<String, String> = mapOf(
    "LICENSE" to "UNICODE LICENSE V3",
    "cldr-numbers-full/main/de/numbers.json" to NUMBERS,
    "cldr-localenames-full/main/de/territories.json" to TERRITORIES,
    "cldr-core/supplemental/plurals.json" to """{"supplemental": {"plurals": {"one": {"_value": "i = 1"}}}}""",
)

private fun fileOf(bytes: ByteArray): File {
    val file = File.createTempFile("cldr", ".zip")
    file.deleteOnExit()
    file.writeBytes(bytes)
    return file
}

class CldrArchiveTest : FunSpec({
    test("finds the locales, their data and their names") {
        CldrArchive(fileOf(archiveOf(files))).use { cldr ->
            cldr.locales shouldBe listOf("de")
            cldr.license shouldBe "UNICODE LICENSE V3"
            val numbers = cldr.main(packageName = "numbers", locale = "de", file = "numbers")
            numbers.at("numbers").text("defaultNumberingSystem") shouldBe "latn"
            cldr.names(locale = "de", file = "territories").text("AT") shouldBe "Österreich"
            cldr.names(locale = "de", file = "scripts").size shouldBe 0
            cldr.supplemental("plurals").at("plurals").text("one") shouldBe "i = 1"
        }
    }

    test("refuses an archive that lacks what Kiro reads") {
        CldrArchive(fileOf(archiveOf(files))).use { cldr ->
            val missing = shouldThrow<IllegalArgumentException> { cldr.supplemental("weekData") }
            missing.message shouldContain "weekData.json"
            val numbers = cldr.main(packageName = "numbers", locale = "de", file = "numbers")
            shouldThrow<IllegalArgumentException> { numbers.at("currencies") }
        }
    }
})
