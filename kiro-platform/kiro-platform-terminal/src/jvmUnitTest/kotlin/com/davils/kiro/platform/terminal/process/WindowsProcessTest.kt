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

package com.davils.kiro.platform.terminal.process

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.fixture.FakeWindows
import com.davils.kiro.platform.terminal.process.fixture.NativeMethods
import com.davils.kiro.platform.terminal.process.fixture.Recorded
import com.davils.kiro.platform.terminal.process.internal.windows.WindowsCalls
import com.davils.kiro.platform.terminal.process.internal.windows.WindowsStarter
import com.davils.kiro.platform.terminal.process.internal.windows.WindowsTexts
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.seconds

private const val EXIT: Int = 5

private val SIZE = TerminalSize(columns = 80, rows = 24)

private val LONGEST = 5.seconds

private val COMMAND = ProcessCommand(
    program = """C:\Program Files\PowerShell\pwsh.exe""",
    arguments = listOf("-NoLogo"),
    folder = """C:\Users\Ada""",
    environment = mapOf("b" to "2", "A" to "1"),
)

private fun start(windows: FakeWindows, output: Recorded = Recorded()): ProcessStart {
    val starter = WindowsStarter(WindowsCalls(NativeMethods(windows)))
    return starter.start(command = COMMAND, size = SIZE, output = output)
}

private fun started(windows: FakeWindows, output: Recorded = Recorded()): TerminalProcess =
    start(windows, output).shouldBeInstanceOf<ProcessStart.Started>().process

class WindowsProcessTest : FunSpec({
    test("a program starts in a console and a job of its own") {
        val windows = FakeWindows()
        val process = started(windows)
        windows.calls.toList() shouldContainAll listOf(
            "console 80x24",
            "limit 9 8192 144",
            "trait 20016 1 8",
            "create 80404 0 112 256",
            """line "C:\Program Files\PowerShell\pwsh.exe" -NoLogo""",
            """folder C:\Users\Ada""",
            "first A=1",
        )
        windows.calls.filter { call -> call in setOf("join", "resume") } shouldBe listOf("join", "resume")
        process.running shouldBe null
        process.stop()
    }

    test("it speaks, listens, changes its size and ends with its number") {
        val windows = FakeWindows()
        val output = Recorded()
        val process = started(windows, output)
        windows.say("PS> ")
        output.shouldSay("PS> ")
        process.write("dir\r".encodeToByteArray()) shouldBe true
        eventually(LONGEST) { "${windows.typed}" shouldBe "dir\r" }
        process.resize(TerminalSize(columns = 132, rows = 50))
        windows.calls shouldContain "resize 132x50"
        windows.say("bye")
        windows.exit(EXIT)
        process.end() shouldBe EXIT
        output.said shouldBe "PS> bye"
        process.write(ByteArray(1)) shouldBe false
        process.resize(SIZE)
    }

    test("every handle is closed once") {
        val windows = FakeWindows()
        val process = started(windows)
        process.stop()
        windows.closed.toList() shouldContainExactlyInAnyOrder windows.opened.toList()
    }

    test("a program that does not listen ends with its job") {
        val windows = FakeWindows(isDeaf = true)
        val process = started(windows)
        process.stop()
        windows.calls shouldContain "end job"
        process.end() shouldBe 1
    }

    test("a console that is gone takes no more text") {
        val windows = FakeWindows(refused = "WriteFile")
        val process = started(windows)
        process.write("dir".encodeToByteArray()) shouldBe true
        process.stop()
        "${windows.typed}" shouldBe ""
    }

    test("nothing stays open when Windows refuses a part") {
        val problems = mapOf(
            "CreatePipe" to ProcessProblem.NoTerminal,
            "CreateJobObjectW" to ProcessProblem.NoTerminal,
            "CreatePseudoConsole" to ProcessProblem.NoTerminal,
            "InitializeProcThreadAttributeList" to ProcessProblem.Refused,
            "UpdateProcThreadAttribute" to ProcessProblem.Refused,
            "CreateProcessW" to ProcessProblem.Refused,
        )
        problems.forEach { [name, problem] ->
            val windows = FakeWindows(refused = name)
            start(windows).shouldBeInstanceOf<ProcessStart.Failed>().problem shouldBe problem
            windows.closed.toList() shouldContainExactlyInAnyOrder windows.opened.toList()
        }
    }

    test("arguments arrive as they were meant") {
        val cases = mapOf(
            "a b" to """"a b"""",
            "" to """""""",
            """say "hi"""" to """"say \"hi\""""",
            """C:\my dir\""" to """"C:\my dir\\"""",
            """a\b""" to """a\b""",
        )
        cases.forEach { [argument, written] ->
            val command = ProcessCommand(program = "x", arguments = listOf(argument), folder = "")
            WindowsTexts.line(command) shouldBe "x $written"
        }
    }
})
