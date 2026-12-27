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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.centerOf
import com.davils.kiro.ui.code.fixture.clickAt
import com.davils.kiro.ui.code.fixture.doubleClickAt
import com.davils.kiro.ui.code.fixture.rest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NAME: String = "API_KEY"

@OptIn(ExperimentalTestApi::class)
class EnvironmentVariablesPressTest : FunSpec({
    test("a double click does what the button said when it was pressed") {
        val visibility = EnvironmentVisibility()
        val variables = listOf(EnvironmentVariable(name = NAME, value = "value"))
        runComposeUiTest {
            setContent { Themed { EnvironmentVariables(variables = variables, visibility = visibility) } }

            val button = centerOf(onNodeWithContentDescription("Show value of $NAME"))
            doubleClickAt(button)
            visibility.isShown(NAME) shouldBe true
            rest()
            doubleClickAt(button)
            visibility.isShown(NAME) shouldBe false
            rest()
            clickAt(button)
        }

        visibility.isShown(NAME) shouldBe true
    }
})
