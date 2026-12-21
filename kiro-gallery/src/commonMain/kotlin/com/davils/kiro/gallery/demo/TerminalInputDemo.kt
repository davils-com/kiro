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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.terminal.Terminal

@Composable
internal fun TerminalInputDemo() {
    val lines = remember { mutableStateListOf("Type a command such as status and press Enter.") }
    Terminal(
        lines = lines,
        modifier = Modifier.width(560.dp),
        title = "Shell",
        onInput = { command ->
            lines.add("$ $command")
            lines.add("\u001B[36m$command\u001B[0m: 2 services running, 0 failed")
        },
        onClear = { lines.clear() },
    )
}
