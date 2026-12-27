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

import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.core.activation.Activation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

private val UNKNOWN_REQUEST: ByteString = ByteString(ByteArray(Wire.REQUEST_ID_BYTES))

internal class Reception(
    private val admission: Admission,
    private val bounds: Bounds,
    private val bucket: TokenBucket,
    private val readiness: Readiness,
    private val deliveries: Deliveries,
    private val telemetry: InstanceTelemetry,
    private val deadline: Duration = Limits.READ_DEADLINE,
) {
    suspend fun serve(link: Link) {
        coroutineScope {
            try {
                served(scope = this, link = link)
            } finally {
                link.close()
            }
        }
    }

    private suspend fun served(scope: CoroutineScope, link: Link) {
        when (val read = decodedOf(link, Wire::hello)) {
            is Decoded.Value -> greeted(scope = scope, link = link, hello = read.value)
            is Decoded.Refused -> telemetry.rejected(read.rejection)
        }
    }

    private suspend fun greeted(scope: CoroutineScope, link: Link, hello: Hello) {
        val _ = link.send(Wire.encode(Welcome(Limits.PROTOCOL)))
        if (hello.protocol != Limits.PROTOCOL) return mismatched(hello.protocol)
        when (val read = decodedOf(link) { bytes -> Wire.forward(bytes, bounds) }) {
            is Decoded.Value -> handed(scope = scope, link = link, forward = read.value)
            is Decoded.Refused -> answer(link = link, requestId = UNKNOWN_REQUEST, rejection = read.rejection)
        }
    }

    private fun mismatched(protocol: Int) {
        telemetry.mismatched(protocol)
        telemetry.rejected(ForwardRejection.ProtocolMismatch)
    }

    private suspend fun handed(scope: CoroutineScope, link: Link, forward: Forward) {
        when (val admitted = admitted(forward)) {
            is Decoded.Value -> held(scope = scope, link = link, forward = forward, activation = admitted.value)
            is Decoded.Refused -> answer(link = link, requestId = forward.requestId, rejection = admitted.rejection)
        }
    }

    private suspend fun held(scope: CoroutineScope, link: Link, forward: Forward, activation: Activation) {
        val isReached = readiness.isReached(scope, link)
        if (isReached) activated(link = link, forward = forward, activation = activation)
    }

    private suspend fun admitted(forward: Forward): Decoded<Activation> {
        if (!bucket.tryTake()) return Decoded.Refused(ForwardRejection.RateLimited)
        return admission.forwarded(forward)
    }

    private suspend fun activated(link: Link, forward: Forward, activation: Activation) {
        withContext(NonCancellable) {
            val id = forward.requestId
            val isTaken = deliveries.isTaken(requestId = id, activation = activation, count = countOf(activation))
            if (!isTaken) return@withContext answer(link = link, requestId = id, rejection = ForwardRejection.Refused)
            val _ = link.send(Wire.encode(Verdict(requestId = id, rejection = null)))
        }
    }

    private fun countOf(activation: Activation): Int =
        activation.arguments.size + activation.files.size + activation.links.size

    private suspend fun answer(link: Link, requestId: ByteString, rejection: ForwardRejection) {
        telemetry.rejected(rejection)
        val _ = link.send(Wire.encode(Verdict(requestId = requestId, rejection = rejection)))
    }

    private suspend fun <T> decodedOf(link: Link, decode: (ByteString) -> Decoded<T>): Decoded<T> {
        val received = withTimeoutOrNull(deadline) { link.receive() }
        return when (received) {
            is Received.Frame -> bounded(received.bytes, decode)
            Received.TooLarge -> Decoded.Refused(ForwardRejection.TooLarge)
            Received.Closed, null -> Decoded.Refused(ForwardRejection.Malformed)
        }
    }

    private fun <T> bounded(bytes: ByteString, decode: (ByteString) -> Decoded<T>): Decoded<T> {
        if (bytes.size > bounds.frameBytes) return Decoded.Refused(ForwardRejection.TooLarge)
        return decode(bytes)
    }
}
