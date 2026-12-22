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

package com.davils.kiro.application.addon.secret.keychain.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusReader
import com.davils.kore.core.annotation.DavilsInternal
import java.security.SecureRandom

private const val ROOT: String = "/org/freedesktop/secrets"

private const val COLLECTION: String = "$ROOT/collection/login"

private const val PROMPT: String = "$ROOT/prompt/1"

private const val NOTHING: String = "/"

private const val PAIR: Int = 8

internal class SecretServiceMock(
    private val hasService: Boolean = true,
    private val hasCollection: Boolean = true,
    private var isLocked: Boolean = false,
    private val isDismissing: Boolean = false,
    private val peer: ByteArray? = null,
    private val isSilent: Boolean = false,
    private val isConfused: Boolean = false,
    private val refusal: String? = null,
    private val isForged: Boolean = false,
) {
    private val random: SecureRandom = SecureRandom()
    private val kept: MutableMap<String, Pair<Map<String, String>, ByteArray>> = linkedMapOf()
    private var key: TransferKey? = null

    val bus: DbusMock = DbusMock { call -> answer(call) }

    private fun DbusMock.answer(call: DbusMessage) {
        val reader = call.reader()
        when (call.member) {
            "Hello", "AddMatch" -> reply(call)
            "StartServiceByName" -> start(call)
            "GetNameOwner" -> reply(call) { string(":1.7") }
            "OpenSession" -> session(call, reader)
            "ReadAlias" -> reply(call) { string(COLLECTION.takeIf { hasCollection } ?: NOTHING) }
            "SearchItems" -> search(call, reader)
            "Unlock" -> unlock(call, reader)
            "Prompt" -> prompt(call)
            "GetSecret" -> secret(call)
            "CreateItem" -> create(call, reader)
            "Delete" -> delete(call)
        }
    }

    private fun DbusMock.start(call: DbusMessage) {
        if (hasService) return reply(call)
        refuse(call, checkNotNull(refusal))
    }

    private fun DbusMock.delete(call: DbusMessage) {
        val _ = kept.remove(checkNotNull(call.path))
        reply(call) { string(NOTHING) }
    }

    private fun DbusMock.session(call: DbusMessage, reader: DbusReader) {
        if (isSilent) return
        if (isConfused) return reply(call) { variant("s") { string("") } }
        val _ = reader.string()
        val _ = reader.signature()
        val offer = TransferKey.Offer(random)
        key = offer.agreed(reader.bytes())
        reply(call) {
            variant("ay") { bytes(peer ?: offer.publicKey) }
            string("$ROOT/session/1")
        }
    }

    private fun DbusMock.search(call: DbusMessage, reader: DbusReader) {
        val wanted = reader.pairs()
        val found = kept.filterValues { [attributes, _] -> attributes == wanted }.keys.toList()
        reply(call) {
            strings(found.takeUnless { isLocked }.orEmpty())
            strings(found.takeIf { isLocked }.orEmpty())
        }
    }

    private fun DbusMock.unlock(call: DbusMessage, reader: DbusReader) {
        val paths = reader.strings()
        reply(call) {
            strings(paths.takeUnless { isLocked }.orEmpty())
            string(PROMPT.takeIf { isLocked } ?: NOTHING)
        }
    }

    private fun DbusMock.prompt(call: DbusMessage) {
        reply(call)
        isLocked = isDismissing
        if (isForged) {
            completed(path = "$PROMPT/other", isDismissed = false)
            completed(path = PROMPT, isDismissed = false, sender = ":1.66")
        }
        completed(path = PROMPT, isDismissed = isDismissing)
    }

    private fun DbusMock.completed(path: String, isDismissed: Boolean, sender: String = ":1.7") {
        signal(path = path, interfaceName = "org.freedesktop.Secret.Prompt", member = "Completed", sender = sender) {
            boolean(isDismissed)
            variant("s") { string("") }
        }
    }

    private fun DbusMock.secret(call: DbusMessage) {
        val [_, value] = kept.getValue(checkNotNull(call.path))
        val parameters = ByteArray(TransferKey.PARAMETER_BYTES)
        random.nextBytes(parameters)
        reply(call) {
            align(PAIR)
            string("$ROOT/session/1")
            bytes(parameters)
            bytes(checkNotNull(key).encrypted(value, parameters))
            string("application/octet-stream")
        }
    }

    private fun DbusMock.create(call: DbusMessage, reader: DbusReader) {
        val attributes = attributesOf(reader)
        reader.align(PAIR)
        val _ = reader.string()
        val parameters = reader.bytes()
        val value = checkNotNull(key).decrypted(reader.bytes(), parameters)
        val known = kept.entries.firstOrNull { [_, item] -> item.first == attributes }?.key
        val path = known ?: "$COLLECTION/${kept.size + 1}"
        kept[path] = attributes to value
        reply(call) {
            string(path)
            string(NOTHING)
        }
    }

    private fun attributesOf(reader: DbusReader): Map<String, String> {
        val _ = reader.int()
        reader.align(PAIR)
        val _ = reader.string()
        val _ = reader.signature()
        val _ = reader.string()
        reader.align(PAIR)
        val _ = reader.string()
        val _ = reader.signature()
        return reader.pairs()
    }
}
