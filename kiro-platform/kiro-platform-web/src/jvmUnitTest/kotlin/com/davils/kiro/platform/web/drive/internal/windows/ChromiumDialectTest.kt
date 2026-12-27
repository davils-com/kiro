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
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

private const val SECRET: String = "5ec4e7"

private val dialect = ChromiumDialect(SECRET)

private fun failed(text: String, isDone: Boolean = true): Pair<WebFailureReason?, String?> {
    val failure = dialect.answerOf(isDone = isDone, text = text).failureOrNull()
    return failure?.reason to failure?.detail
}

class ChromiumDialectTest : FunSpec({
    test("a script waits for its promise and answers as text") {
        val written = dialect.evaluation("""return "a\nb";""")
        val read = JsonText(written).read()
        val request = read.shouldBeInstanceOf<Map<*, *>>()

        request["awaitPromise"] shouldBe true
        request["returnByValue"] shouldBe true
        request["expression"].shouldBeInstanceOf<String>() shouldContain """return "a\nb";"""
    }

    test("the value of a script is taken out of the answer") {
        val answer = dialect.answerOf(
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
        dialect.connect shouldContain "post(stringify(\"$SECRET\" + text))"
        dialect.messageOf(""""${SECRET}1\nheard\na\u0000b"""") shouldBe "1\nheard\na\u0000b"
        dialect.messageOf(""""$SECRET\"a\\"""") shouldBe """"a\"""
    }

    test("only what the bridge itself wrote is a message, and every page has its own word") {
        dialect.messageOf(""""1\nheard\na"""").shouldBeNull()
        dialect.messageOf(""""1$SECRET\nheard\na"""").shouldBeNull()

        ChromiumDialect().connect shouldNotBe ChromiumDialect().connect
    }

    test("what a script throws is told, whatever it is") {
        val thrown = """{"text":"Uncaught (in promise)","exception":{"type":"string","value":"too long"}}"""

        failed("""{"result":{},"exceptionDetails":$thrown}""") shouldBe (WebFailureReason.ScriptFailed to "too long")
    }

    test("what is no text is no message") {
        listOf("", "heard", "1", """["a"]""", "{}", """"a""", """"a" 1""").forEach { written ->
            dialect.messageOf(written).shouldBeNull()
        }
    }

    test("a search is written so that no text leaves it") {
        dialect.search(text = """a");alert(1)""", isBackward = true) shouldBe
            """globalThis.find("a\u0022);alert(1)", false, true, true)"""
    }

    test("only the page itself has a place, and every frame is guarded") {
        dialect.here shouldContain "globalThis === globalThis.top"
        dialect.connect shouldContain "chrome.webview"
        dialect.relay shouldBe ""
        dialect.guardOf(webPolicy {}) shouldContain "Content-Security-Policy"
        dialect.filterOf(webPolicy {}) shouldBe "--dns-prefetch-disable"
    }
})
