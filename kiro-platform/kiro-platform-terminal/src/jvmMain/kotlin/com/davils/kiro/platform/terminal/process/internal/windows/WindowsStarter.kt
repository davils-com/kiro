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

package com.davils.kiro.platform.terminal.process.internal.windows

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.ProcessOutput
import com.davils.kiro.platform.terminal.process.ProcessProblem
import com.davils.kiro.platform.terminal.process.ProcessStart
import com.davils.kiro.platform.terminal.process.ProcessStarter

internal class WindowsStarter(private val calls: WindowsCalls) : ProcessStarter {
    override fun start(command: ProcessCommand, size: TerminalSize, output: ProcessOutput): ProcessStart {
        val files = WindowsFiles.open(calls = calls, size = size)
            ?: return ProcessStart.Failed(ProcessProblem.NoTerminal)
        val created = calls.creator.create(command = command, console = files.console)
        val process = created?.let { found ->
            calls.begin(job = files.job, process = found)
            WindowsProcess(calls = calls, files = files, created = found, output = output)
        }
        if (process == null) {
            files.endConsole()
            files.close()
        }
        return process?.let(ProcessStart::Started) ?: ProcessStart.Failed(ProcessProblem.Refused)
    }
}
