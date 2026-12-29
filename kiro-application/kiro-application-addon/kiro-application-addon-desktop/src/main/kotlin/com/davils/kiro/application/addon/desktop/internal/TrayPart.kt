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

package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ApplicationScope
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.desktop.tray.TrayConfiguration
import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.addon.navigation.ui.ApplicationPart
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.window.tray.Tray

internal class TrayPart(
    private val tray: TrayConfiguration,
    private val name: String,
    private val contributions: Extensions<TrayEntry>,
    private val presence: TrayPresence,
) : ApplicationPart {
    @Composable
    override fun ApplicationScope.Content(session: DesktopSession) {
        val icon = tray.icon?.invoke() ?: return
        val calls = remember(session) { Calls(session.application) }
        val extensions by contributions.values.collectAsState()
        val entries = extensions.map { extension -> extension.value }
        val isDark = Theme.current.isDark
        val formats = LocalFormats.current
        val isShown = presence.bubbles.state.isShown
        DisposableEffect(presence) { onDispose { presence.disappeared() } }
        SideEffect { isShown?.let(presence::follow) }
        Tray(
            icon = icon,
            tooltip = tray.tooltip ?: name,
            menu = {
                val scope = TrayMenuScopeImpl(
                    menu = ContainedMenu(scope = this, calls = calls),
                    session = session,
                    isDark = isDark,
                    formats = formats,
                    entries = entries,
                    calls = calls,
                )
                scope.describe(tray.menu)
            },
            state = presence.bubbles.state,
            onAction = { calls.contained(name = "tray-action") { tray.action(session) } },
            onUnsupported = {
                calls.withoutTray()
                calls.contained(name = "tray-unsupported") { tray.unsupported(session) }
            },
        )
    }
}
