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

package com.davils.kiro.application.addon.shortcut.keymap

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ActionRunner
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.keymap.internal.KeymapInputs
import com.davils.kiro.application.addon.shortcut.keymap.internal.KeymapResolver
import com.davils.kiro.application.addon.shortcut.keymap.internal.KeymapState
import com.davils.kiro.application.addon.shortcut.keymap.internal.ResolvedKeymap
import com.davils.kiro.application.addon.shortcut.keymap.internal.with
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet

internal class KeymapImpl(
    actions: List<ShortcutAction>,
    override val platform: KeyPlatform,
    val runner: ActionRunner,
    store: () -> ShortcutStore,
) : Keymap {
    private val resolver: KeymapResolver = KeymapResolver(platform)
    private val storing: MutableStateFlow<() -> ShortcutStore> = MutableStateFlow(store)
    private val state: MutableStateFlow<KeymapState> = MutableStateFlow(begun(actions, store()))
    private val shownActions: MutableStateFlow<List<ShortcutAction>> = MutableStateFlow(emptyList())
    private val shownFindings: MutableStateFlow<List<KeymapFinding>> = MutableStateFlow(emptyList())
    private val shownRevision: MutableStateFlow<Long> = MutableStateFlow(0L)
    private val captures: MutableStateFlow<Set<Any>> = MutableStateFlow(emptySet())

    val resolved: ResolvedKeymap get() = state.value.resolved

    private val rests: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val paused: StateFlow<Boolean> = rests.asStateFlow()

    override val actions: StateFlow<List<ShortcutAction>> = shownActions.asStateFlow()

    override val findings: StateFlow<List<KeymapFinding>> = shownFindings.asStateFlow()

    override val revision: StateFlow<Long> = shownRevision.asStateFlow()

    init {
        show()
    }

    override fun bindingsOf(action: ShortcutAction): List<KeySequence> {
        val bindings = resolved.bindingsOf(action.id)
        return bindings.immutableList()
    }

    override fun sourceOf(action: ShortcutAction): BindingSource = resolved.sources[action.id] ?: BindingSource.Default

    override fun check(action: ShortcutAction, bindings: List<KeySequence>): List<KeymapFinding> {
        val inputs = state.value.inputs
        val texts = bindings.map { binding -> binding.text }
        val tried = inputs.copy(overrides = inputs.overrides.with(action = action.id, texts = texts))
        val found = resolver.resolve(actions = tried.actions, overrides = tried.overrides).findings
        val known = resolved.findings.toSet()
        val fresh = found.filter { finding -> finding !in known && finding.kind.severity != FindingSeverity.Info }
        return fresh.immutableList()
    }

    override suspend fun rebind(action: ShortcutAction, bindings: List<KeySequence>, isForced: Boolean): RebindResult {
        val refusal = refusalOf(action)
        val found = check(action, bindings)
        val problems = found.takeUnless { isForced } ?: found.filter { finding -> isUnyielding(action, finding) }
        val isRefused = refusal == null && problems.isNotEmpty()
        if (isRefused) return RebindResult.Refused(problems)
        return refusal ?: stored(action = action, texts = bindings.map { binding -> binding.text })
    }

    suspend fun restore(action: ShortcutAction): RebindResult =
        refusalOf(action) ?: stored(action = action, texts = null)

    override fun register(actions: List<ShortcutAction>): KeymapRegistration {
        val owner = Any()
        val added = actions.toList()
        change { inputs -> inputs.copy(registered = inputs.registered + (owner to added)) }
        return KeymapRegistration { change { inputs -> inputs.copy(registered = inputs.registered - owner) } }
    }

    fun contribute(actions: List<ShortcutAction>) {
        change { inputs -> inputs.copy(contributed = actions) }
    }

    fun refresh() {
        change { inputs -> inputs.copy(overrides = storing.value().overrides.value) }
    }

    fun keepIn(store: () -> ShortcutStore) {
        storing.value = store
        refresh()
    }

    fun pause(owner: Any) {
        rests.value = captures.updateAndGet { owners -> owners + owner }.isNotEmpty()
    }

    fun resume(owner: Any) {
        rests.value = captures.updateAndGet { owners -> owners - owner }.isNotEmpty()
    }

    override fun toString(): String = "Keymap($resolved)"

    private fun isUnyielding(action: ShortcutAction, finding: KeymapFinding): Boolean {
        val pair = setOf(finding.action, finding.rival)
        val others = resolved.actions.filter { known -> known.id in pair && known.id != action.id }
        return action.isProtected && others.any { other -> other.isProtected }
    }

    private fun refusalOf(action: ShortcutAction): RebindResult? {
        val isKnown = resolved.actions.any { known -> known.id == action.id }
        val isEnforced = action.id in state.value.inputs.overrides.enforced
        val unknown = RebindResult.UnknownAction.takeUnless { isKnown }
        return unknown ?: RebindResult.Enforced.takeIf { isEnforced }
    }

    private suspend fun stored(action: ShortcutAction, texts: List<String>?): RebindResult {
        val store = storing.value()
        val kept = attempted { store.change(action = action.id, bindings = texts) }
        kept.onFailure { cause -> runner.observer.failed(call = STORE, cause = cause) }
        if (kept.getOrNull() != true) return RebindResult.NotStored
        refresh()
        return RebindResult.Applied
    }

    private fun begun(actions: List<ShortcutAction>, store: ShortcutStore): KeymapState {
        val inputs = KeymapInputs(
            own = actions,
            contributed = emptyList(),
            registered = emptyMap(),
            overrides = store.overrides.value,
        )
        return KeymapState(inputs = inputs, resolved = resolvedOf(inputs), revision = 0L)
    }

    private fun resolvedOf(inputs: KeymapInputs): ResolvedKeymap =
        resolver.resolve(actions = inputs.actions, overrides = inputs.overrides)

    private fun change(transform: (KeymapInputs) -> KeymapInputs) {
        state.update { held ->
            val inputs = transform(held.inputs)
            val isSame = inputs.isSameAs(held.inputs)
            val resolved = held.resolved.takeIf { isSame } ?: resolvedOf(inputs)
            val revision = held.revision.takeIf { isSame } ?: held.revision + 1
            KeymapState(inputs = inputs, resolved = resolved, revision = revision)
        }
        show()
    }

    private fun show() {
        do {
            val shown = state.value
            shownActions.value = shown.resolved.actions.immutableList()
            shownFindings.value = shown.resolved.findings.immutableList()
            shownRevision.value = shown.revision
        } while (state.value !== shown)
    }

    private companion object {
        const val STORE: String = "store"
    }
}

internal val Keymap.impl: KeymapImpl
    get() = when (this) {
        is KeymapImpl -> this
    }
