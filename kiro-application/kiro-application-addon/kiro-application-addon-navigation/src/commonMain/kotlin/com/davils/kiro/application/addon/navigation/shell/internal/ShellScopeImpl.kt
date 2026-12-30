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

package com.davils.kiro.application.addon.navigation.shell.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.outlet.internal.Questioned
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.internal.isAskedHere

internal class ShellScopeImpl(
    override val window: WindowHandle,
    private val menus: (MenuKey) -> MenuTree?,
    private val leaveDialog: @Composable (LeaveRequest?, LeaveConfirmation) -> Unit,
) : ShellScope {
    override val pages: PageRouter get() = window.pages

    override fun menu(key: MenuKey): MenuTree? = menus(key)

    @Composable
    override fun Outlet(modifier: Modifier, isFocusMoved: Boolean) {
        Outlet(pages = pages, modifier = modifier, isFocusMoved = isFocusMoved, leaveDialog = leaveDialog)
    }

    @Composable
    override fun LeaveQuestions(content: @Composable () -> Unit) {
        Questioned(
            confirmation = pages.confirmation,
            leaveDialog = leaveDialog,
            isAskedHere = window::isAskedHere,
            content = content,
        )
    }

    override fun toString(): String = "ShellScope(${window.kind.id})"
}
