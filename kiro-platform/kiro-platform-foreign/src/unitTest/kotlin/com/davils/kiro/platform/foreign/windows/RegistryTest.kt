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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val KEY: String = """Software\Davils\Kiro"""

private const val NUMBER: Int = -2

private const val LETTER: Byte = 0x61

private const val UNKNOWN_TYPE: Int = 7

private const val POLICY: String = "Policy"

private const val START: String = "Start"

private const val NAME: String = "n"

private const val PARTS: Int = 300

class RegistryTest : FunSpec({
    context("a value") {
        test("is encoded and decoded as the registry stores it") {
            val values = listOf(
                RegistryValue.Text("ä b"),
                RegistryValue.Number(NUMBER),
                RegistryValue.Binary(byteArrayOf(1, 0)),
            )

            values.forEach { value ->
                val [type, bytes] = RegistryFormat.encoded(value)
                RegistryFormat.decoded(type, bytes) shouldBe value
            }
            RegistryFormat.encoded(RegistryValue.Text("a")).second.toList() shouldBe listOf<Byte>(LETTER, 0, 0, 0)
            val expandable = "a%".toByteArray(Charsets.UTF_16LE)
            RegistryFormat.decoded(RegistryFormat.EXPANDABLE_TEXT, expandable) shouldBe RegistryValue.Text("a%")
        }

        test("shows its kind and size only") {
            val bytes = byteArrayOf(1, 2)
            val binary = RegistryValue.Binary(bytes)
            bytes[0] = LETTER

            "${RegistryValue.Text("secret")}" shouldBe "Text(length=6)"
            "${RegistryValue.Number(1)}" shouldBe "Number"
            "$binary" shouldBe "Binary(size=2)"
            binary.bytes.toList() shouldBe listOf<Byte>(1, 2)
            binary.hashCode() shouldBe RegistryValue.Binary(byteArrayOf(1, 2)).hashCode()
            RegistryValue.Number(1).hashCode() shouldBe 1
            RegistryValue.Text("a").hashCode() shouldBe "a".hashCode()
            RegistryValue.Text("a") shouldNotBe RegistryValue.Number(1)
            RegistryValue.Number(1) shouldNotBe RegistryValue.Text("a")
            binary shouldNotBe RegistryValue.Text("a")
        }

        test("is refused when it breaks the format") {
            val tooLarge = ByteArray(RegistryFormat.MAX_DATA + 1)

            shouldThrow<IllegalArgumentException> { RegistryFormat.encoded(RegistryValue.Text("a\u0000b")) }
            shouldThrow<IllegalArgumentException> { RegistryFormat.encoded(RegistryValue.Binary(tooLarge)) }
            shouldThrow<IllegalStateException> { RegistryFormat.decoded(RegistryFormat.TEXT, byteArrayOf(LETTER)) }
            shouldThrow<IllegalStateException> {
                RegistryFormat.decoded(RegistryFormat.TEXT, "a\u0000b".toByteArray(Charsets.UTF_16LE))
            }
            shouldThrow<IllegalStateException> { RegistryFormat.decoded(RegistryFormat.NUMBER, byteArrayOf(1)) }
            shouldThrow<IllegalStateException> { RegistryFormat.decoded(UNKNOWN_TYPE, byteArrayOf()) }
            shouldThrow<IllegalStateException> { RegistryFormat.decoded(RegistryFormat.BINARY, tooLarge) }
        }
    }

    context("a key and a name") {
        test("are refused when they break their bounds") {
            val keys = listOf(
                "",
                """a\\b""",
                "a\u0000",
                "a".repeat(RegistryFormat.MAX_KEY_PART + 1),
                """a\""".repeat(PARTS),
            )

            keys.forEach { key ->
                shouldThrow<IllegalArgumentException> { RegistryFormat.check(key = key, name = NAME) }
            }
            shouldThrow<IllegalArgumentException> { RegistryFormat.check(key = KEY, name = "a\u0000") }
            shouldThrow<IllegalArgumentException> {
                RegistryFormat.check(key = KEY, name = "a".repeat(RegistryFormat.MAX_NAME + 1))
            }
            RegistryFormat.check(key = KEY, name = "")
        }
    }

    context("a registry in memory") {
        test("writes below the current user and reads every root") {
            val registry = FakeRegistry()
            registry.put(root = RegistryRoot.LocalMachine, key = KEY, name = POLICY, value = RegistryValue.Number(1))
            registry.write(key = KEY, name = START, value = RegistryValue.Text("kiro"))

            registry.read(root = RegistryRoot.CurrentUser, key = KEY.uppercase(), name = "start") shouldBe
                RegistryValue.Text("kiro")
            registry.read(root = RegistryRoot.LocalMachine, key = KEY, name = POLICY) shouldBe RegistryValue.Number(1)
            registry.read(root = RegistryRoot.CurrentUser, key = KEY, name = POLICY) shouldBe null
            registry.delete(key = KEY, name = POLICY) shouldBe false
            registry.delete(key = KEY, name = START) shouldBe true
            "$registry" shouldBe "FakeRegistry(values=1)"
            RegistryRoot.CurrentUser.handle shouldBe Int.MIN_VALUE + 1
        }

        test("refuses everything when it is told to") {
            val registry = FakeRegistry()
            registry.isRefusing = true

            shouldThrow<IllegalStateException> {
                registry.read(root = RegistryRoot.CurrentUser, key = KEY, name = NAME)
            }
            shouldThrow<IllegalStateException> {
                registry.write(key = KEY, name = NAME, value = RegistryValue.Number(1))
            }
            shouldThrow<IllegalStateException> { registry.delete(key = KEY, name = NAME) }
        }
    }
})
