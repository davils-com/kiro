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

import com.davils.kreate.assurance.Severity
import java.time.Duration

plugins {
    id("kiro.assurance")
}

val vendoredSuite: String = "src/messageformat/resources/com/davils/kiro/translation/messageformat"

kreate {
    assurance {
        failOn = Severity.HIGH

        standards {
            enabled = true
            reviewEvery = Duration.ofDays(365)

            inventory {
                includes.set(setOf("src/**"))
                excludes.set(setOf("src/messageformat/**", "src/main/resources/**"))
            }

            document("IANA Language Subtag Registry") {
                note = "The subtags every language tag is checked against; updateLanguageData takes a new edition over."
                url = "https://www.iana.org/assignments/language-subtag-registry/language-subtag-registry"
            }
            github("unicode-org/cldr-json") {
                note = "The locale data of numbers, currencies, units, dates, lists, plurals and the names of languages."
                tags = """^\d+\.\d+\.\d+$"""
            }
            rfc(5646) {
                note = "The language tags of BCP 47: their syntax, canonical form and extensions."
            }
            rfc(4647) {
                note = "The lookup that finds a language for the wishes of a system or a browser."
            }
            rfc(6067) {
                note = "The extension u of language tags."
            }
            document("UTS 35") {
                note = "Plural rules, number and date patterns, language matching and MessageFormat 2 of LDML 48.2."
                url = "https://www.unicode.org/reports/tr35/"
            }
            suite("messageformat2") {
                note = "The official cases of MessageFormat 2, which the compiler reads and the generated code answers."
                github = "unicode-org/message-format-wg"
                commit = "7f142fb4f1f5ea6ab1eb34ce2b87e918ca9fd331"
                vendored = vendoredSuite
            }
        }
    }
}
