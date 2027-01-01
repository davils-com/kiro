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
import com.davils.kiro.platform.terminal.fixture.StepClock
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private const val SECOND: Long = 1_000

private const val PROMPT: String = "${OSC}133;A$ST$ ${OSC}133;B$ST"

private fun ran(typed: String, output: String, code: Int): String =
    "$PROMPT$typed\r\n${OSC}133;C;cmdline_url=$typed$ST$output\r\n${OSC}133;D;$code$ST"

private fun shell(columns: Int = 20, rows: Int = 10): Terminal =
    Terminal(size = TerminalSize(columns = columns, rows = rows), clock = StepClock())

private val Terminal.commands: List<TerminalCommand> get() = frame().commands

class TerminalShellTest : FunSpec({
    test("a command knows its text, its time and its end") {
        val terminal = shell().say(ran(typed = "make", output = "ok", code = 2))
        val command = terminal.commands.single()
        command.text shouldBe "make"
        command.duration shouldBe 1.seconds
        command.exitCode shouldBe 2
        command.isRunning shouldBe false
        val ends = terminal.takeEvents().filterIsInstance<TerminalEvent.CommandEnded>()
        ends.single().millis shouldBe SECOND
    }

    test("a command is named as long as its typed line shows") {
        val terminal = shell(rows = 3)
        terminal.say(lines("${OSC}133;A$ST", "$ ${OSC}133;B${ST}ls${OSC}133;C$ST", "a", "${OSC}133;D;0${ST}b"))
        terminal.commands.single().line shouldBe 0
        terminal.say("\r\nc").commands.shouldBeEmpty()
    }

    test("its output is known without the prompt") {
        val terminal = shell().say(ran(typed = "a", output = "one\r\ntwo", code = 0) + PROMPT)
        val output = terminal.outputOf(terminal.commands.first()).shouldNotBeNull()
        terminal.text(output).trimEnd() shouldBe "one\ntwo"
        terminal.outputOf(terminal.commands.last()).shouldBeNull()
    }

    test("it runs until the shell tells its end") {
        val terminal = shell().say("${PROMPT}sleep\r\n${OSC}133;C$ST")
        terminal.isCommandRunning shouldBe true
        terminal.commands.single().isRunning shouldBe true
        terminal.say("${OSC}133;D$ST")
        terminal.isCommandRunning shouldBe false
        terminal.commands
            .single()
            .exitCode
            .shouldBeNull()
    }

    test("one can go from command to command, also in the history") {
        val terminal = shell(rows = 3)
        listOf("a", "b", "c").forEach { typed -> terminal.say(ran(typed = typed, output = "x", code = 0)) }
        val last = terminal.commandBefore(terminal.frame().bottom + 3).shouldNotBeNull()
        val second = terminal.commandBefore(last.line).shouldNotBeNull()
        listOf(last.text, second.text) shouldContainExactly listOf("c", "b")
        terminal.commandAfter(second.line)?.number shouldBe last.number
        terminal.commandBefore(0).shouldBeNull()
        terminal.commandAfter(last.line).shouldBeNull()
    }

    test("the place where one types is known, also below a prompt of two lines") {
        val terminal = shell(columns = 10)
        terminal.say(PROMPT)
        terminal.commands.single().input shouldBe TerminalPlace(line = 0, column = 2)
        val tall = shell().say("${OSC}133;A$ST~/work\r\n> ${OSC}133;B${ST}ls")
        tall.commands.single().input shouldBe TerminalPlace(line = 1, column = 2)
        tall.resize(TerminalSize(columns = 30, rows = 5))
        tall.commands.single().input shouldBe TerminalPlace(line = 1, column = 2)
        val silent = shell().say("${OSC}133;A$ST> ls")
        val command = silent.commands.single()
        command.input.shouldBeNull()
    }

    test("the next prompt ends a command whose end the shell did not tell") {
        val terminal = shell().say("$PROMPT\r\n${OSC}133;C$ST$PROMPT")
        terminal.isCommandRunning shouldBe false
        val command = terminal.commands.first()
        command.isRunning shouldBe false
        command.exitCode.shouldBeNull()
    }

    test("the spelling of the editor is understood") {
        val marks = "${OSC}633;A$ST$ ${OSC}633;B${ST}ls\r\n${OSC}633;E;ls\\x3b pwd$ST${OSC}633;C$ST${OSC}633;D;0$ST"
        val terminal = shell().say(marks)
        val command = terminal.commands.single()
        command.text shouldBe "ls; pwd"
    }

    test("marks without a shell do nothing") {
        val terminal = terminal().say("${OSC}133;C$ST${OSC}133;D;1$ST$CSI?1049h${OSC}133;A$ST")
        terminal.takeEvents().shouldBeEmpty()
        terminal.commands.shouldBeEmpty()
    }

    test("nothing typed is shown in the words of a command") {
        val terminal = shell().say(ran(typed = "secret", output = "x", code = 0))
        val words = terminal.commands.joinToString()
        words.contains("secret") shouldBe false
    }
})
