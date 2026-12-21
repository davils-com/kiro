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
package com.davils.kiro.application.addon.secret.document.internal

import com.davils.kiro.application.addon.secret.Limits
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.internal.VaultRefusal
import com.davils.krypt.core.SecretBytes
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

private const val ONCE: Int = 1

private fun bytesOf(size: Int, value: Byte = 1): ByteString = ByteString(ByteArray(size) { value })

private val header: VaultHeader = VaultHeader(
    vaultId = bytesOf(VaultHeader.ID_BYTES),
    protection = Protection.Keychain,
    parameters = bytesOf(2),
    revision = 7,
)

private fun written(header: VaultHeader, rest: ByteWriter.() -> Unit): ByteString {
    val writer = ByteWriter()
    writer.raw(header.encoded())
    writer.rest()
    return writer.written()
}

private fun refusalOf(block: () -> Unit): SecretFailure = shouldThrow<VaultRefusal>(block).failure

class VaultDocumentTest : FunSpec({
    context("a file of the vault") {
        test("is read as it was written") {
            val id = bytesOf(VaultHeader.ID_BYTES, value = 3)
            val document = VaultDocument(
                header = header,
                keyset = bytesOf(5),
                directory = bytesOf(6),
                values = mapOf(id to bytesOf(300)),
            )
            val read = VaultDocument.read(document.encoded())
            read.encoded() shouldBe document.encoded()
            read.header.revision shouldBe header.revision
            read.header.protection shouldBe Protection.Keychain
            read.values shouldBe document.values
        }

        test("is refused with a value twice, with too many and with a revision that cannot be") {
            val id = bytesOf(VaultHeader.ID_BYTES, value = 3)
            val twice = written(header) {
                repeat(2) { block(bytesOf(1)) }
                int(2)
                repeat(2) {
                    raw(id)
                    block(bytesOf(1))
                }
            }
            val many = written(header) {
                repeat(2) { block(bytesOf(1)) }
                int(Limits.MAX_SECRETS + ONCE)
            }
            val old = VaultHeader(
                vaultId = header.vaultId,
                protection = header.protection,
                parameters = header.parameters,
                revision = 0,
            )
            listOf(twice, many, written(old) {}).forEach { bytes ->
                refusalOf { val _ = VaultDocument.read(bytes) } shouldBe SecretFailure.Damaged
            }
        }
    }

    context("a directory") {
        test("is refused with too many entries, a wrong name and the same name twice") {
            val entry: ByteWriter.(String) -> Unit = { name ->
                block(ByteString(name.encodeToByteArray()))
                raw(bytesOf(VaultHeader.ID_BYTES))
                repeat(3) { long(1) }
                long(Long.MIN_VALUE)
            }
            val broken: List<ByteWriter.() -> Unit> = listOf(
                { int(-1) },
                {
                    int(1)
                    entry("with space")
                },
                {
                    int(2)
                    repeat(2) { entry("a") }
                },
            )
            broken.forEach { write ->
                val writer = ByteWriter()
                writer.raw(ByteArray(Directory.AUDIT_KEY_BYTES))
                writer.write()
                refusalOf { val _ = Directory.read(writer.written()) } shouldBe SecretFailure.Damaged
            }
            val empty = Directory(
                auditKey = SecretBytes.copyOf(ByteArray(Directory.AUDIT_KEY_BYTES)),
                entries = emptyMap(),
            )
            Directory.read(empty.encoded()).entries shouldBe emptyMap()
        }
    }
})
