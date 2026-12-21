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

private const val HELLO: Int = 1

private const val WELCOME: Int = 2

private const val FORWARD: Int = 3

private const val VERDICT: Int = 4

private const val ACCEPTED: Int = 0

private const val UNKNOWN_PROCESS: Long = -1

private const val ABSENT: Int = 0

private const val PRESENT: Int = 1

internal object Wire {
    const val REQUEST_ID_BYTES: Int = 16

    fun encode(hello: Hello): ByteString = written(HELLO) {
        short(hello.protocol)
        text(hello.version)
        long(hello.processId ?: UNKNOWN_PROCESS)
    }

    fun encode(welcome: Welcome): ByteString = written(WELCOME) { short(welcome.protocol) }

    fun encode(forward: Forward): ByteString = written(FORWARD) {
        raw(forward.requestId)
        texts(forward.arguments)
        texts(forward.files)
        texts(forward.links)
        val token = forward.token
        byte(PRESENT.takeIf { _ -> token != null } ?: ABSENT)
        token?.let(::text)
    }

    fun encode(verdict: Verdict): ByteString = written(VERDICT) {
        raw(verdict.requestId)
        byte(verdict.rejection?.code ?: ACCEPTED)
    }

    fun hello(bytes: ByteString): Decoded<Hello> {
        val head = WireReader(bytes)
        val isHello = head.byte() == HELLO
        val named = head.short()
        val isForeign = isHello && head.problem == null && named != Limits.PROTOCOL
        if (isForeign) return Decoded.Value(Hello(protocol = named, version = "", processId = null))
        return read(bytes, HELLO) {
            val protocol = short()
            val version = text(Limits.MAX_VERSION_LENGTH)
            val process = long()
            Hello(protocol = protocol, version = version, processId = process.takeIf { found -> found >= 0 })
        }
    }

    fun welcome(bytes: ByteString): Decoded<Welcome> = read(bytes, WELCOME) { Welcome(short()) }

    fun forward(bytes: ByteString, bounds: Bounds): Decoded<Forward> = read(bytes, FORWARD) {
        val id = raw(REQUEST_ID_BYTES)
        val arguments = texts(maxCount = bounds.arguments, maxLength = Limits.MAX_TEXT_LENGTH)
        val files = texts(maxCount = bounds.files, maxLength = Limits.MAX_TEXT_LENGTH)
        val links = texts(maxCount = bounds.links, maxLength = Limits.MAX_TEXT_LENGTH)
        val marker = byte()
        if (marker !in ABSENT..PRESENT) fail(ForwardRejection.Malformed)
        val token = marker.takeIf { found -> found == PRESENT }?.let { _ -> text(Limits.MAX_TOKEN_LENGTH) }
        Forward(requestId = id, arguments = arguments, files = files, links = links, token = token)
    }

    fun verdict(bytes: ByteString): Decoded<Verdict> = read(bytes, VERDICT) {
        val id = raw(REQUEST_ID_BYTES)
        val code = byte()
        val rejection = ForwardRejection.of(code)
        if (code != ACCEPTED && rejection == null) fail(ForwardRejection.Malformed)
        Verdict(requestId = id, rejection = rejection)
    }

    private inline fun written(type: Int, block: WireWriter.() -> Unit): ByteString {
        val writer = WireWriter()
        writer.byte(type)
        writer.block()
        return writer.toByteString()
    }

    private inline fun <T> read(bytes: ByteString, type: Int, block: WireReader.() -> T): Decoded<T> {
        val reader = WireReader(bytes)
        if (reader.byte() != type) reader.fail(ForwardRejection.Malformed)
        val value = reader.block()
        reader.finish()
        val problem = reader.problem ?: return Decoded.Value(value)
        return Decoded.Refused(problem)
    }
}
