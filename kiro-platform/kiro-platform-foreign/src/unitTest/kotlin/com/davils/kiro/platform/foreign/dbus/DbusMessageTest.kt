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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.nio.ByteOrder

private fun bytesOf(text: String): ByteArray = text.filterNot(Char::isWhitespace).hexToByteArray()

private const val SERIAL: Int = 7

private const val ALIGNMENT: Int = 8

private const val FRACTION_TWICE: Double = 3.0

class DbusMessageTest : FunSpec({
    context("a message") {
        test("is written byte for byte as the specification says") {
            val call = DbusCall(destination = "a.b", path = "/a", interfaceName = "a.b", member = "Hi")

            val expected = listOf(
                "6c 01 00 01  00000000  01000000  3c000000",
                "01 01 6f 00  02000000  2f61 00  0000000000",
                "02 01 73 00  03000000  612e62 00  00000000",
                "03 01 73 00  02000000  4869 00  0000000000",
                "06 01 73 00  03000000  612e62 00  00000000",
            )
            call.message(serial = 1).encoded() shouldBe bytesOf(expected.joinToString(separator = ""))
        }

        test("is read as it was written") {
            val call = DbusCall(
                destination = "a.b",
                path = "/a",
                interfaceName = "a.b",
                member = "Hi",
                signature = "sasa{sv}",
            ) {
                string("ä")
                strings(listOf("x", "", "yz"))
                dictionary(mapOf("k" to ("s" to { string("v") })))
            }
            val bytes = call.message(serial = SERIAL).encoded()
            val prefix = bytes.copyOf(DbusMessage.PREFIX)

            DbusMessage.PREFIX + DbusMessage.remainderOf(prefix) shouldBe bytes.size
            val message = DbusMessage.decoded(bytes)
            message.serial shouldBe SERIAL
            message.member shouldBe "Hi"
            message.path shouldBe "/a"
            message.interfaceName shouldBe "a.b"
            message.signature shouldBe "sasa{sv}"
            message.sender shouldBe null
            message.replyTo shouldBe null
            "$message" shouldBe "DbusMessage(type=1)"
            val reader = message.reader()
            reader.string() shouldBe "ä"
            reader.strings() shouldBe listOf("x", "", "yz")
        }
    }

    context("a dictionary of texts") {
        test("is read as it was written") {
            val entries = mapOf("a" to "1", "long key" to "ä", "" to "")
            val writer = DbusWriter()
            writer.byte(1)
            writer.pairs(entries)
            val reader = DbusReader(bytes = writer.toByteArray(), order = ByteOrder.LITTLE_ENDIAN)
            val _ = reader.byte()

            reader.pairs() shouldBe entries
        }
    }

    context("a value with its type") {
        test("is read when the type is known") {
            val writer = DbusWriter()
            writer.variant("b") { boolean(true) }
            writer.variant("v") { variant("s") { string("deep") } }
            writer.variant("i") { int(SERIAL) }
            writer.variant("x") { long(SERIAL.toLong()) }
            val reader = DbusReader(bytes = writer.toByteArray(), order = ByteOrder.LITTLE_ENDIAN)

            List(size = 4) { reader.value() } shouldBe listOf(true, "deep", SERIAL, SERIAL.toLong())
        }

        test("is refused when it is nested without an end") {
            val writer = DbusWriter()
            repeat(ALIGNMENT) { writer.signature("v") }
            val reader = DbusReader(bytes = writer.toByteArray(), order = ByteOrder.LITTLE_ENDIAN)

            shouldThrow<DbusException> { reader.value() }
        }

        test("is a number with a fraction") {
            val writer = DbusWriter()
            writer.variant("d") {
                align(ALIGNMENT)
                raw(bytesOf("000000000000f83f"))
            }
            val reader = DbusReader(bytes = writer.toByteArray(), order = ByteOrder.LITTLE_ENDIAN)

            val found = reader.value() as? Double
            found?.times(2) shouldBe FRACTION_TWICE
        }
    }

    context("a broken message") {
        test("is refused") {
            val tooLong = DbusReader(bytes = bytesOf("ff000000 61"), order = ByteOrder.LITTLE_ENDIAN)
            val endless = DbusReader(bytes = bytesOf("ffffffff 61"), order = ByteOrder.LITTLE_ENDIAN)
            val tooShort = DbusReader(bytes = bytesOf("61"), order = ByteOrder.LITTLE_ENDIAN)
            val unknown = DbusReader(bytes = bytesOf("08000000 00000000 01 01 78 00"), order = ByteOrder.LITTLE_ENDIAN)
            val huge = bytesOf("6c 02 00 01 ffffff7f 01000000 00000000")
            val _ = tooShort.byte()

            shouldThrow<DbusException> { tooLong.string() }
            shouldThrow<DbusException> { endless.bytes() }
            shouldThrow<DbusException> { tooShort.align(ALIGNMENT) }
            shouldThrow<DbusException> { unknown.fields() }
            shouldThrow<DbusException> { DbusMessage.remainderOf(ByteArray(DbusMessage.PREFIX)) }
            shouldThrow<DbusException> { DbusMessage.remainderOf(huge) }
        }

        test("has a big endian twin that is read") {
            val prefix = bytesOf("42 02 00 01 00000000 00000001 00000008")
            DbusMessage.remainderOf(prefix) shouldBe ALIGNMENT
            val reply = DbusMessage.decoded(prefix + bytesOf("05 01 75 00 00000009"))
            reply.replyTo shouldBe SERIAL + 2
        }
    }
})
