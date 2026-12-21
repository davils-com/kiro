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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.terminal.Terminal

@Composable
internal fun TerminalDemo() {
    Terminal(
        lines = listOf(
            "$ ./gradlew build",
            "\u001B[2m> Task :compileKotlin\u001B[0m",
            "\u001B[2m> Task :test\u001B[0m",
            "\u001B[33mw: Parameter 'locale' is never used\u001B[0m",
            "\u001B[32m✓\u001B[0m 248 tests passed",
            "\u001B[1;32mBUILD SUCCESSFUL\u001B[0m in 14s",
        ),
        modifier = Modifier.width(560.dp),
        title = "Build",
    )
}
