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

import androidx.compose.runtime.SideEffect
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceActions
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceArea
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import java.util.concurrent.atomic.AtomicReference

internal class ActionProbe {
    private val runner: AtomicReference<ShortcutRunner?> = AtomicReference()

    val shell: Shell = Shell {
        WorkspaceArea(
            sidebar = {
                val found = rememberShortcutRunner()
                SideEffect { runner.set(found) }
                menu(Side)?.let { tree -> MenuSidebar(tree) }
            },
        )
    }

    fun able(): List<ShortcutAction> = WorkspaceActions.ALL.filter { action -> runner.get()?.canRun(action) == true }
}
