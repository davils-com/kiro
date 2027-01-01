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

package com.davils.kiro.platform.terminal

import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.events
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val WINDOWS: String = """C:\Users"""

private const val ESCAPED: String = """\x5c"""

private const val HALF: Int = 50

private const val WHOLE: Int = 100

private const val MANY: Int = 5_000

private const val MOST: Int = 1_000

private inline fun <reified T : TerminalEvent> eventOf(text: String): T {
    val events = terminal().events(text)
    events shouldHaveSize 1
    return events.single().shouldBeInstanceOf<T>()
}

private fun wordsOf(events: List<TerminalEvent>): String = events.joinToString()

private fun noEvents(text: String) {
    val events = terminal().events(text)
    events.shouldBeEmpty()
}

class TerminalEventTest : FunSpec({
    test("the bell is told, also when it ends a sequence only once") {
        eventOf<TerminalEvent.Bell>("\u0007")
        eventOf<TerminalEvent.Title>("${OSC}2;hi\u0007").text shouldBe "hi"
    }

    test("a title is cleaned, kept and brought back") {
        eventOf<TerminalEvent.Title>("${OSC}0;a\u0001b$ST").text shouldBe "ab"
        val titles = terminal().events("${OSC}2;one$ST${CSI}22t${OSC}2;two$ST${CSI}23t")
        val texts = titles.filterIsInstance<TerminalEvent.Title>().map(TerminalEvent.Title::text)
        texts shouldContainExactly listOf("one", "two", "one")
    }

    context("the folder") {
        test("comes as an address, decoded, with its host") {
            val folder = eventOf<TerminalEvent.Folder>("${OSC}7;file://mac/Users/a%20b/%C3%BC$ST")
            folder.path shouldBe "/Users/a b/\u00FC"
            folder.host shouldBe "mac"
        }

        test("comes in the other spellings") {
            eventOf<TerminalEvent.Folder>("${OSC}7;file:///tmp$ST").host.shouldBeNull()
            eventOf<TerminalEvent.Folder>("${OSC}7;kitty-shell-cwd://mac/a%20b$ST").path shouldBe "/a%20b"
            eventOf<TerminalEvent.Folder>("${OSC}9;9;\"$WINDOWS\"$ST").path shouldBe WINDOWS
            eventOf<TerminalEvent.Folder>("${OSC}1337;CurrentDir=/tmp$ST").path shouldBe "/tmp"
            eventOf<TerminalEvent.Folder>("${OSC}633;P;Cwd=C:${ESCAPED}Users$ST").path shouldBe WINDOWS
        }

        test("is ignored when it is broken") {
            noEvents("${OSC}7;http://a/b$ST")
            noEvents("${OSC}7;file://a$ST")
            noEvents("${OSC}7;file://a/%2$ST")
            noEvents("${OSC}7;file://a/%zz$ST")
            noEvents("${OSC}7;file://a/%00$ST")
        }
    }

    context("the clipboard") {
        test("is written when allowed and never read") {
            eventOf<TerminalEvent.Clipboard>("${OSC}52;c;aGFsbG8=$ST").text shouldBe "hallo"
            noEvents("${OSC}52;c;?$ST")
            noEvents("${OSC}52;c;%%%$ST")
            val closed = terminal(settings = TerminalSettings(isClipboardWritable = false))
            closed.events("${OSC}52;c;aGFsbG8=$ST").shouldBeEmpty()
        }
    }

    context("a message") {
        test("comes in three spellings") {
            eventOf<TerminalEvent.Notification>("${OSC}9;done$ST").body shouldBe "done"
            val named = eventOf<TerminalEvent.Notification>("${OSC}777;notify;Build;done$ST")
            listOf(named.title, named.body) shouldContainExactly listOf("Build", "done")
            eventOf<TerminalEvent.Notification>("${OSC}777;notify;done$ST").body shouldBe "done"
            val kitty = eventOf<TerminalEvent.Notification>("${OSC}99;i=1:d=0;Build$ST${OSC}99;i=1:p=body;done$ST")
            listOf(kitty.title, kitty.body) shouldContainExactly listOf("Build", "done")
            eventOf<TerminalEvent.Notification>("${OSC}99;e=1;aGFsbG8=$ST").body shouldBe "hallo"
        }

        test("is ignored when it asks for something else") {
            noEvents("${OSC}99;i=1:p=?;$ST")
            noEvents("${OSC}777;other;a$ST")
            noEvents("${OSC}9;$ST")
        }
    }

    context("progress") {
        test("has a state and a number in bounds") {
            val half = eventOf<TerminalEvent.Progress>("${OSC}9;4;1;50$ST")
            half.percent shouldBe HALF
            half.state shouldBe ProgressState.entries[1]
            eventOf<TerminalEvent.Progress>("${OSC}9;4;1;500$ST").percent shouldBe WHOLE
            eventOf<TerminalEvent.Progress>("${OSC}9;4;0$ST").state shouldBe ProgressState.None
            noEvents("${OSC}9;4;9$ST")
            noEvents("${OSC}9;4;$ST")
        }
    }

    test("the pointer has a name or the usual look") {
        eventOf<TerminalEvent.Pointer>("${OSC}22;text$ST").name shouldBe "text"
        eventOf<TerminalEvent.Pointer>("${OSC}22;A B$ST").name.shouldBeNull()
    }

    test("nothing of a text is shown in the words of an event") {
        val said = "${OSC}2;SECRET$ST${OSC}7;file:///SECRET$ST${OSC}52;c;U0VDUkVU$ST${OSC}9;SECRET$ST"
        val words = wordsOf(terminal().events(said))
        words.contains("SECRET") shouldBe false
    }

    test("too many events are dropped") {
        terminal().events("\u0007".repeat(MANY)) shouldHaveSize MOST
    }
})
