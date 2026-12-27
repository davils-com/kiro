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

package com.davils.kiro.ui.ai.suggestion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.clickAt
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "Check the disks"
private const val SECOND: String = "Clear the disks"

@OptIn(ExperimentalTestApi::class)
class SuggestionPressTest : FunSpec({
    test("a press hands no text back that took the place of another one before the release") {
        val chosen = mutableListOf<String>()
        runComposeUiTest {
            var text by mutableStateOf(FIRST)
            setContent { Themed { Suggestion(suggestion = text, onClick = { value -> chosen += value }) } }

            pressAt(centerOf(onNodeWithText(FIRST)))
            text = SECOND
            release()
            chosen shouldBe emptyList()
            clickAt(centerOf(onNodeWithText(SECOND)))
        }

        chosen shouldBe listOf(SECOND)
    }
})
