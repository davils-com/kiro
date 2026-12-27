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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.fixture.REQUEST
import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.fixture.rejectionOf
import com.davils.kiro.application.addon.instance.fixture.valueOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

private const val PROCESS: Long = 77

private const val OTHER_PROTOCOL: Int = 9

private const val FILLER: Int = 42

private const val TRUNCATED: Int = 5

private const val VERDICT: Int = 4

private const val FORWARD: Int = 3

private const val UNKNOWN_CODE: Byte = 99

private const val MARKER_OFFSET: Int = 4

private const val UNKNOWN_MARKER: Byte = 7

private fun bytesOf(vararg values: Int): ByteString = ByteString(
    ByteArray(values.size) { index -> values[index].toByte() },
)

private fun ByteString.plus(vararg values: Int): ByteString = ByteString(toByteArray() + bytesOf(*values).toByteArray())

class WireTest : FunSpec({
    test("reads what it writes") {
        val hello = valueOf(Wire.hello(Wire.encode(Hello(protocol = 1, version = "2.0.1", processId = PROCESS))))
            .shouldNotBeNull()
        hello.version shouldBe "2.0.1"
        hello.processId shouldBe PROCESS
        valueOf(Wire.hello(Wire.encode(Hello(protocol = 1, version = "", processId = null))))?.processId shouldBe null
        valueOf(Wire.welcome(Wire.encode(Welcome(protocol = 1))))?.protocol shouldBe 1
        val forward = forwardOf(
            arguments = listOf("--a", "ü"),
            files = listOf("/f"),
            links = listOf("x:y"),
            token = "t",
        )
        val read = valueOf(Wire.forward(Wire.encode(forward), Bounds())).shouldNotBeNull()
        read.requestId shouldBe forward.requestId
        read.arguments shouldBe listOf("--a", "ü")
        read.files shouldBe listOf("/f")
        read.links shouldBe listOf("x:y")
        read.token shouldBe "t"
        valueOf(Wire.forward(Wire.encode(forwardOf()), Bounds()))?.token shouldBe null
        val rejected = valueOf(Wire.verdict(Wire.encode(Verdict(REQUEST, ForwardRejection.RateLimited))))
        rejected?.rejection shouldBe ForwardRejection.RateLimited
        valueOf(Wire.verdict(Wire.encode(Verdict(REQUEST, rejection = null))))?.rejection shouldBe null
    }

    test("reads a hello of another protocol without the rest") {
        valueOf(Wire.hello(bytesOf(1, 0, OTHER_PROTOCOL, FILLER, FILLER)))?.protocol shouldBe OTHER_PROTOCOL
    }

    test("refuses what is truncated, of another type or followed by more") {
        rejectionOf(Wire.hello(bytesOf())) shouldBe ForwardRejection.Malformed
        rejectionOf(Wire.hello(bytesOf(2, 0, 1))) shouldBe ForwardRejection.Malformed
        rejectionOf(Wire.hello(bytesOf(1, 0, 1, 0, 0))) shouldBe ForwardRejection.Malformed
        rejectionOf(Wire.welcome(Wire.encode(Welcome(1)).plus(0))) shouldBe ForwardRejection.Malformed
        val truncated = Wire.encode(Verdict(REQUEST, null)).substring(startIndex = 0, endIndex = TRUNCATED)
        rejectionOf(Wire.verdict(truncated)) shouldBe
            ForwardRejection.Malformed
        rejectionOf(Wire.verdict(bytesOf(VERDICT))) shouldBe ForwardRejection.Malformed
        val unknownCode = Wire.encode(Verdict(REQUEST, null)).toByteArray()
        unknownCode[unknownCode.size - 1] = UNKNOWN_CODE
        rejectionOf(Wire.verdict(ByteString(unknownCode))) shouldBe ForwardRejection.Malformed
        val forward = Wire.encode(forwardOf(token = "t"))
        rejectionOf(Wire.forward(forward.substring(startIndex = 0, endIndex = forward.size - 1), Bounds())) shouldBe
            ForwardRejection.Malformed
        val marker = forward.toByteArray()
        marker[marker.size - MARKER_OFFSET] = UNKNOWN_MARKER
        rejectionOf(Wire.forward(ByteString(marker), Bounds())) shouldBe ForwardRejection.Malformed
        rejectionOf(Wire.forward(bytesOf(FORWARD), Bounds())) shouldBe ForwardRejection.Malformed
    }

    test("refuses text that is no UTF-8") {
        val invalid = bytesOf(1, 0, 1, 0, 2, 0xC3, 0x28).plus(0, 0, 0, 0, 0, 0, 0, 0)
        rejectionOf(Wire.hello(invalid)) shouldBe ForwardRejection.Malformed
    }

    test("refuses more or longer texts than the bounds allow") {
        val many = Wire.encode(forwardOf(files = List(3) { _ -> "/f" }))
        rejectionOf(Wire.forward(many, Bounds(files = 2))) shouldBe ForwardRejection.TooLarge
        val long = Wire.encode(forwardOf(arguments = listOf("x".repeat(Limits.MAX_TEXT_LENGTH + 1))))
        rejectionOf(Wire.forward(long, Bounds())) shouldBe ForwardRejection.TooLarge
        val wide = Wire.encode(forwardOf(arguments = listOf("x".repeat(Limits.MAX_TEXT_LENGTH * 5))))
        rejectionOf(Wire.forward(wide, Bounds())) shouldBe ForwardRejection.TooLarge
    }

    test("shows no values") {
        forwardOf(arguments = listOf("secret"), token = "t").toString() shouldBe
            "Forward(arguments=1, files=0, links=0, token=true)"
        Hello(1, "v", 2).toString() shouldBe "Hello(protocol=1)"
        Welcome(1).toString() shouldBe "Welcome(protocol=1)"
        Verdict(REQUEST, null).toString() shouldBe "Verdict(accepted)"
        Verdict(REQUEST, ForwardRejection.TooLarge).toString() shouldBe "Verdict(TooLarge)"
        Received.Frame(REQUEST).toString() shouldBe "Frame(size=16)"
        Bounds().toString() shouldBe "Bounds(frameBytes=65536, arguments=256, files=64, links=16, forwardsPerSecond=10)"
    }
})
