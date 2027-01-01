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
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.host.hostFacts
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private val POSIX = listOf(TerminalSystem.Linux, TerminalSystem.MacOs)

private val SIZE = TerminalSize(columns = 80, rows = 24)

private val COMMAND = ProcessCommand(
    program = "/bin/sh",
    arguments = listOf("-c", "exit 0"),
    folder = "/",
    environment = mapOf("PATH" to "/usr/bin:/bin"),
)

class ProcessStartersTest : FunSpec({
    test("no program starts where the system offers no terminal") {
        val system = hostFacts().system
        val foreign = TerminalSystem.entries.filter { other ->
            other == TerminalSystem.Other ||
                isWindowsAway(
                    other,
                    system,
                )
        }
        foreign.forEach { other ->
            val start = processStarter(other).start(command = COMMAND, size = SIZE, output = Recorded())
            start.shouldBeInstanceOf<ProcessStart.Failed>().problem shouldBe ProcessProblem.NoTerminal
        }
    }

    test("a program starts in the terminal of this system").config(enabled = hostFacts().system in POSIX) {
        val start = processStarter(hostFacts().system).start(command = COMMAND, size = SIZE, output = Recorded())
        start.shouldBeInstanceOf<ProcessStart.Started>().process.end() shouldBe 0
    }
})

private fun isWindowsAway(other: TerminalSystem, system: TerminalSystem): Boolean =
    other == TerminalSystem.Windows && system != TerminalSystem.Windows
