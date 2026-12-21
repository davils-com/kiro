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

package com.davils.kiro.ui.components.hint

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val TEXT: String = "Speichern"

class HintTextTest : FunSpec({
    val german = HintText(formatsOf("de"))

    test("says the text and the keys of the shortcut in the language") {
        german.of(text = TEXT, keys = listOf("Strg", "S")) shouldBe "Speichern, Tastenkürzel Strg S"
        HintText(formatsOf("en")).of(text = "Save", keys = listOf("F2")) shouldBe "Save, shortcut F2"
    }

    test("says the text alone without a shortcut") {
        german.of(text = TEXT, keys = emptyList()) shouldBe TEXT
    }

    test("equals a text of the same language") {
        german shouldBe HintText(formatsOf("de"))
        german.hashCode() shouldBe HintText(formatsOf("de")).hashCode()
        german shouldNotBe HintText(formatsOf("en"))
    }
})
