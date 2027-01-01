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

import com.davils.kiro.platform.terminal.fixture.shown
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private val SESSIONS: List<String> = listOf(
    "fzf",
    "htop",
    "less",
    "mc",
    "nano",
    "tmux",
    "vim",
    "vttest-border",
    "vttest-edit",
    "vttest-looks",
    "vttest-origin",
    "vttest-wrap",
    "zsh",
)

private fun recorded(name: String): ByteArray {
    val stream = TerminalSessionsTest::class.java.getResourceAsStream("/sessions/$name").shouldNotBeNull()
    return stream.use { file -> file.readBytes() }
}

private fun screenOf(name: String): List<String> {
    val terminal = Terminal(size = TerminalSize(columns = 80, rows = 24))
    terminal.feed(recorded("$name.raw"))
    return terminal.shown().map { line -> line.trimEnd() }
}

private fun expected(name: String): List<String> {
    val text = recorded("$name.txt").decodeToString()
    val lines = text.removeSuffix("\n").lines()
    return lines.map { line -> line.trimEnd() }
}

class TerminalSessionsTest : FunSpec({
    SESSIONS.forEach { name ->
        test("the recorded session of $name ends with the screen it should") {
            screenOf(name) shouldBe expected(name)
        }
    }
})
