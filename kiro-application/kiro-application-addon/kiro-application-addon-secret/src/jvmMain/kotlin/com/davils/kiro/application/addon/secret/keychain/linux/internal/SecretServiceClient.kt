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

    suspend fun begin() {
        bus(member = "Hello")
        bus(member = "StartServiceByName", signature = "su") {
            string(NAME)
            int(0)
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
        val item = found(entry)
        if (item == null) {
            val _ = defaultCollection()
            return null
        }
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
        val collection = defaultCollection()
        unlock(collection)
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
    }

    suspend fun delete(entry: KeychainEntry) {
        val item = found(entry) ?: return
        val answer = called(path = item, interfaceName = ITEM, member = "Delete")
        confirmed(answer.string())
    }

    fun wipe() {
        key?.wipe()
        key = null
    }

    private suspend fun found(entry: KeychainEntry): String? {
        val answer = service(member = "SearchItems", signature = "a{ss}") { pairs(attributesOf(entry)) }
        val unlocked = answer.strings()
        val locked = answer.strings()
        unlocked.firstOrNull()?.let { item -> return item }
        return locked.firstOrNull()?.also { item -> unlock(item) }
    }

    private suspend fun defaultCollection(): String {
        val answer = service(member = "ReadAlias", signature = "s") { string("default") }
        return answer.string().takeUnless { path -> path == NOTHING } ?: refuse(KeychainFailure.Absent)
    }

    private suspend fun unlock(path: String) {
        val answer = service(member = "Unlock", signature = "ao") { strings(listOf(path)) }
        val unlocked = answer.strings()
        val prompt = answer.string()
        if (path !in unlocked) confirmed(prompt, KeychainFailure.Locked)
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
        val answer = connection.answer(call) ?: refuse(KeychainFailure.Unavailable)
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
        val call = DbusCall(
            destination = NAME,
            path = path,
            interfaceName = interfaceName,
            member = member,
            signature = signature,
            write = write,
        )
        val answer = connection.call(call) ?: refuse(KeychainFailure.Unavailable)
        return answer.reader()
    }

    private fun refuse(failure: KeychainFailure): Nothing = throw SecretServiceRefusal(failure)

    private companion object {
        const val CLOSED: String = "The session with the Secret Service is not open"
    }
}
