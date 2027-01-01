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

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusReader
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import java.security.SecureRandom
import kotlin.time.Duration

private const val BUS: String = "org.freedesktop.DBus"

private const val NAME: String = "org.freedesktop.secrets"

private const val ROOT: String = "/org/freedesktop/secrets"

private const val SERVICE: String = "org.freedesktop.Secret.Service"

private const val COLLECTION: String = "org.freedesktop.Secret.Collection"

private const val ITEM: String = "org.freedesktop.Secret.Item"

private const val PROMPT: String = "org.freedesktop.Secret.Prompt"

private const val PROPERTIES: String = "org.freedesktop.DBus.Properties"

private const val RULE: String = "type='signal',sender='$NAME',interface='$PROMPT',member='Completed'"

private const val NOTHING: String = "/"

private const val PAIR: Int = 8

private val absences: Set<String> = setOf(
    "org.freedesktop.DBus.Error.ServiceUnknown",
    "org.freedesktop.DBus.Error.NameHasNoOwner",
)

internal class SecretServiceClient(
    private val connection: DbusConnection,
    private val random: SecureRandom,
    private val timeout: Duration,
    private val promptTimeout: Duration,
) {
    private val completed: Channel<DbusMessage> = Channel(Channel.BUFFERED)
    private var session: String = NOTHING
    private var owner: String? = null
    private var key: TransferKey? = null

    fun heard(signal: DbusMessage) {
        if (signal.member == "Completed") {
            val _ = completed.trySend(signal)
        }
    }

    fun ended() {
        val _ = completed.close()
    }

    suspend fun begin() {
        bus(member = "Hello")
        val running = bus(member = "NameHasOwner", signature = "s") { string(NAME) }
        if (running.reader().int() == 0) {
            bus(member = "StartServiceByName", signature = "su") {
                string(NAME)
                int(0)
            }
        }
        bus(member = "AddMatch", signature = "s") { string(RULE) }
        val named = bus(member = "GetNameOwner", signature = "s") { string(NAME) }
        owner = named.reader().string()
        val offer = TransferKey.Offer(random)
        val answer = service(member = "OpenSession", signature = "sv") {
            string(TransferKey.ALGORITHM)
            variant("ay") { bytes(offer.publicKey) }
        }
        if (answer.signature() != "ay") refuse(KeychainFailure.Unavailable)
        key = offer.agreed(answer.bytes())
        session = answer.string()
    }

    suspend fun read(entry: KeychainEntry): ByteArray? {
        val home = standardCollection()
        val item = newestOf(itemsOf(entry, home))
        if (item == null) {
            if (home == null) refuse(KeychainFailure.Absent)
            return null
        }
        val _ = isUnlocked(item)
        val answer = called(path = item, interfaceName = ITEM, member = "GetSecret", signature = "o") {
            string(session)
        }
        answer.align(PAIR)
        val _ = answer.string()
        val parameters = answer.bytes()
        val value = answer.bytes()
        return checkNotNull(key) { CLOSED }.decrypted(value = value, parameters = parameters)
    }

    suspend fun write(entry: KeychainEntry, value: ByteArray) {
        val home = standardCollection()
        val items = itemsOf(entry, home)
        val newest = newestOf(items)
        val collection = newest?.substringBeforeLast('/') ?: home ?: refuse(KeychainFailure.Absent)
        val _ = isUnlocked(collection)
        val parameters = ByteArray(TransferKey.PARAMETER_BYTES)
        random.nextBytes(parameters)
        val encrypted = checkNotNull(key) { CLOSED }.encrypted(value = value, parameters = parameters)
        val answer = called(
            path = collection,
            interfaceName = COLLECTION,
            member = "CreateItem",
            signature = "a{sv}(oayays)b",
        ) {
            dictionary(propertiesOf(entry))
            align(PAIR)
            string(session)
            bytes(parameters)
            bytes(encrypted)
            string("application/octet-stream")
            boolean(true)
        }
        val item = answer.string()
        val prompt = answer.string()
        if (item == NOTHING) confirmed(prompt)
        val written = item.takeUnless { path -> path == NOTHING } ?: newestOf(itemsOf(entry, home))
        if (written != null) items.filter { former -> former != written }.forEach { former -> remove(former) }
    }

    suspend fun delete(entry: KeychainEntry) {
        itemsOf(entry, standardCollection()).forEach { item -> remove(item) }
    }

    suspend fun isHiding(): Boolean {
        val collections = pathsOf(path = ROOT, interfaceName = SERVICE, name = "Collections")
        return collections.any { collection ->
            val isLocked = property(path = collection, interfaceName = COLLECTION, name = "Locked") == true
            isLocked && pathsOf(path = collection, interfaceName = COLLECTION, name = "Items").isEmpty()
        }
    }

    fun wipe() {
        key?.wipe()
        key = null
    }

    private suspend fun remove(item: String) {
        val answer = called(path = item, interfaceName = ITEM, member = "Delete")
        confirmed(answer.string())
    }

    private suspend fun itemsOf(entry: KeychainEntry, home: String?): List<String> {
        val found = search(entry)
        if (home == null) return found
        val isAt = { item: String -> item.startsWith("$home/") }
        val isComplete = found.any(isAt) || isUnlocked(home)
        val items = found.takeIf { isComplete } ?: search(entry)
        return items.sortedByDescending(isAt)
    }

    private suspend fun search(entry: KeychainEntry): List<String> {
        val call = callOf(path = ROOT, interfaceName = SERVICE, member = "SearchItems", signature = "a{ss}") {
            pairs(attributesOf(entry))
        }
        val answer = withTimeoutOrNull(promptTimeout) { connection.answer(call) } ?: refuse(KeychainFailure.Locked)
        if (answer.type != DbusMessage.REPLY) refuse(KeychainFailure.Unavailable)
        val reader = answer.reader()
        return reader.strings() + reader.strings()
    }

    private suspend fun newestOf(items: List<String>): String? {
        if (items.size <= 1) return items.firstOrNull()
        val changes = items.associateWith { item ->
            val _ = isUnlocked(item)
            property(path = item, interfaceName = ITEM, name = "Modified") as? Long ?: 0L
        }
        return items.maxByOrNull { item -> changes.getValue(item) }
    }

    private suspend fun standardCollection(): String? {
        val answer = service(member = "ReadAlias", signature = "s") { string("default") }
        return answer.string().takeUnless { path -> path == NOTHING }
    }

    private suspend fun isUnlocked(path: String): Boolean {
        val answer = service(member = "Unlock", signature = "ao") { strings(listOf(path)) }
        val isOpen = path in answer.strings()
        if (!isOpen) confirmed(answer.string(), KeychainFailure.Locked)
        return isOpen
    }

    private suspend fun property(path: String, interfaceName: String, name: String): Any? {
        val answer = called(path = path, interfaceName = PROPERTIES, member = "Get", signature = "ss") {
            string(interfaceName)
            string(name)
        }
        return answer.value()
    }

    private suspend fun pathsOf(path: String, interfaceName: String, name: String): List<String> {
        val found = property(path = path, interfaceName = interfaceName, name = name) as? List<*>
        return found.orEmpty().filterIsInstance<String>()
    }

    private suspend fun confirmed(prompt: String, failure: KeychainFailure = KeychainFailure.Denied) {
        if (prompt == NOTHING) return
        val _ = called(path = prompt, interfaceName = PROMPT, member = "Prompt", signature = "s") { string("") }
        val answer = withTimeoutOrNull(promptTimeout) { answerTo(prompt) }
        val isDismissed = answer?.run { reader().int() != 0 } ?: true
        if (isDismissed) refuse(failure)
    }

    private tailrec suspend fun answerTo(prompt: String): DbusMessage {
        val signal = completed.receive()
        val isAnswer = signal.path == prompt && signal.sender == owner && signal.interfaceName == PROMPT
        if (isAnswer) return signal
        return answerTo(prompt)
    }

    private fun propertiesOf(entry: KeychainEntry): Map<String, Pair<String, DbusWriter.() -> Unit>> = mapOf(
        "$ITEM.Label" to ("s" to { string(entry.service) }),
        "$ITEM.Attributes" to ("a{ss}" to { pairs(attributesOf(entry)) }),
    )

    private fun attributesOf(entry: KeychainEntry): Map<String, String> = mapOf(
        "xdg:schema" to "com.davils.kiro.Secret",
        "service" to entry.service,
        "account" to entry.account,
    )

    private suspend fun bus(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusMessage {
        val call = DbusCall(
            destination = BUS,
            path = "/org/freedesktop/DBus",
            interfaceName = BUS,
            member = member,
            signature = signature,
            write = write,
        )
        val answer = withTimeoutOrNull(timeout) { connection.answer(call) } ?: refuse(KeychainFailure.Unavailable)
        if (answer.type == DbusMessage.REPLY) return answer
        val isAbsent = answer.errorName in absences
        refuse(KeychainFailure.Absent.takeIf { isAbsent } ?: KeychainFailure.Unavailable)
    }

    private suspend fun service(member: String, signature: String, write: DbusWriter.() -> Unit): DbusReader =
        called(path = ROOT, interfaceName = SERVICE, member = member, signature = signature, write = write)

    private suspend fun called(
        path: String,
        interfaceName: String,
        member: String,
        signature: String = "",
        write: DbusWriter.() -> Unit = {},
    ): DbusReader {
        val call = callOf(
            path = path,
            interfaceName = interfaceName,
            member = member,
            signature = signature,
            write = write,
        )
        val answer = withTimeoutOrNull(timeout) { connection.call(call) } ?: refuse(KeychainFailure.Unavailable)
        return answer.reader()
    }

    private fun callOf(
        path: String,
        interfaceName: String,
        member: String,
        signature: String,
        write: DbusWriter.() -> Unit,
    ): DbusCall = DbusCall(
        destination = NAME,
        path = path,
        interfaceName = interfaceName,
        member = member,
        signature = signature,
        write = write,
    )

    private fun refuse(failure: KeychainFailure): Nothing = throw SecretServiceRefusal(failure)

    private companion object {
        const val CLOSED: String = "The session with the Secret Service is not open"
    }
}
