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
import com.davils.kiro.ui.code.sandbox.Sandbox
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.components.text.Text

private val fibonacci: String = listOf(
    "fun fibonacci(count: Int): List<Long> =",
    "    generateSequence(0L to 1L) { (a, b) -> b to a + b }",
    "        .map { it.first }",
    "        .take(count)",
    "        .toList()",
    "",
    "fun main() = println(fibonacci(10))",
).joinToString(separator = "\n")

@Composable
internal fun SandboxDemo() {
    Sandbox(
        title = "Fibonacci.kt",
        status = SandboxStatus.Completed,
        code = fibonacci,
        modifier = Modifier.width(520.dp),
    ) {
        Text(text = "[0, 1, 1, 2, 3, 5, 8, 13, 21, 34]")
    }
}
