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

package com.davils.kiro.application.addon.shortcut

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.shortcut.internal.ShortcutSession
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.shortcuts"

/**
 * The keyboard shortcuts of an application, configured by [ShortcutsBuilder] and installed with
 * `install(Shortcuts) { … }`; its id is `com.davils.kiro.shortcuts`. Its instance is the [Keymap].
 *
 * An action has a stable id, default bindings and, when it applies only in a part of a window, a context. The
 * bindings can be changed while the application runs: through [Keymap.rebind], or in the text of the user and the
 * policy of an administrator with `shortcuts()` in the block of the configuration.
 *
 * **Conflicts are never silent and never left to chance.** Two descriptions with the same keys refuse the start. When
 * a changed binding takes the keys of another action, the one with more weight wins: a policy over a protected action,
 * over a change, over a default. Two of equal weight start neither action. Each conflict is logged once as a warning
 * with both actions, the context, the keys and where they come from, published as [ShortcutEvent.Found], counted by the
 * meter `kiro.shortcuts.conflicts`, shown in [Keymap.findings] and, when no one wins, degrades the health.
 *
 * Other addons contribute through [ShortcutActions], [ShortcutHandlings] and [ShortcutStores]. The addon logs which
 * action was started, never which keys were pressed.
 *
 * @since 1.0.0
 */
public val Shortcuts: Addon<ShortcutsBuilder, ShortcutsConfiguration, Keymap> =
    createAddon(id = ID, configuration = ::ShortcutsBuilder) {
        val settings = configuration
        val actions = declare(ShortcutActions)
        val handlings = declare(ShortcutHandlings)
        val stores = declare(ShortcutStores)
        val running = MutableStateFlow<ShortcutSession?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val session = ShortcutSession(
                context = this,
                configuration = settings,
                actions = actions,
                handlings = handlings,
                stores = stores,
            )
            session.begin()
            running.value = session
            session.keymap
        }
        started { running.value?.watch() }
        stop { _ ->
            val session = running.value
            running.value = null
            session?.close()
        }
    }
