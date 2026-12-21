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
import kotlinx.io.bytestring.ByteString

internal class Handover(private val link: Link, private val foreground: (Long) -> Unit) {
    suspend fun perform(hello: Hello, forward: Forward): Handed {
        try {
            return performed(hello, forward)
        } finally {
            link.close()
        }
    }

    private suspend fun performed(hello: Hello, forward: Forward): Handed {
        val encoded = Wire.encode(forward)
        if (encoded.size > Limits.MAX_FRAME_BYTES) return Handed.Rejected(ForwardRejection.TooLarge)
        return welcomed(hello) ?: forwarded(encoded = encoded, requestId = forward.requestId)
    }

    private suspend fun welcomed(hello: Hello): Handed? {
        val isSent = link.send(Wire.encode(hello))
        val welcome = isSent.takeIf { sent -> sent }?.let { _ -> welcomeOf(link.receive()) }
        val protocol = welcome?.protocol
        if (protocol == Limits.PROTOCOL) link.peerProcess?.let(foreground)
        val mismatch = protocol?.takeIf { found -> found != Limits.PROTOCOL }?.let { found -> Handed.Mismatched(found) }
        return mismatch ?: Handed.Lost.takeIf { _ -> protocol == null }
    }

    private suspend fun forwarded(encoded: ByteString, requestId: ByteString): Handed {
        val isSent = link.send(encoded)
        val verdict = isSent.takeIf { sent -> sent }?.let { _ -> verdictOf(link.receive()) }
        val rejection = verdict?.rejection
        val isAccepted = verdict != null && rejection == null && verdict.requestId == requestId
        return rejection?.let { found -> Handed.Rejected(found) }
            ?: Handed.Accepted.takeIf { _ -> isAccepted }
            ?: Handed.Lost
    }

    private fun welcomeOf(received: Received): Welcome? {
        val frame = received as? Received.Frame ?: return null
        return when (val decoded = Wire.welcome(frame.bytes)) {
            is Decoded.Value -> decoded.value
            is Decoded.Refused -> null
        }
    }

    private fun verdictOf(received: Received): Verdict? {
        val frame = received as? Received.Frame ?: return null
        return when (val decoded = Wire.verdict(frame.bytes)) {
            is Decoded.Value -> decoded.value
            is Decoded.Refused -> null
        }
    }
}
