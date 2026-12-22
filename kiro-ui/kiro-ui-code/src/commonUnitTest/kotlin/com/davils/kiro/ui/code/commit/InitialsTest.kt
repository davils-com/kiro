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

package com.davils.kiro.ui.code.commit

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class InitialsTest : FunSpec({
    test("keep a character of two code units whole") {
        initialsOf(name = "\uD83D\uDE00 Ada") shouldBe "\uD83D\uDE00A"
    }

    test("takes the first letters of the first two words in capitals") {
        initialsOf("Nils Jäkel") shouldBe "NJ"
        initialsOf("ada lovelace king") shouldBe "AL"
    }

    test("splits a name at spaces, hyphens, underscores and dots") {
        initialsOf("build-bot") shouldBe "BB"
        initialsOf("release_manager") shouldBe "RM"
        initialsOf("j.doe") shouldBe "JD"
    }

    test("gives one letter for one word and nothing for no name") {
        initialsOf("Renovate") shouldBe "R"
        initialsOf("  ") shouldBe ""
    }
})
