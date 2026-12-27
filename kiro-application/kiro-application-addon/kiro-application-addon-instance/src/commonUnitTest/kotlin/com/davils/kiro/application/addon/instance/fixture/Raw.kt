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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.internal.Decoded
import com.davils.kiro.application.addon.instance.internal.Forward
import com.davils.kiro.application.addon.instance.internal.Hello
import com.davils.kiro.application.addon.instance.internal.Link
import com.davils.kiro.application.addon.instance.internal.Received
import com.davils.kiro.application.addon.instance.internal.Verdict
import com.davils.kiro.application.addon.instance.internal.Welcome
import com.davils.kiro.application.addon.instance.internal.Wire
import kotlinx.io.bytestring.ByteString
import kotlin.uuid.Uuid

internal val REQUEST: ByteString = ByteString(ByteArray(Wire.REQUEST_ID_BYTES) { index -> index.toByte() })

internal fun forwardOf(
    arguments: List<String> = emptyList(),
    files: List<String> = emptyList(),
    links: List<String> = emptyList(),
    token: String? = null,
    requestId: ByteString = ByteString(Uuid.random().toByteArray()),
): Forward = Forward(requestId = requestId, arguments = arguments, files = files, links = links, token = token)

internal suspend fun Link.greeted(protocol: Int = Limits.PROTOCOL): Welcome? {
    val _ = send(Wire.encode(Hello(protocol = protocol, version = "1.0.0", processId = MemoryListener.CLIENT)))
    return frameOf(receive())?.let { bytes -> valueOf(Wire.welcome(bytes)) }
}

internal suspend fun Link.verdictOf(frame: ByteString): Verdict? {
    val _ = send(frame)
    return frameOf(receive())?.let { bytes -> valueOf(Wire.verdict(bytes)) }
}

internal suspend fun Link.handed(forward: Forward): ForwardRejection? {
    val greeting = checkNotNull(greeted()) { "The instance did not welcome" }
    check(greeting.protocol == Limits.PROTOCOL) { "The instance speaks another protocol" }
    val verdict = checkNotNull(verdictOf(Wire.encode(forward))) { "The instance did not answer" }
    close()
    return verdict.rejection
}

internal fun frameOf(received: Received): ByteString? = (received as? Received.Frame)?.bytes

internal fun <T> valueOf(decoded: Decoded<T>): T? = when (decoded) {
    is Decoded.Value -> decoded.value
    is Decoded.Refused -> null
}

internal fun rejectionOf(decoded: Decoded<*>): ForwardRejection? = (decoded as? Decoded.Refused)?.rejection
