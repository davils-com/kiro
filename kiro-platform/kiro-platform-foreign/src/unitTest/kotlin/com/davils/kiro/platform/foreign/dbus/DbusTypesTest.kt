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

private const val SECONDS: Long = 1_766_300_000L

private const val NEGATIVE: Long = -2L

private const val HALF: Double = 0.5

private const val SHORT: Int = 0xFFFE

private const val BYTE_MASK: Int = 0xFF

private const val BYTE_BITS: Int = 8

private const val STATE: Int = 70

private const val WHAT: Int = 3

private const val ALIGNMENT: Int = 8

private const val SHORT_ALIGNMENT: Int = 2

private const val INT_ALIGNMENT: Int = 4

private const val UNKNOWN_FIELD: Int = 42

private const val TOO_MANY_FDS: Int = 300

private const val TOO_LONG: Int = 256

private const val TOO_DEEP: Int = 40

private const val PROPERTIES: String = "a{sv}"

private const val FAILED: String = "org.freedesktop.DBus.Error.Failed"

private fun readerOf(write: DbusWriter.() -> Unit): DbusReader {
    val writer = DbusWriter().apply(write)
    return DbusReader(bytes = writer.toByteArray(), order = ByteOrder.LITTLE_ENDIAN)
}

private fun DbusWriter.nested(levels: Int) {
    if (levels == 0) return variant("au") { array(INT_ALIGNMENT) { int(1) } }
    array(INT_ALIGNMENT) { nested(levels - 1) }
}

@Suppress("MissingUseCall")
private fun fdsOf(vararg numbers: Int): List<UnixFd> = numbers.map { number -> UnixFd(number) {} }

