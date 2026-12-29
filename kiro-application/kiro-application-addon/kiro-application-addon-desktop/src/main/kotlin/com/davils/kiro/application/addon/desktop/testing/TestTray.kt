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

package com.davils.kiro.application.addon.desktop.testing

import com.davils.kiro.application.addon.desktop.internal.ContainedMenu
import com.davils.kiro.application.addon.desktop.internal.Containment
import com.davils.kiro.application.addon.desktop.internal.TrayMenuScopeImpl
import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.addon.desktop.tray.TrayMenuScope
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kiro.ui.components.menubar.native.nativeEntriesOf
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.annotation.DavilsInternal

/**
 * The menu of a tray in a test, without a tray of the operating system: it reads the entries and chooses one as the
 * user does.
 *
 * ```
 * val tray = TestTray(session) { quit("Quit") }
 * tray.labels shouldBe listOf("Quit")
 * tray.choose("Quit") shouldBe true
 * ```
 *
 * The menu is described again each time it is read. What an entry throws reaches the test.
 *
 * @param session the application the entries act on.
 * @param formats the language and the formats of the application.
 * @param entries the entries of other addons.
 * @param menu declares the entries, as in the description of a tray.
 * @since 1.0.0
 */
public class TestTray(
    private val session: DesktopSession,
    private val formats: Formats = Theme.light().formats,
    private val entries: List<TrayEntry> = emptyList(),
    private val menu: TrayMenuScope.() -> Unit = {},
) {
    private val content: List<NativeMenuEntry>
        get() = nativeEntriesOf {
            val containment = Containment { _, action -> action() }
            val scope = TrayMenuScopeImpl(
                menu = ContainedMenu(scope = this, calls = containment),
                session = session,
                isDark = false,
                formats = formats,
                entries = entries,
                calls = containment,
            )
            scope.describe(menu)
        }

    /**
     * The texts of the entries in their order: that of an entry in a submenu follows the text of the submenu and a `/`,
     * and a separator is `-`.
     *
     * @since 1.0.0
     */
    public val labels: List<String> get() = labelsOf(content)

    /**
     * Chooses an entry.
     *
     * @param path the text of the entry, after those of the submenus it lies in.
     * @return whether there is such an entry that can be chosen.
     * @since 1.0.0
     */
    public fun choose(vararg path: String): Boolean {
        val found = path.dropLast(1).fold(content) { level, label -> level.submenu(label) }
        val action = found.firstNotNullOfOrNull { entry -> entry.actionOf(path.last()) } ?: return false
        action()
        return true
    }

    override fun toString(): String = "TestTray(labels=$labels)"
}

private fun labelsOf(entries: List<NativeMenuEntry>): List<String> = entries.flatMap { entry ->
    when (entry) {
        is NativeMenuEntry.Item -> listOf(entry.label)
        is NativeMenuEntry.Checkbox -> listOf(entry.label)
        is NativeMenuEntry.Radio -> listOf(entry.label)
        is NativeMenuEntry.Menu -> labelsOf(entry.entries).map { label -> "${entry.label}/$label" }
        NativeMenuEntry.Separator -> listOf("-")
    }
}

private fun List<NativeMenuEntry>.submenu(label: String): List<NativeMenuEntry> {
    val menus = filterIsInstance<NativeMenuEntry.Menu>()
    return menus.firstOrNull { menu -> menu.label == label && menu.isEnabled }?.entries.orEmpty()
}

private fun NativeMenuEntry.actionOf(label: String): (() -> Unit)? = when (this) {
    is NativeMenuEntry.Item -> onClick.takeIf { this.label == label && isEnabled }
    is NativeMenuEntry.Checkbox -> toggle().takeIf { this.label == label && isEnabled }
    is NativeMenuEntry.Radio -> onSelect.takeIf { this.label == label && isEnabled }
    is NativeMenuEntry.Menu -> null
    NativeMenuEntry.Separator -> null
}

private fun NativeMenuEntry.Checkbox.toggle(): () -> Unit = { onCheckedChange(!isChecked) }
