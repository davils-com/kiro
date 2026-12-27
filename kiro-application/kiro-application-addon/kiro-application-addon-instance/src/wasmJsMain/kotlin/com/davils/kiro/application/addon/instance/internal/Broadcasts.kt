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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.instance.internal

import kotlinx.io.bytestring.ByteString
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

private const val SEPARATOR: Char = '|'

private const val HEX_RADIX: Int = 16

private const val HEX_DIGITS: Int = 2

private const val BYTE_MASK: Int = 0xFF

private const val PARTS: Int = 3

private const val END: String = "-"

private val CONNECTION: Regex = Regex("[0-9a-f-]{1,64}")

private val HEX: Regex = Regex("([0-9a-f]{2})*")

internal object Broadcasts {
    const val TO_LEADER: String = "L"

    const val TO_FOLLOWER: String = "F"

    const val QUEUE: Int = 4

    const val MAX_ANSWER_BYTES: Int = 1_024

    fun open(name: String, listener: (String) -> Unit): JsAny? = channelOf(name, listener)

    fun post(channel: JsAny, direction: String, connection: String, frame: ByteString) {
        val hex = frame.toByteArray().joinToString(separator = "") { byte ->
            (byte.toInt() and BYTE_MASK).toString(HEX_RADIX).padStart(HEX_DIGITS, '0')
        }
        posted(channel, "$direction$SEPARATOR$connection$SEPARATOR$hex")
    }

    fun end(channel: JsAny, direction: String, connection: String) {
        posted(channel, "$direction$SEPARATOR$connection$SEPARATOR$END")
    }

    fun close(channel: JsAny) {
        closed(channel)
    }

    fun connectionId(): String = randomId()

    fun connectionOf(message: String, direction: String): String? {
        val parts = message.split(SEPARATOR, limit = PARTS)
        val isValid = parts.size == PARTS && parts[0] == direction && CONNECTION.matches(parts[1])
        return parts[1].takeIf { _ -> isValid }
    }

    fun parse(message: String, direction: String, connection: String, maxBytes: Int): Received? {
        val isOurs = connectionOf(message, direction) == connection
        val hex = message.substringAfterLast(SEPARATOR)
        val received: Received = Received.TooLarge.takeIf { _ -> hex.length > maxBytes * HEX_DIGITS }
            ?: Received.Closed.takeUnless { _ -> HEX.matches(hex) }
            ?: Received.Frame(bytesOf(hex))
        return received.takeIf { _ -> isOurs }
    }

    private fun bytesOf(hex: String): ByteString {
        val bytes = ByteArray(hex.length / HEX_DIGITS) { index ->
            val pair = hex.substring(startIndex = index * HEX_DIGITS, endIndex = index * HEX_DIGITS + HEX_DIGITS)
            pair.toInt(HEX_RADIX).toByte()
        }
        return ByteString(bytes)
    }
}

@JsFun(
    """(name, listener) => {
        if (typeof BroadcastChannel === 'undefined') return null;
        const channel = new BroadcastChannel(name);
        channel.onmessage = (event) => { if (typeof event.data === 'string') listener(event.data); };
        return channel;
    }""",
)
private external fun channelOf(name: String, listener: (String) -> Unit): JsAny?

@JsFun("(channel, text) => channel.postMessage(text)")
private external fun posted(channel: JsAny, text: String)

@JsFun("(channel) => channel.close()")
private external fun closed(channel: JsAny)

@JsFun("() => globalThis.crypto.randomUUID()")
private external fun randomId(): String
