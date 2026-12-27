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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystem
import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.HandoffException
import com.davils.kiro.application.addon.instance.HandoffFailure
import com.davils.kiro.application.addon.instance.InstanceConfiguration
import com.davils.kiro.application.addon.instance.InstanceMode
import com.davils.kiro.application.addon.instance.InstanceRole
import com.davils.kiro.application.addon.instance.InstanceState
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.core.activation.Activations
import com.davils.knot.shutdown.ShutdownPhase
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString

private const val HANDOFF: String = "instance.handoff"

private const val DUPLICATE: String = "instance.duplicate"

internal class InstanceSession(
    private val context: AddonContext,
    private val configuration: InstanceConfiguration,
    private val platform: InstancePlatform,
    private val files: FileSystem,
    private val activations: Activations,
    policy: Policy?,
    private val launched: MutableStateFlow<Boolean>,
) {
    private val telemetry: InstanceTelemetry = InstanceTelemetry(context)
    private val effective: Effective = Effective(configuration, policy)
    private val grammar: Grammar = Grammar(configuration.arguments)
    private val admission: Admission = Admission(grammar, effective.schemes, effective.bounds)
    private var leadership: Leadership? = null

    fun health(): HealthStatus = telemetry.health()

    suspend fun start(): InstanceState {
        if (effective.mode == InstanceMode.Multiple) return independent()
        val machine = attempted { platform.machine() }
        return machine.fold(
            onSuccess = { name -> elected(Installation(files, Places(name))) },
            onFailure = { failed(HandoffFailure.Unelectable, rejection = null) },
        )
    }

    fun earlier(): List<String> {
        val tasks = context.shutdown.configuration.tasks
        val flushing = tasks.filter { task -> task.phase == ShutdownPhase.Flush }
        val name = context.host.name
        return flushing.map { task -> task.name.value } + listOf("kaddon.$name.finish", "kiro.$name.logging")
    }

    fun running() {
        leadership?.running()
    }

    suspend fun close() {
        leadership?.close()
    }

    suspend fun release() {
        leadership?.release()
    }

    private suspend fun elected(installation: Installation): InstanceState {
        val election = platform.election(installation, Identity.electionOf(context.host.name))
        return when (val elected = withContext(NonCancellable) { election.elect() }) {
            is Seat.Held -> primary(elected, installation)
            Seat.Taken -> secondary(election, installation)
            Seat.Broken -> failed(HandoffFailure.Unelectable, rejection = null)
        }
    }

    private suspend fun independent(): InstanceState {
        telemetry.independent()
        deliverLaunch()
        return stateOf(InstanceRole.Primary, isForwarding = false)
    }

    private suspend fun primary(held: Seat.Held, installation: Installation): InstanceState {
        val leading = leadershipOf(installation)
        leadership = leading
        var isStarted = false
        try {
            leading.take(held)
            telemetry.elected(InstanceRole.Primary)
            if (!effective.isForwarding) telemetry.unforwarded()
            val isForwarding = effective.isForwarding && leading.isServing()
            currentCoroutineContext().ensureActive()
            deliverLaunch()
            isStarted = true
            return stateOf(InstanceRole.Primary, isForwarding)
        } finally {
            if (!isStarted) withContext(NonCancellable) { abandon(leading) }
        }
    }

    private suspend fun abandon(leading: Leadership) {
        try {
            leading.close()
        } finally {
            withContext(NonCancellable) { leading.release() }
        }
    }

    private fun leadershipOf(installation: Installation): Leadership = Leadership(
        context = context,
        platform = platform,
        installation = installation,
        admission = admission,
        bounds = effective.bounds,
        telemetry = telemetry,
        activations = activations,
    )

    private suspend fun deliverLaunch() {
        if (!launched.compareAndSet(expect = false, update = true)) return
        val launch = admission.launched(activations.launch.arguments)
        telemetry.ignored(launch.ignored)
        launch.activation?.let { activation -> val _ = activations.activate(activation) }
    }

    private suspend fun secondary(election: Election, installation: Installation): InstanceState {
        telemetry.elected(InstanceRole.Secondary)
        if (!effective.isForwarding) {
            telemetry.duplicate()
            return concluded(DUPLICATE)
        }
        val approach = Approach(
            context = context,
            platform = platform,
            installation = installation,
            election = election,
            hello = hello(),
            forward = forward(),
        )
        val handed = approach.perform(configuration.handoffTimeout, onWaiting = telemetry::waiting)
        return approach.seat?.let { held -> primary(held, installation) } ?: outcomeOf(handed)
    }

    private fun outcomeOf(handed: Handed): InstanceState = when (handed) {
        Handed.Accepted -> accepted()
        is Handed.Rejected -> failed(HandoffFailure.Rejected, handed.rejection)
        is Handed.Mismatched -> mismatched(handed.protocol)
        Handed.Lost -> failed(HandoffFailure.Unreachable, rejection = null)
    }

    private fun accepted(): InstanceState {
        telemetry.handedOver(platform.isConcluding)
        return concluded(HANDOFF)
    }

    private fun mismatched(protocol: Int): InstanceState {
        telemetry.mismatched(protocol)
        return failed(HandoffFailure.ProtocolMismatch, rejection = null)
    }

    private fun concluded(reason: String): InstanceState {
        if (platform.isConcluding) context.conclude(reason)
        return stateOf(InstanceRole.Secondary, isForwarding = false)
    }

    private fun failed(failure: HandoffFailure, rejection: ForwardRejection?): InstanceState {
        telemetry.handoffFailed(failure, rejection)
        if (platform.isConcluding) throw HandoffException(failure, rejection)
        return stateOf(InstanceRole.Secondary, isForwarding = false)
    }

    private fun forward(): Forward {
        val split = grammar.split(activations.launch.arguments)
        val marker = listOf(Limits.AUTOSTART_ARGUMENT).filter { _ -> split.isAutostart }
        return Forward(
            requestId = ByteString(context.entropy.nextBytes(Wire.REQUEST_ID_BYTES)),
            arguments = marker + split.arguments + split.unknown,
            files = split.files,
            links = split.links + platform.links(),
            token = platform.token(),
        )
    }

    private fun hello(): Hello {
        val version = context.host.version
            .toString()
            .take(Limits.MAX_VERSION_LENGTH)
        return Hello(protocol = Limits.PROTOCOL, version = version, processId = platform.processId)
    }

    private fun stateOf(role: InstanceRole, isForwarding: Boolean): InstanceState = InstanceState(
        role = role,
        mode = effective.mode,
        handoff = configuration.handoff,
        schemes = effective.schemes,
        isForwarding = isForwarding,
    )
}
