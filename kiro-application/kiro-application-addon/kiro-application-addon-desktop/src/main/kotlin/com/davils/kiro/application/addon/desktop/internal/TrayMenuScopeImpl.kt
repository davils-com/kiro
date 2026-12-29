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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.addon.desktop.tray.TrayMenuScope
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kiro.ui.components.menubar.native.nativeEntriesOf
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kore.core.annotation.DavilsInternal

internal class TrayMenuScopeImpl(
    private val menu: MenuScope,
    override val session: DesktopSession,
    override val isDark: Boolean,
    override val formats: Formats,
    private val entries: List<TrayEntry>,
    private val calls: Containment,
) : TrayMenuScope, MenuScope by menu {
    private var isContributed: Boolean = false

    override fun show(label: String) {
        item(label = label, onClick = session::show)
    }

    override fun show(label: Message) {
        show(label.text())
    }

    override fun quit(label: Message) {
        quit(label.text())
    }

    override fun quit(label: String) {
        item(label = label, onClick = session::quit)
    }

    override fun group(label: String, icon: IconGraphic?, minimum: Int, content: TrayMenuScope.() -> Unit) {
        val found = nativeEntriesOf { within(this).content() }
        val count = found.count { entry -> entry !is NativeMenuEntry.Separator }
        if (count < minimum) return content()
        sub(label = label, icon = icon) { within(this).content() }
    }

    override fun contributions() {
        if (isContributed) return
        isContributed = true
        entries.forEach { entry -> calls.contained(name = MENU) { with(entry) { describe() } } }
    }

    fun describe(menu: TrayMenuScope.() -> Unit) {
        calls.contained(name = MENU) { menu() }
        if (isContributed) return
        separator()
        contributions()
    }

    private fun within(scope: MenuScope): TrayMenuScope = TrayMenuScopeImpl(
        menu = scope,
        session = session,
        isDark = isDark,
        formats = formats,
        entries = emptyList(),
        calls = calls,
    )

    private companion object {
        const val MENU: String = "tray-menu"
    }
}
