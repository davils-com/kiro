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

package com.davils.kiro.ui.code.sandboxrun

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.sandbox.SandboxStatus

private const val RUN: String = "Run"
private const val STOP: String = "Stop"

@OptIn(ExperimentalTestApi::class)
internal class Runner(initial: SandboxStatus) {
    val presses = mutableListOf<String>()

    var status: SandboxStatus by mutableStateOf(initial)

    fun showIn(test: ComposeUiTest, isAnswering: Boolean = true) {
        test.setContent {
            Themed {
                SandboxRun(
                    status = status,
                    lines = emptyList(),
                    onRun = { answer(press = RUN, next = SandboxStatus.Running.takeIf { isAnswering }) },
                    onStop = { answer(press = STOP, next = SandboxStatus.Completed.takeIf { isAnswering }) },
                )
            }
        }
    }

    private fun answer(press: String, next: SandboxStatus?) {
        presses += press
        status = next ?: status
    }
}
