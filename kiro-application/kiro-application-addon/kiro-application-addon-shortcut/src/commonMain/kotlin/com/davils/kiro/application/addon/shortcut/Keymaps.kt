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

import com.davils.kiro.application.addon.shortcut.dispatch.internal.ActionRunner
import com.davils.kiro.application.addon.shortcut.dispatch.internal.GlobalHandling
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeymapObserver
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.addon.shortcut.keymap.KeymapImpl
import com.davils.kiro.application.addon.shortcut.keymap.internal.VolatileStore
import kotlinx.coroutines.CoroutineScope

/**
 * Makes a keymap without the addon [Shortcuts], for content without an application, such as a preview or a test. It
 * follows the same rules, keeps its changes in memory and tells its findings only through [Keymap.findings].
 *
 * @param scope the scope the handlers of the description run in.
 * @param platform the platform whose keys it uses.
 * @param block describes the actions.
 * @return the keymap.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description is invalid.
 * @since 1.0.0
 */
public fun keymap(
    scope: CoroutineScope,
    platform: KeyPlatform = KeyPlatform.current(),
    block: ShortcutsBuilder.() -> Unit = {},
): Keymap {
    val builder = ShortcutsBuilder()
    builder.block()
    val configuration = builder.build()
    val runner = ActionRunner(principal = configuration.principal, observer = KeymapObserver.NONE)
    runner.handle(handlingsIn(scope = scope, handlings = configuration.handlings))
    val store = VolatileStore()
    return KeymapImpl(
        actions = configuration.actions,
        platform = platform,
        runner = runner,
        store = { store },
    )
}

internal fun handlingsIn(scope: CoroutineScope, handlings: List<ShortcutHandling>): Map<String, GlobalHandling> {
    val first = handlings.distinctBy { handling -> handling.action.id }
    return first.associate { handling ->
        handling.action.id to GlobalHandling(scope = scope, onTrigger = handling.onTrigger)
    }
}
