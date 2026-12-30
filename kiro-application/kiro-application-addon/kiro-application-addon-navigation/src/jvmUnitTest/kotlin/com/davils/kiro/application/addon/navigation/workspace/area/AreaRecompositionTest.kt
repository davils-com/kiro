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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.workspace.fixture.studio
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioKind
import com.davils.kiro.ui.components.docking.style.dockAreaStyle
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ROUNDS: Int = 3
private const val PAGE: String = "Server page 1"

@Composable
private fun ShellScope.Area(label: String, isOdd: Boolean) {
    WorkspaceArea(
        modifier = Modifier,
        style = dockAreaStyle(),
        isFocusMoved = isOdd,
        icon = { view -> view.tool?.icon.takeIf { isOdd } },
        icons = IconResolver.Lucide.takeIf { isOdd } ?: IconResolver.None,
        badge = { _ -> label },
        sidebar = { Text("Side of $label") },
        placeholder = { _, _ -> Text(label) },
    )
}

@OptIn(ExperimentalTestApi::class)
class AreaRecompositionTest : FunSpec({
    context("an area") {
        test("follows every argument and keeps its pages") {
            val round = mutableIntStateOf(0)
            val kind = studioKind()
            val shell = Shell { Area(label = "Round ${round.intValue}", isOdd = round.intValue % 2 == 1) }
            benchUiTest(navigation = studio(kind), kind = kind) { bench ->
                val workspace = checkNotNull(bench.window.workspace)
                setContent { Themed { WindowContent(router = bench.router, window = bench.window, shell = shell) } }
                val _ = bench.real { workspace.open(ServerRoute(id = 1)) }
                waitFor(PAGE)
                repeat(ROUNDS) { _ ->
                    round.intValue += 1
                    waitForIdle()
                    onNodeWithText("Round ${round.intValue}").assertExists()
                    onNodeWithText("Side of Round ${round.intValue}").assertExists()
                    onNodeWithText(PAGE).assertExists()
                }
            }
            round.intValue shouldBe ROUNDS
        }
    }
})
