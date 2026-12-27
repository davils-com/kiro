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

package com.davils.kiro.ui.code.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.code.sandboxrun.SandboxRun
import com.davils.kiro.ui.code.stacktrace.StackTrace
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainAll

private const val ROOM: Int = 5_000
private const val PIECES: Int = 3

private val long: String = "a".repeat(ROOM * PIECES)
private val outputs: Map<String, @Composable () -> Unit> = mapOf(
    "a message of a console" to { SandboxRun(status = SandboxStatus.Completed, lines = listOf(ConsoleLine(long))) },
    "the message of an error" to { StackTrace(type = "Error", message = long, frames = emptyList()) },
)

@OptIn(ExperimentalTestApi::class)
class LongOutputTest : FunSpec({
    outputs.forEach { [name, output] ->
        test("$name is laid out piece by piece") {
            runComposeUiTest {
                setContent { Themed { output() } }

                val laidOut = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
                val nodes = onAllNodes(matcher = laidOut, useUnmergedTree = true).fetchSemanticsNodes()
                val texts = nodes.flatMap { node -> node.config[SemanticsProperties.Text] }
                texts.map { text -> text.text } shouldContainAll List(PIECES) { "a".repeat(ROOM) }
                texts.none { text -> text.length > ROOM }.shouldBeTrue()
            }
        }
    }
})
