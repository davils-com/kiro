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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.Mode
import com.davils.kore.core.identity.UuidV7
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll

class ParameterTypesTest : FunSpec({
    context("numbers") {
        test("read back every value they write") {
            checkAll(Arb.int()) { value ->
                ParameterTypes.Int.decode(checkNotNull(ParameterTypes.Int.encode(value))) shouldBe value
            }
            checkAll(Arb.long()) { value ->
                ParameterTypes.Long.decode(checkNotNull(ParameterTypes.Long.encode(value))) shouldBe value
            }
        }

        test("refuse every spelling they do not write") {
            val spellings = listOf("+1", "01", "-0", " 1", "1 ", "", "1e3", "0x1", "١")
            (spellings + "2147483648").forEach { text -> ParameterTypes.Int.decode(text) shouldBe null }
            (spellings + "9223372036854775808").forEach { text -> ParameterTypes.Long.decode(text) shouldBe null }
        }
    }

    context("booleans") {
        test("read only true and false") {
            ParameterTypes.Boolean.decode("true") shouldBe true
            ParameterTypes.Boolean.decode("false") shouldBe false
            listOf("True", "1", "yes", "").forEach { text -> ParameterTypes.Boolean.decode(text) shouldBe null }
            ParameterTypes.Boolean.encode(true) shouldBe "true"
        }
    }

    context("uuids") {
        test("read only the canonical form") {
            val uuid = UuidV7.random()
            val text = checkNotNull(ParameterTypes.Uuid.encode(uuid))
            ParameterTypes.Uuid.decode(text) shouldBe uuid
            ParameterTypes.Uuid.decode(text.uppercase()) shouldBe null
            ParameterTypes.Uuid.decode(text.replace(oldValue = "-", newValue = "")) shouldBe null
            ParameterTypes.Uuid.decode("x") shouldBe null
        }
    }

    context("texts") {
        test("write and read texts up to their longest length") {
            val type = ParameterTypes.text(maxLength = 3)
            type.encode("abc") shouldBe "abc"
            type.encode("abcd") shouldBe null
            type.decode("abcd") shouldBe null
            val longest = "a".repeat(Limits.MAX_PARAMETER_LENGTH)
            ParameterTypes.Text.decode(longest) shouldBe longest
        }

        test("refuse a longest length outside its range") {
            shouldThrow<IllegalArgumentException> { ParameterTypes.text(maxLength = 0) }
            shouldThrow<IllegalArgumentException> { ParameterTypes.text(maxLength = Limits.MAX_PARAMETER_LENGTH + 1) }
        }
    }

    context("enums") {
        test("write and read the names of the constants") {
            val type = ParameterTypes.enum<Mode>()
            type.encode(Mode.Write) shouldBe "Write"
            type.decode("Read") shouldBe Mode.Read
            type.decode("read") shouldBe null
            type.valueClass shouldBe Mode::class
        }
    }

    context("custom types") {
        test("use the functions of the application") {
            val type = ParameterTypes.custom<Mode>(
                name = "mode",
                encode = { mode -> mode.name.lowercase() },
                decode = { text -> Mode.entries.firstOrNull { mode -> mode.name.lowercase() == text } },
            )
            type.encode(Mode.Read) shouldBe "read"
            type.decode("write") shouldBe Mode.Write
            type.name shouldBe "mode"
            type.toString() shouldBe "ParameterType(mode)"
        }

        test("refuse a name that breaks its rule") {
            shouldThrow<IllegalArgumentException> {
                ParameterTypes.custom<Mode>(name = "Mode", encode = { _ -> null }, decode = { _ -> null })
            }
        }
    }
})
