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

package com.davils.kiro.platform.terminal.process.internal.posix

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.ProcessOutput
import com.davils.kiro.platform.terminal.process.ProcessProblem
import com.davils.kiro.platform.terminal.process.ProcessStart
import com.davils.kiro.platform.terminal.process.ProcessStarter

internal class PosixStarter(private val calls: PosixCalls) : ProcessStarter {
    override fun start(command: ProcessCommand, size: TerminalSize, output: ProcessOutput): ProcessStart {
        val terminal = calls.terminal()
        return terminal?.let { opened -> startIn(terminal = opened, command = command, size = size, output = output) }
            ?: ProcessStart.Failed(ProcessProblem.NoTerminal)
    }

    private fun startIn(
        terminal: PosixTerminal,
        command: ProcessCommand,
        size: TerminalSize,
        output: ProcessOutput,
    ): ProcessStart {
        val wake = calls.wake()
        calls.resize(terminal.master, size)
        val id = wake?.let { calls.spawner.spawn(command = command, terminal = terminal.name) }
        val isReady = wake != null && id != null
        if (!isReady) {
            closeAll(terminal, wake)
            return ProcessStart.Failed(ProcessProblem.Refused)
        }
        val files = PosixFiles(calls = calls, terminal = terminal, wake = wake)
        return ProcessStart.Started(PosixProcess(calls = calls, files = files, process = id, output = output))
    }

    private fun closeAll(terminal: PosixTerminal, wake: WakePipe?) {
        val opened = listOfNotNull(terminal.master, terminal.held, wake?.reading, wake?.writing)
        opened.forEach(calls::close)
    }
}
