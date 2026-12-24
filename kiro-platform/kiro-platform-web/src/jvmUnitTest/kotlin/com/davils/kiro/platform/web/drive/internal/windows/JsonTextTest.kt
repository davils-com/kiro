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

package com.davils.kiro.platform.web.drive.internal.windows

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

private const val TOO_DEEP: Int = 40
private const val MINUS_FIFTEEN: Double = -15.0

class JsonTextTest : FunSpec({
    context("every kind of value is read") {
        withData(
            nameFn = { [written, _] -> written },
            "null" to null,
            " true " to true,
            "-1.5e1" to MINUS_FIFTEEN,
            "[]" to emptyList<Any?>(),
            "{}" to emptyMap<String, Any?>(),
            """[1, [false], {"a" : "b"}]""" to listOf(1.0, listOf(false), mapOf("a" to "b")),
            """{"a":{"b":null},"c":[ ]}""" to mapOf("a" to mapOf("b" to null), "c" to emptyList<Any?>()),
            """"\"\\\/"""" to """"\/""",
            """"\b\f\n\r\t\u00e4\uD83D\uDE00"""" to "\b\u000C\n\r\t\u00e4\uD83D\uDE00",
        ) { [written, expected] -> JsonText(written).read() shouldBe expected }
    }

    context("anything else is refused") {
        withData(
            nameFn = { written -> "'$written'" },
            ts = listOf(
                "",
                "{",
                "[1",
                "[1 2]",
                """{"a" 1}""",
                """{a:1}""",
                "\"open",
                """"\x"""",
                """"\u12"""",
                "1 2",
                "wrong",
                "[".repeat(TOO_DEEP),
            ),
        ) { written -> shouldThrow<Exception> { JsonText(written).read() } }
    }
})
