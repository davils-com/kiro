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

internal const val LOGIN: String = "$ROOT/collection/login"

internal const val OTHER: String = "$ROOT/collection/other"

private const val PROMPT: String = "$ROOT/prompt/1"

private const val NOTHING: String = "/"

private const val PAIR: Int = 8

internal class SecretServiceMock(
    private val hasService: Boolean = true,
    private val isRunning: Boolean = false,
    private val hasCollection: Boolean = true,
    isLocked: Boolean = false,
    var isDismissing: Boolean = false,
    private val peer: ByteArray? = null,
    private val isSilent: Boolean = false,
    private val isConfused: Boolean = false,
    private val refusal: String? = null,
    private val isForged: Boolean = false,
) {
    private val random: SecureRandom = SecureRandom()
    private val kept: MutableMap<String, Item> = linkedMapOf()
    private val locked: MutableSet<String> = mutableSetOf()
    private var requested: List<String> = emptyList()
    private var forgotten: Map<String, Item> = emptyMap()
    private var changes: Long = 0
    private var key: TransferKey? = null

    var standard: String = LOGIN

    var isNaming: Boolean = true

    var isSearching: Boolean = false

    var isConfirming: Boolean = false

    var isLeaving: Boolean = false

    val paths: Set<String> get() = kept.keys

    val bus: DbusMock = DbusMock { call -> answer(call) }

    val prompts: Int get() = bus.callsOf("Prompt").size

    init {
        if (isLocked) lock(LOGIN)
    }

    fun lock(collection: String) {
        locked += collection
    }

    fun unlock(collection: String) {
        locked -= collection
    }

    fun duplicate(collection: String) {
        val items = kept.toMap()
        items.forEach { [path, item] -> kept["$collection/${path.substringAfterLast('/')}"] = item }
    }

    fun repeatLast() {
        val [path, item] = kept.entries.last()
        kept["$path-again"] = Item(attributes = item.attributes, value = item.value, modified = item.modified + 1)
    }

    fun forget(collection: String) {
        forgotten = kept.filterKeys { path -> isIn(path, collection) }
        kept -= forgotten.keys
    }

    fun restore() {
        val items = forgotten + kept
        kept.clear()
        kept += items
    }

    private fun DbusMock.answer(call: DbusMessage) {
        val reader = call.reader()
        when (call.member) {
            "Hello", "AddMatch" -> reply(call)
            "NameHasOwner", "StartServiceByName" -> start(call)
            "GetNameOwner" -> reply(call) { string(":1.7") }
            "OpenSession" -> session(call, reader)
            "ReadAlias" -> reply(call) { string(standard.takeIf { hasCollection } ?: NOTHING) }
            "SearchItems" -> search(call, reader)
            "Unlock" -> unlock(call, reader)
            "Prompt" -> prompt(call)
            "GetSecret" -> secret(call)
            "CreateItem" -> create(call, reader)
            "Delete" -> delete(call)
            "Get" -> property(call, reader)
        }
    }

    private fun DbusMock.start(call: DbusMessage) {
        if (call.member == "NameHasOwner") return reply(call) { boolean(isRunning) }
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
        if (isSearching) return
        val wanted = reader.pairs()
        val found = kept.filterValues { item -> item.attributes == wanted }.keys
        val [closed, open] = found.partition(::isClosed)
        reply(call) {
            strings(open)
            strings(closed.takeIf { isNaming }.orEmpty())
        }
    }

    private fun DbusMock.unlock(call: DbusMessage, reader: DbusReader) {
        val [closed, open] = reader.strings().partition(::isClosed)
        requested = closed
        reply(call) {
            strings(open)
            string(PROMPT.takeIf { closed.isNotEmpty() } ?: NOTHING)
        }
    }

    private fun DbusMock.property(call: DbusMessage, reader: DbusReader) {
        val path = checkNotNull(call.path)
        val _ = reader.string()
        val name = reader.string()
        val isHidden = path in locked && !isNaming
        val items = kept.keys.filter { item -> isIn(path = item, collection = path) }
        reply(call) {
            when (name) {
                "Collections" -> variant("ao") { strings(listOf(LOGIN, OTHER)) }
                "Items" -> variant("ao") { strings(items.takeUnless { isHidden }.orEmpty()) }
                "Locked" -> variant("b") { boolean(path in locked) }
                "Modified" -> variant("t") { long(kept.getValue(path).modified) }
            }
        }
    }

    private fun isClosed(path: String): Boolean = locked.any { collection -> isIn("$path/", collection) }

    private fun isIn(path: String, collection: String): Boolean = path.startsWith("$collection/")

    private fun DbusMock.prompt(call: DbusMessage) {
        reply(call)
        if (isLeaving) return close()
        if (!isDismissing) locked.removeAll { collection -> requested.any { path -> path.startsWith(collection) } }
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
        val value = kept.getValue(checkNotNull(call.path)).value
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
        val collection = checkNotNull(call.path)
        val known = kept.entries.firstOrNull { [path, item] ->
            isIn(path, collection) && item.attributes == attributes
        }
        changes += 1
        val path = known?.key ?: "$collection/$changes"
        kept[path] = Item(attributes = attributes, value = value, modified = changes)
        reply(call) {
            string(path.takeUnless { isConfirming } ?: NOTHING)
            string(PROMPT.takeIf { isConfirming } ?: NOTHING)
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

    private class Item(val attributes: Map<String, String>, val value: ByteArray, val modified: Long)
}
