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
import com.davils.kiro.platform.terminal.process.fixture.Recorded
import com.davils.kiro.platform.terminal.process.internal.posix.PosixCalls
import com.davils.kiro.platform.terminal.process.internal.posix.PosixStarter
import com.davils.kiro.platform.terminal.process.internal.posix.PosixSystem
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import java.lang.foreign.Linker
import kotlin.time.Duration.Companion.seconds

private val SIZE = TerminalSize(columns = 80, rows = 24)

private val LONGEST = 5.seconds

private const val OWN_END: Int = 3

private const val LINES: Int = 20_000

private const val LONG: Int = 900

private const val LARGEST_USUAL: Int = 3

private const val COUNTING: String = $$"""i=0; while [ $i -lt 20000 ]; do i=$((i+1)); echo line$i; done"""

private const val READY: String = "echo re''ady\n"

private const val READING: String = $$"""read -r first; read -r second; echo got ${#second}"""

private const val DEAF: String = $$"""sh -c 'trap "" HUP; echo de""af $$; while :; do sleep 1; done'"""

private val SYSTEM = PosixSystem.entries.first { system -> System.getProperty("os.name").startsWith(system.label) }

private val PosixSystem.label: String get() = name.take(3)

private val ENVIRONMENT = mapOf("TERM" to "xterm-256color", "PATH" to "/usr/bin:/bin", "HOME" to "/")

private fun started(output: Recorded, vararg arguments: String, folder: String = "/usr"): TerminalProcess {
    val starter = PosixStarter(PosixCalls(system = SYSTEM, symbols = Linker.nativeLinker().defaultLookup()))
    val command = ProcessCommand(
        program = "/bin/sh",
        arguments = arguments.toList(),
        folder = folder,
        environment = ENVIRONMENT,
    )
    val start = starter.start(command = command, size = SIZE, output = output)
    return start.shouldBeInstanceOf<ProcessStart.Started>().process
}

private fun TerminalProcess.type(text: String) {
    write(text.encodeToByteArray()) shouldBe true
}

class PosixProcessTest : FunSpec({
    test("a program has a terminal of its own, a folder and a size") {
        val output = Recorded()
        val process = started(output, "-c", "tty; pwd; stty size; exit $OWN_END")
        process.end() shouldBe OWN_END
        output.said shouldContain "/dev/"
        output.said shouldContain "/usr"
        output.said shouldContain "24 80"
    }

    test("everything it says arrives before its end") {
        val output = Recorded()
        val process = started(output, "-c", COUNTING)
        process.end() shouldBe 0
        val lines = output.said.lines().filter(String::isNotEmpty)
        lines shouldBe List(LINES) { index -> "line${index + 1}" }
    }

    test("a shell reads what is typed, also a long text") {
        val output = Recorded()
        val process = started(output)
        process.type("stty -echo; $READY")
        output.shouldSay("ready")
        process.type(listOf(READING, "one", "x".repeat(LONG), "").joinToString(separator = "\n"))
        output.shouldSay("got $LONG")
        process.type("exit $OWN_END\n")
        process.end() shouldBe OWN_END
        process.write("late".encodeToByteArray()) shouldBe false
    }

    test("it is told about another size") {
        val output = Recorded()
        val process = started(output)
        process.resize(TerminalSize(columns = 132, rows = 50, cellWidth = 8, cellHeight = 16))
        process.type("stty size\n")
        output.shouldSay("50 132")
        process.stop()
        process.resize(SIZE)
    }

    test("a program in front is known by its name and can be interrupted") {
        val output = Recorded()
        val process = started(output, "-i")
        process.type(READY)
        output.shouldSay("ready")
        process.running shouldBe null
        process.type("sleep 50\n")
        eventually(LONGEST) { process.running shouldBe "sleep" }
        process.type("\u0003")
        eventually(LONGEST) { process.running shouldBe null }
        process.stop()
    }

    test("stopping ends the shell and the program in front of it, also one that does not listen") {
        val output = Recorded()
        val process = started(output, "-i")
        process.type("$DEAF\n")
        output.shouldSay("deaf")
        val inner = output.said.substringAfter("deaf ").takeWhile(Char::isDigit)
        process.stop()
        eventually(LONGEST) { ProcessHandle.of(inner.toLong()).isPresent shouldBe false }
        ProcessHandle.of(process.id).isPresent shouldBe false
    }

    test("nothing of Kide is open in it") {
        val output = Recorded()
        val process = started(output, "-c", "echo /dev/fd/*")
        process.end() shouldBe 0
        val files = output.said.split("/dev/fd/")
        val open = files.mapNotNull { file -> file.trim().toIntOrNull() }
        open.filter { file -> file > LARGEST_USUAL } shouldBe emptyList()
    }

    test("a folder that is gone is refused") {
        val starter = PosixStarter(PosixCalls(system = SYSTEM, symbols = Linker.nativeLinker().defaultLookup()))
        val command = ProcessCommand(program = "/bin/sh", folder = "/no/such/folder")
        val start = starter.start(command = command, size = SIZE, output = Recorded())
        start.shouldBeInstanceOf<ProcessStart.Failed>().problem shouldBe ProcessProblem.Refused
        "$command" shouldNotContain "folder"
    }
})
