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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.bench.Bench
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text

internal const val STAGE_PAGE: String = "page"

internal val Bar: MenuKey = MenuKey("bar")

internal val Save: ShortcutAction = shortcutAction("save", title = "save") {
    binding(shortcut("S", KeyModifier.Primary))
}

internal val BarWindow: WindowKind<NoController> = windowKind(id = "barred") {
    start(Home)
    menus(Primary, Bar)
}

internal fun shellOf(log: MutableList<String>): Shell = Shell {
    ShortcutHandler(Save) { log += Save.id }
    Button(onClick = {}, modifier = Modifier.testTag(STAGE_PAGE)) { Text(STAGE_PAGE) }
}

@OptIn(ExperimentalTestApi::class)
internal class BarStage(
    private val test: ComposeUiTest,
    val bench: Bench,
    val log: MutableList<String>,
    private val shell: Shell = shellOf(log),
) : ComposeUiTest by test {
    val desk: Desk = Desk(bench.router)

    fun show(width: Dp = 900.dp, isShown: (WindowHandle) -> Boolean = { _ -> true }) {
        setContent {
            desk.Show {
                Column(Modifier.size(width = width, height = 300.dp)) {
                    Windows(
                        router = router,
                        shell = this@BarStage.shell,
                        platform = DesktopPlatform.Linux,
                        state = { window -> stateOf(window) },
                        menuBar = WindowMenuBar(key = Bar, isShown = isShown),
                    )
                }
            }
        }
        waitFor(STAGE_PAGE)
        onNodeWithTag(STAGE_PAGE).requestFocus()
        waitForIdle()
    }

    fun logged(vararg entries: String) {
        waitUntil(timeoutMillis = WAIT) { log == entries.toList() }
    }
}
