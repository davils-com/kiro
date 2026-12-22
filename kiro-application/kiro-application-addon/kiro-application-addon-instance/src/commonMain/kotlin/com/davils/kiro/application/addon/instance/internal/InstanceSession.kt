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
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val HANDOFF: String = "instance.handoff"

private const val DUPLICATE: String = "instance.duplicate"

private val POLL: Duration = 50.milliseconds

private val CONNECT_TIMEOUT: Duration = 2.seconds

internal class InstanceSession(
    private val context: AddonContext,
    private val configuration: InstanceConfiguration,
    private val platform: InstancePlatform,
    private val files: FileSystem,
    private val activations: Activations,
    policy: Policy?,
) {
    private val telemetry: InstanceTelemetry = InstanceTelemetry(context)
    private val effective: Effective = Effective(configuration, policy)
    private val grammar: Grammar = Grammar(configuration.arguments)
    private val admission: Admission = Admission(grammar, effective.schemes, effective.bounds)
    private var seat: Seat.Held? = null
    private var listener: Listener? = null
    private var serving: Job? = null

    fun health(): HealthStatus = telemetry.health()

    suspend fun start(): InstanceState {
        if (effective.mode == InstanceMode.Multiple) return independent()
        val election = platform.election(files, Identity.electionOf(context.host.name))
        return when (val elected = election.elect()) {
            is Seat.Held -> primary(elected)
            Seat.Taken -> secondary(election)
            Seat.Broken -> failed(HandoffFailure.Unelectable, rejection = null)
        }
    }

    suspend fun close() {
        listener?.close()
        listener = null
        val running = serving
        serving = null
        withContext(NonCancellable) {
            running?.cancelAndJoin()
            seat?.run { release() }
        }
        seat = null
    }

    private suspend fun independent(): InstanceState {
        telemetry.independent()
        deliverLaunch()
        return stateOf(InstanceRole.Primary, isForwarding = false)
    }

    private suspend fun primary(held: Seat.Held): InstanceState {
        seat = held
        var isStarted = false
        try {
            telemetry.elected(InstanceRole.Primary)
            deliverLaunch()
            if (!effective.isForwarding) telemetry.unforwarded()
            val isForwarding = effective.isForwarding && serve()
            isStarted = true
            return stateOf(InstanceRole.Primary, isForwarding)
        } finally {
            if (!isStarted) withContext(NonCancellable) { close() }
        }
    }

    private suspend fun deliverLaunch() {
        val launch = admission.launched(activations.launch.arguments)
        telemetry.ignored(launch.ignored)
        launch.activation?.let { activation -> val _ = activations.activate(activation) }
    }

    private suspend fun serve(): Boolean {
        val id = Identity(files).ensure(context.entropy)
        val name = id?.let { found -> Identity.nameOf(host = context.host.name, id = found) }
        val opened = name?.let { found -> platform.courier.listen(found, effective.bounds.frameBytes) }
        if (opened == null) return unbound(reason = "bind".takeIf { _ -> id != null } ?: "identity")
        listener = opened
        val reception = Reception(
            admission = admission,
            bounds = effective.bounds,
            bucket = TokenBucket(effective.bounds.forwardsPerSecond, context.timeSource),
            activations = activations,
            telemetry = telemetry,
        )
        serving = context.scope.launch { Doorway(opened, reception, telemetry).run() }
        return true
    }

    private fun unbound(reason: String): Boolean {
        telemetry.unbound(reason)
        return false
    }

    private suspend fun secondary(election: Election): InstanceState {
        telemetry.elected(InstanceRole.Secondary)
        if (!effective.isForwarding) {
            telemetry.duplicate()
            return concluded(DUPLICATE)
        }
        val handed = withTimeoutOrNull(configuration.handoffTimeout) { handedOver(election) } ?: Handed.Lost
        val won = seat
        if (won != null) return primary(won)
        return outcomeOf(handed)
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

    private suspend fun handedOver(election: Election): Handed {
        val link = linkTo(Identity(files), election) ?: return Handed.Lost
        val handed = Handover(link, platform.foreground).perform(hello(), forward())
        if (handed == Handed.Lost) vacated(election)
        return handed
    }

    private fun forward(): Forward {
        val split = grammar.split(activations.launch.arguments)
        return Forward(
            requestId = ByteString(context.entropy.nextBytes(Wire.REQUEST_ID_BYTES)),
            arguments = split.arguments + split.unknown,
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

    private tailrec suspend fun linkTo(identity: Identity, election: Election): Link? {
        val name = identity.read()?.let { id -> Identity.nameOf(host = context.host.name, id = id) }
        val link = name?.let { found -> platform.courier.connect(found, CONNECT_TIMEOUT) }
        if (link != null || isElected(election)) return link
        delay(POLL)
        return linkTo(identity, election)
    }

    private tailrec suspend fun vacated(election: Election) {
        if (isElected(election)) return
        delay(POLL)
        vacated(election)
    }

    private suspend fun isElected(election: Election): Boolean {
        val won = election.elect() as? Seat.Held
        seat = won
        return won != null
    }

    private fun stateOf(role: InstanceRole, isForwarding: Boolean): InstanceState = InstanceState(
        role = role,
        mode = effective.mode,
        handoff = configuration.handoff,
        schemes = effective.schemes,
        isForwarding = isForwarding,
    )
}
