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

package com.davils.kiro.ui.code.environment

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val SECRET: String = "sk-live-4f9a1c"
private const val PORT: String = "PORT"
private const val NAME: String = "API_KEY"

class EnvironmentVariableTest : FunSpec({
    test("a variable never writes its value into its text") {
        val variable = EnvironmentVariable(name = NAME, value = SECRET, isRequired = true)

        variable.toString() shouldBe "EnvironmentVariable(name=API_KEY, isSet=true, isRequired=true)"
        variable.toString() shouldNotContain SECRET
        EnvironmentVariable(name = PORT).toString() shouldBe
            "EnvironmentVariable(name=PORT, isSet=false, isRequired=false)"
    }

    test("the visibility shows one value, every value, and keeps names only") {
        val visibility = EnvironmentVisibility()

        visibility.isShown(NAME) shouldBe false
        visibility.toggle(NAME)
        visibility.isShown(NAME) shouldBe true
        visibility.isShown(PORT) shouldBe false
        visibility.toggle(NAME)
        visibility.shown shouldBe emptySet()
        visibility.isAllShown = true
        visibility.isShown(PORT) shouldBe true
        visibility.toString() shouldBe "EnvironmentVisibility(isAllShown=true, shown=0)"
        EnvironmentVisibility(isAllInitiallyShown = true).isAllShown shouldBe true
    }
})
