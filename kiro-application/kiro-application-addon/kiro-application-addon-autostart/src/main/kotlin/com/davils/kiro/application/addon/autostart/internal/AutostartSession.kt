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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystem
import com.davils.kiro.application.addon.autostart.AutostartConfiguration
import com.davils.kiro.application.addon.autostart.AutostartControl
import com.davils.kiro.application.addon.autostart.AutostartRefusal
import com.davils.kiro.application.addon.autostart.AutostartResult
import com.davils.kiro.application.addon.autostart.AutostartState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Accepted: Map<Boolean, Set<AutostartState>> = mapOf(
    true to setOf(AutostartState.Enabled, AutostartState.AwaitingApproval, AutostartState.DisabledByUser),
    false to setOf(AutostartState.Disabled),
)

internal class AutostartSession(
    private val context: AddonContext,
    private val configuration: AutostartConfiguration,
    private val platform: AutostartPlatform,
    private val overlays: Extensions<AutostartOverlay>,
) : AutostartControl {
    private val telemetry: AutostartTelemetry = AutostartTelemetry(context)
    private val guard: Mutex = Mutex()
    private val current: MutableStateFlow<AutostartState> = MutableStateFlow(AutostartState.Disabled)
    private var reconciler: Reconciler? = null
    private var entry: Entry? = null
    private var settled: Desire? = null
    private var hasHadOverlay: Boolean = false

    override val state: StateFlow<AutostartState> = current.asStateFlow()

    suspend fun open(files: FileSystem) {
        check(overlays.values.value.isNotEmpty()) { "The addon Autostart needs install(Config) { autostart() }" }
        val placement = Placement(
            files = files,
            appId = configuration.appId ?: context.host.name,
            name = configuration.name ?: context.host.name,
            launcher = configuration.launcher,
            reason = configuration.reason,
        )
        val opened = platform.entryOf(placement)
        guard.withLock {
            entry = opened
            reconciler = Reconciler(entry = opened, inspection = platform.inspection)
            current.value = Readings.stateOf(opened.read())
        }
        telemetry.opened(current.value)
    }

    suspend fun begin() {
        val settling = CompletableDeferred<Unit>(context.scope.coroutineContext[Job])
        val _ = context.scope.launch(start = CoroutineStart.UNDISPATCHED) {
            desires().collect { _ ->
                reconcile()
                val _ = settling.complete(Unit)
            }
        }
        if (entry?.isAsking != true) settling.await()
    }

    fun health(): HealthStatus = HealthStatus.Degraded.takeIf { current.value is AutostartState.Broken }
        ?: HealthStatus.Up

    override suspend fun enable(): AutostartResult = changed(isWished = true)

    override suspend fun disable(): AutostartResult = changed(isWished = false)

    override fun toString(): String = "Autostart(${current.value})"

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun desires(): Flow<Desire> = overlays.values.flatMapLatest(::desiresOf)

    private fun desiresOf(found: List<Extension<AutostartOverlay>>): Flow<Desire> {
        val overlay = found.firstOrNull()?.value
        if (overlay == null && hasHadOverlay) telemetry.withdrawn()
        hasHadOverlay = overlay != null
        return overlay?.run { desire.filterNotNull() } ?: emptyFlow()
    }

    private suspend fun reconcile() {
        guard.withLock { reconciled() }
    }

    private suspend fun reconciled() {
        val found = reconciler
        val known = entry
        val told = overlay()?.run { desire.value }
        val desire = told.takeUnless { wish -> wish == settled }
        if (found == null || known == null || desire == null) return
        val isFirst = settled == null
        settled = desire
        val isWanted = desire.resolved(configuration.isEnabledByDefault)
        val reading = known.read()
        val isUnasked = isFirst && !isWanted && desire.isPolicyOn == null && desire.isWished == null
        if (isUnasked && reading == Reading.Unknown) return show(AutostartState.Disabled)
        val result = found.settle(reading = reading, isWanted = isWanted, isForced = desire.isPolicyOn == true)
        if (result.isTampered) telemetry.tampered()
        if (result.isChanged && !result.isTampered) telemetry.repaired()
        show(result.state)
    }

    private suspend fun changed(isWished: Boolean): AutostartResult {
        val refusal = guard.withLock { applied(isWished) }
        if (refusal != null) {
            telemetry.refused(refusal)
            return AutostartResult.Refused(refusal)
        }
        if (isWished) telemetry.enabled()
        if (!isWished) telemetry.disabled()
        return AutostartResult.Done
    }

    private suspend fun applied(isWished: Boolean): AutostartRefusal? {
        overlay()?.run { follow.get()() }
        if (settled == null) reconciled()
        val change = changeOf(isWished)
        if (change == null || change.overlay.desire.value == null) return AutostartRefusal.System
        return refusalOf(change) ?: carried(change)
    }

    private fun refusalOf(change: Change): AutostartRefusal? {
        val desire = change.overlay.desire.value
        return AutostartRefusal.Locked.takeIf { desire?.isLocked == true }
            ?: AutostartRefusal.Policy.takeIf { desire?.isPolicyOn == !change.isWished }
    }

    private fun overlay(): AutostartOverlay? {
        val extensions = overlays.values.value
        return extensions.firstOrNull()?.value
    }

    private fun changeOf(isWished: Boolean): Change? {
        val found = reconciler
        val known = entry
        val overlay = overlay()
        if (found == null || known == null || overlay == null) return null
        return Change(reconciler = found, entry = known, overlay = overlay, isWished = isWished)
    }

    private suspend fun carried(change: Change): AutostartRefusal? {
        val reading = change.entry.read()
        val refusal = AutostartRefusal.Unsupported.takeIf { reading is Reading.Unsupported }
            ?: AutostartRefusal.Policy.takeIf { reading == Reading.Managed }
        return refusal ?: kept(change, reading)
    }

    private suspend fun kept(change: Change, reading: Reading): AutostartRefusal? {
        val keeper = change.overlay.keeper.get()
        val kept = keeper?.takeIf { _ -> change.isPolicyOn == null }?.run { keep(change.isWished) }
        if (change.isPolicyOn != null || kept == null) {
            return AutostartRefusal.System.takeIf { change.isPolicyOn == null } ?: settled(change, reading)
        }
        val before = settled
        val refusal = refusalOf(change) ?: settled(change, reading)
        if (refusal != null) {
            settled = before
            if (!kept.takeBack()) telemetry.wishLeft()
        }
        return refusal
    }

    private suspend fun settled(change: Change, reading: Reading): AutostartRefusal? {
        val isPolicyOn = change.isPolicyOn
        val isWished = change.isWished.takeIf { _ -> isPolicyOn == null }
        settled = Desire(isPolicyOn = isPolicyOn, isLocked = false, isWished = isWished)
        val isForced = isPolicyOn == true
        val result = change.reconciler.settle(reading = reading, isWanted = change.isWished, isForced = isForced)
        if (result.isTampered) telemetry.tampered()
        show(result.state)
        val isAccepted = result.state in Accepted.getValue(change.isWished)
        return AutostartRefusal.Unsupported.takeIf { result.state is AutostartState.Unsupported }
            ?: AutostartRefusal.System.takeUnless { isAccepted }
    }

    private fun show(state: AutostartState) {
        if (current.value == state) return
        current.value = state
        telemetry.changed(state)
    }
}
