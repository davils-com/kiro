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

package com.davils.kiro.ui.components.autocomplete

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val BERLIN: String = "Berlin"
private const val BERN: String = "Bern"
private const val BREMEN: String = "Bremen"
private const val HAMBURG: String = "Hamburg"

private val cities: List<String> = listOf(BERLIN, BERN, BREMEN, HAMBURG, BERN)

class SuggestionListTest : FunSpec({
    test("offers what contains the typed text, whatever its case, and each suggestion once") {
        val list = SuggestionList(suggestions = cities, filter = AutocompleteFilter.Contains)

        list.matching("ER") shouldContainExactly listOf(BERLIN, BERN)
        list.matching(" bur ") shouldContainExactly listOf(HAMBURG)
        list.matching("") shouldContainExactly listOf(BERLIN, BERN, BREMEN, HAMBURG)
        list.matching("x").shouldBeEmpty()
    }

    test("offers what starts with the typed text when the filter says so") {
        val list = SuggestionList(suggestions = cities, filter = AutocompleteFilter.StartsWith)

        list.matching("b") shouldContainExactly listOf(BERLIN, BERN, BREMEN)
        list.matching("urg").shouldBeEmpty()
        AutocompleteFilter.StartsWith.matches(query = "ham", suggestion = HAMBURG) shouldBe true
        AutocompleteFilter.Contains.matches(query = "urg", suggestion = HAMBURG) shouldBe true
    }

    test("offers nothing once the text is the only suggestion that is left") {
        val list = SuggestionList(suggestions = cities, filter = AutocompleteFilter.Contains)

        list.matching(HAMBURG).shouldBeEmpty()
        list.matching("hamburg") shouldContainExactly listOf(HAMBURG)
        list.matching(BERN).shouldBeEmpty()
        list.matching("Ber") shouldContainExactly listOf(BERLIN, BERN)
    }

    test("asks a filter of the caller") {
        val list = SuggestionList(suggestions = cities) { query, suggestion -> suggestion.endsWith(query) }

        list.matching("n") shouldContainExactly listOf(BERLIN, BERN, BREMEN)
    }
})
