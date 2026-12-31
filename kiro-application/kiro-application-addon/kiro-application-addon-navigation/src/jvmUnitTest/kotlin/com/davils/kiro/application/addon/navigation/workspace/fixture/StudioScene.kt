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

package com.davils.kiro.application.addon.navigation.workspace.fixture

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Bench
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.docking.layout.DockLayout

internal val WorkspaceView.pages: PageRouter? get() = (state.value as? WorkspaceViewState.Open)?.pages

@OptIn(ExperimentalTestApi::class)
internal class StudioScene(private val bench: Bench, private val ui: ComposeUiTest) {
    val workspace: Workspace = checkNotNull(bench.window.workspace)

    val layout: DockLayout
        get() {
            val state = workspace.state.value
            return state.layout
        }

    val groups: List<List<String>> get() = layout.groups.map { group -> group.views }

    val parts: List<WindowHandle>
        get() {
            val windows = bench.router.windows.windows
            return windows.value.filter { window -> window.part != null }
        }

    fun tab(title: String): SemanticsNodeInteraction = ui.onNode(tab and hasText(title))

    fun within(part: Int?, text: String): SemanticsNodeInteraction =
        ui.onNode(hasText(text) and hasAnyAncestor(hasTestTag(tagOf(part))))

    fun icon(title: String): SemanticsNodeInteraction = ui.onNode(button and hasContentDescription(title))

    fun open(entry: String, page: String) {
        ui.onNodeWithText(entry).performClick()
        ui.waitFor(page)
        ui.waitForIdle()
    }

    fun press(id: Long) {
        ui.onNodeWithTag("$PRESS $id").performClick()
        ui.waitForIdle()
    }

    fun keys(key: Key, held: List<Key>) {
        ui.onNode(isFocused()).performKeyInput {
            held.forEach { found -> keyDown(found) }
            pressKey(key)
            held.forEach { found -> keyUp(found) }
        }
        ui.waitForIdle()
    }

    fun chord(key: Key) {
        ui.onNode(isFocused()).performKeyInput {
            withKeyDown(PrimaryKey) { pressKey(Key.K) }
            pressKey(key)
        }
        ui.waitForIdle()
    }

    fun until(condition: () -> Boolean) {
        ui.waitUntil(timeoutMillis = WAIT) { condition() }
        ui.waitForIdle()
    }

    fun change(change: (DockLayout) -> DockLayout) {
        ui.runOnIdle { check(workspace.change(change)) }
        ui.waitForIdle()
    }

    private companion object {
        val tab: SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        val button: SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun studioTest(
    kind: WindowKind<NoController> = studioKind(),
    more: NavigationBuilder.() -> Unit = {},
    isBesideHeld: Boolean = false,
    shell: Shell = StudioShell,
    test: suspend ComposeUiTest.(StudioScene, Bench) -> Unit,
) {
    benchUiTest(navigation = studio(kind = kind, more = more), kind = kind) { bench ->
        setContent {
            Themed {
                val info = LocalWindowInfo.current
                val held = HeldKeys(info).takeIf { isBesideHeld } ?: info
                CompositionLocalProvider(LocalWindowInfo provides held) {
                    StudioWindows(router = bench.router, shell = shell)
                }
            }
        }
        waitForIdle()
        test(StudioScene(bench = bench, ui = this), bench)
    }
}
