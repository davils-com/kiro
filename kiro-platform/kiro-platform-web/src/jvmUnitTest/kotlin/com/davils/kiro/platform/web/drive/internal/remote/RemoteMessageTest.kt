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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.fixture.told
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.nio.BufferUnderflowException

private const val WHOLE: Int = -7
private const val BYTE: Int = 200
private const val QUARTER: Double = 0.25
private const val UNKNOWN: Int = 99
private const val WORDS: String = "Grüße"

class RemoteMessageTest : FunSpec({
    test("a message starts with its size and its command") {
        val message = RemoteMessage(RemoteCommand.Move).flag(true)

        message.sealed().toHexString() shouldBe "020000000501"
        val longer = message.flag(false).sealed()
        longer.toHexString() shouldBe "03000000050100"
    }

    test("what was written can be read") {
        val message = told(RemoteEvent.Asked) {
            val _ = number(WHOLE).byte(BYTE)
            val _ = decimal(QUARTER).text(WORDS)
            val _ = flag(false)
        }
        val reader = RemoteReader(message)

        RemoteEvent.of(reader.byte()) shouldBe RemoteEvent.Asked
        reader.number() shouldBe WHOLE
        reader.byte() shouldBe BYTE
        reader.decimal() shouldBe QUARTER
        reader.text() shouldBe WORDS
        reader.flag() shouldBe false
    }

    test("a text never carries the end of a text of C") {
        val reader = RemoteReader(told(RemoteEvent.Titled) { val _ = text("a\u0000b") })

        reader.byte() shouldBe RemoteEvent.Titled.code
        reader.text() shouldBe "ab"
    }

    test("a message that lies about its size is refused") {
        shouldThrow<IllegalStateException> { RemoteReader("0900000001".hexToByteArray()).text() }
        shouldThrow<IllegalStateException> { RemoteReader(byteArrayOf(-1, -1, -1, -1)).text() }
        shouldThrow<BufferUnderflowException> { RemoteReader(byteArrayOf(1)).number() }
        RemoteEvent.of(0) shouldBe null
        RemoteEvent.of(UNKNOWN) shouldBe null
    }
})
