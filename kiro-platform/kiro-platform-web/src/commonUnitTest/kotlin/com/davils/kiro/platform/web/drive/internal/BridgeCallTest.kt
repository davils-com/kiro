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

package com.davils.kiro.platform.web.drive.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val LONG_ID: Int = 17
private const val LONG_NAME: Int = 101
private const val SHOWN: Int = 12

private fun written(vararg lines: String): String = lines.joinToString("\n")

class BridgeCallTest : FunSpec({
    test("a call has a number, a name and any text") {
        val call = BridgeCall.parse(written("7", "save", "a", "b", ""))

        call?.id shouldBe "7"
        call?.name shouldBe "save"
        call?.text shouldBe "a\nb\n"
        BridgeCall.parse("\nsave\n")?.id shouldBe ""
    }

    listOf(
        "",
        "7",
        written("7", "save"),
        written("x", "save", ""),
        written("7", "", "text"),
        written("1".repeat(LONG_ID), "save", ""),
        written("7", "n".repeat(LONG_NAME), ""),
    ).forEach { text ->
        test("'${text.take(SHOWN)}' is no call") {
            BridgeCall.parse(text).shouldBeNull()
        }
    }

    test("a call has an end") {
        BridgeCall.parse("1\nsave\n${"a".repeat(BridgeCall.LONGEST)}").shouldBeNull()
    }

    test("a text cannot leave its quotes") {
        val quoted = ScriptText.quoted(listOf('"', "</script>", '\\', '\n', '\u2028', 'ü').joinToString(""))
        val inside = quoted.removeSurrounding("\"")

        inside.all { letter -> letter in ' '..'~' && letter != '"' } shouldBe true
        quoted shouldNotContain "</script>"
        ScriptText.quoted("a b") shouldBe """"a b""""
    }
})
