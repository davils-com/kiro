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

import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.kotest.matchers.types.shouldBeInstanceOf

private fun failed(text: String, isDone: Boolean = true): Pair<WebFailureReason?, String?> {
    val failure = ChromiumDialect.answerOf(isDone = isDone, text = text).failureOrNull()
    return failure?.reason to failure?.detail
}

class ChromiumDialectTest : FunSpec({
    test("a script waits for its promise and answers as text") {
        val written = ChromiumDialect.evaluation("""return "a\nb";""")
        val read = JsonText(written).read()
        val request = read.shouldBeInstanceOf<Map<*, *>>()

        request["awaitPromise"] shouldBe true
        request["returnByValue"] shouldBe true
        request["expression"].shouldBeInstanceOf<String>() shouldContain """return "a\nb";"""
    }

    test("the value of a script is taken out of the answer") {
        val answer = ChromiumDialect.answerOf(
            isDone = true,
            text = """{"result":{"type":"string","value":"{\"a\":1}"}}""",
        )

        answer shouldBe Outcome.Success("""{"a":1}""")
    }

    test("a script that fails says why") {
        val thrown = """{"text":"Uncaught","exception":{"description":"Error: no"}}"""

        failed("""{"result":{},"exceptionDetails":$thrown}""") shouldBe (WebFailureReason.ScriptFailed to "Error: no")
        failed("""{"result":{},"exceptionDetails":{"text":"Uncaught"}}""") shouldBe
            (WebFailureReason.ScriptFailed to "Uncaught")
    }

    test("an answer nobody understands is a failure") {
        val nothing = WebFailureReason.ScriptFailed to null

        failed("wrong") shouldBe nothing
        failed("[]") shouldBe nothing
        failed("""{"result":{"value":1}}""") shouldBe nothing
        failed(text = """{"result":{"value":"1"}}""", isDone = false) shouldBe nothing
    }

    test("a message of a page is written so that every letter arrives") {
        ChromiumDialect.connect shouldContain "postMessage(stringify(text))"
        ChromiumDialect.messageOf(""""1\nheard\na\u0000b"""") shouldBe "1\nheard\na\u0000b"
        ChromiumDialect.messageOf(""""\"a\\"""") shouldBe """"a\"""
    }

    test("what is no text is no message") {
        listOf("", "heard", "1", """["a"]""", "{}", """"a""", """"a" 1""").forEach { written ->
            ChromiumDialect.messageOf(written).shouldBeNull()
        }
    }

    test("a search is written so that no text leaves it") {
        ChromiumDialect.search(text = """a");alert(1)""", isBackward = true) shouldBe
            """globalThis.find("a\u0022);alert(1)", false, true, true)"""
    }

    test("only the page itself has a place, and every frame is guarded") {
        ChromiumDialect.here shouldContain "globalThis === globalThis.top"
        ChromiumDialect.connect shouldContain "chrome.webview"
        ChromiumDialect.relay shouldBe ""
        ChromiumDialect.guardOf(webPolicy {}) shouldContain "Content-Security-Policy"
        ChromiumDialect.filterOf(webPolicy {}) shouldStartWith "--disable-blink-features="
    }
})