class DbusTypesTest : FunSpec({
    context("the values of logind and NetworkManager") {
        test("are read as they were written") {
            val reader = readerOf {
                byte(1)
                string("/org/freedesktop/login1/session/_31")
                long(SECONDS)
                long(NEGATIVE)
                fd(2)
                double(HALF)
                struct {
                    string("sleep")
                    int(WHAT)
                }
                dictionary(mapOf("State" to ("u" to { int(STATE) }), "Path" to ("o" to { string("/a") })))
            }
            val _ = reader.byte()

            reader.read("o") shouldBe "/org/freedesktop/login1/session/_31"
            reader.read("t") shouldBe SECONDS
            reader.long() shouldBe NEGATIVE
            reader.read("h") shouldBe 2
            reader.read("d") shouldBe HALF
            reader.struct { string() to int() } shouldBe ("sleep" to WHAT)
            reader.variants() shouldBe mapOf("State" to STATE, "Path" to "/a")
        }

        test("are read in any nesting of containers") {
            val reader = readerOf {
                array(ALIGNMENT) {
                    struct {
                        string("a")
                        variant("ay") { bytes(byteArrayOf(1, 2)) }
                    }
                }
                array(ALIGNMENT) {
                    align(ALIGNMENT)
                    int(1)
                    variant("aq") {
                        array(SHORT_ALIGNMENT) {
                            byte(SHORT and BYTE_MASK)
                            byte(SHORT shr BYTE_BITS)
                        }
                    }
                }
                variant("(bn)") {
                    struct {
                        boolean(false)
                        byte(BYTE_MASK)
                        byte(BYTE_MASK)
                    }
                }
                variant("g") { signature(PROPERTIES) }
            }

            val structs = checkNotNull(reader.read("a(sv)")) as List<*>
            val struct = checkNotNull(structs.single()) as List<*>
            val bytes = checkNotNull(struct[1]) as ByteArray
            struct[0] shouldBe "a"
            bytes.toList() shouldBe listOf<Byte>(1, 2)
            reader.read("a{uv}") shouldBe mapOf(1 to listOf(SHORT))
            reader.value() shouldBe listOf(false, -1)
            reader.value() shouldBe PROPERTIES
        }
    }

    context("a broken value") {
        test("is refused") {
            val truth = readerOf { int(2) }
            val shortArray = readerOf {
                int(WHAT + 2)
                int(1)
                int(2)
            }
            val deep = readerOf { repeat(DbusSignature.MAX_DEPTH + 2) { signature("v") } }
            val unknownType = readerOf { signature("z") }
            val notSingle = readerOf { signature("ss") }
            val unended = readerOf {
                int(1)
                byte('a'.code)
                byte(1)
            }

            shouldThrow<DbusException> { truth.read("b") }
            shouldThrow<DbusException> { shortArray.read("au") }
            shouldThrow<DbusException> { deep.value() }
            shouldThrow<DbusException> { unknownType.value() }
            shouldThrow<DbusException> { notSingle.value() }
            shouldThrow<DbusException> { readerOf {}.read("ss") }
            shouldThrow<DbusException> { readerOf {}.byte() }
            shouldThrow<DbusException> { readerOf { int(1) }.read("t") }
            shouldThrow<DbusException> { unended.string() }
            val deepArrays = readerOf { nested(DbusSignature.MAX_DEPTH - 1) }
            val manyVariants = readerOf {
                repeat(DbusSignature.MAX_DEPTH) { signature("v") }
                signature("u")
                int(1)
            }
            shouldThrow<DbusException> { deepArrays.read("a".repeat(DbusSignature.MAX_DEPTH - 1) + "v") }
            shouldThrow<DbusException> { manyVariants.value() }
        }
    }

    context("the header") {
        test("keeps the name of an error and skips fields it does not know") {
            val reader = readerOf {
                array(ALIGNMENT) {
                    align(ALIGNMENT)
                    byte(DbusMessage.ERROR_NAME)
                    variant("s") { string(FAILED) }
                    align(ALIGNMENT)
                    byte(UNKNOWN_FIELD)
                    variant("at") { array(ALIGNMENT) { long(1) } }
                }
            }

            reader.fields() shouldBe mapOf(DbusMessage.ERROR_NAME to FAILED)
        }

        test("refuses a field without one complete type") {
            val reader = readerOf {
                array(ALIGNMENT) {
                    align(ALIGNMENT)
                    byte(UNKNOWN_FIELD)
                    variant("ss") {
                        string("a")
                        string("b")
                    }
                }
            }

            shouldThrow<DbusException> { reader.fields() }
        }

        test("refuses a known field of another type") {
            val reader = readerOf {
                array(ALIGNMENT) {
                    align(ALIGNMENT)
                    byte(DbusMessage.PATH)
                    variant("s") { string("/a") }
                }
            }

            shouldThrow<DbusException> { reader.fields() }
        }

        test("names its descriptors") {
            val fields = mapOf(DbusMessage.REPLY_SERIAL to 1, DbusMessage.UNIX_FDS to 2)
            val bytes = DbusMessage(type = DbusMessage.REPLY, serial = 1, fields = fields).encoded()
            val tooMany = mapOf(DbusMessage.UNIX_FDS to TOO_MANY_FDS)
            val huge = DbusMessage(type = DbusMessage.REPLY, serial = 1, fields = tooMany).encoded()
            val message = DbusMessage.decoded(bytes, fdsOf(1, 2))

            DbusMessage.fdsOf(bytes) shouldBe 2
            shouldThrow<DbusException> { DbusMessage.decoded(bytes) }
            shouldThrow<DbusException> { DbusMessage.fdsOf(huge) }
            message.unixFds shouldBe 2
            message.closeFds()
        }
    }

    context("a signature") {
        test("is split into its complete types") {
            DbusSignature.split("sa{sv}(uo)aay") shouldBe listOf("s", PROPERTIES, "(uo)", "aay")
            DbusSignature.split("") shouldBe emptyList()
            DbusSignature.isSingle("a(ia{s(v)})") shouldBe true
            DbusSignature.isSingle("") shouldBe false
            DbusSignature.alignmentOf('y') shouldBe 1
            DbusSignature.alignmentOf('n') shouldBe SHORT_ALIGNMENT
            DbusSignature.alignmentOf('s') shouldBe INT_ALIGNMENT
            DbusSignature.alignmentOf('(') shouldBe ALIGNMENT
        }

        test("is refused when it is not valid") {
            val broken = listOf(
                "a",
                "()",
                "a{vs}",
                "a{sss}",
                "(s",
                "z",
                "s".repeat(TOO_LONG),
                "a".repeat(TOO_DEEP) + "s",
            )

            broken.forEach { signature -> shouldThrow<DbusException> { DbusSignature.split(signature) } }
        }
    }
})
