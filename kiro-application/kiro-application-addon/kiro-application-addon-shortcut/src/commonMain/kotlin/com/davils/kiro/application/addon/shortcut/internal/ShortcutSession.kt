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

package com.davils.kiro.application.addon.shortcut.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.shortcut.ShortcutHandling
import com.davils.kiro.application.addon.shortcut.ShortcutsConfiguration
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ActionRunner
import com.davils.kiro.application.addon.shortcut.handlingsIn
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.keymap.FindingSeverity
import com.davils.kiro.application.addon.shortcut.keymap.KeymapImpl
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutStore
import com.davils.kiro.application.addon.shortcut.keymap.internal.VolatileStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class ShortcutSession(
    context: AddonContext,
    private val configuration: ShortcutsConfiguration,
    private val actions: Extensions<ShortcutAction>,
    private val handlings: Extensions<ShortcutHandling>,
    private val stores: Extensions<ShortcutStore>,
) {
    private val scope: CoroutineScope = CoroutineScope(
        context.scope.coroutineContext + SupervisorJob(context.scope.coroutineContext[Job]) + context.dispatcher,
    )
    private val telemetry: Telemetry = Telemetry(context)
    private val volatile: VolatileStore = VolatileStore()
    private val runner: ActionRunner = ActionRunner(principal = configuration.principal, observer = telemetry)

    val keymap: KeymapImpl = KeymapImpl(
        actions = configuration.actions,
        platform = KeyPlatform.current(),
        runner = runner,
        store = volatile,
    )

    fun begin() {
        contributed(
            found = actions.values.value.map { extension -> extension.value },
            handled = handlings.values.value.map { extension -> extension.value },
        )
        keymap.keepIn(storeOf(stores.values.value))
        val changes = combine(actions.values, handlings.values) { found, handled ->
            found.map { extension -> extension.value } to handled.map { extension -> extension.value }
        }
        val _ = scope.launch { changes.collect { [found, handled] -> contributed(found = found, handled = handled) } }
        val _ = scope.launch {
            stores.values.collectLatest { found ->
                val store = storeOf(found)
                keymap.keepIn(store)
                store.overrides.collect { overrides -> keymap.override(overrides) }
            }
        }
    }

    fun watch() {
        keymap.keepIn(storeOf(stores.values.value))
        val _ = scope.launch {
            keymap.findings.collectLatest { findings ->
                delay(SETTLING)
                telemetry.found(findings)
            }
        }
    }

    fun health(): HealthStatus {
        val isBroken = keymap.findings.value.any { finding -> finding.kind.severity == FindingSeverity.Error }
        return HealthStatus.Degraded.takeIf { isBroken } ?: HealthStatus.Up
    }

    fun close() {
        scope.cancel()
    }

    override fun toString(): String = "ShortcutSession($keymap)"

    private fun storeOf(found: List<Extension<ShortcutStore>>): ShortcutStore = found.firstOrNull()?.value ?: volatile

    private fun contributed(found: List<ShortcutAction>, handled: List<ShortcutHandling>) {
        keymap.contribute(found + handled.map { handling -> handling.action })
        runner.handle(handlingsIn(scope = scope, handlings = configuration.handlings + handled))
    }

    private companion object {
        val SETTLING: Duration = 250.milliseconds
    }
}
