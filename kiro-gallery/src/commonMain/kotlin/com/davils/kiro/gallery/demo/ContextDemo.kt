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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.ui.ai.context.Context
import com.davils.kiro.ui.ai.context.ContextUsage
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun ContextDemo() {
    var output by remember { mutableLongStateOf(9_800) }
    val input = 41_200L
    val reasoning = 2_760L
    val usage = ContextUsage(
        usedTokens = input + output + reasoning,
        maxTokens = 128_000,
        inputTokens = input,
        outputTokens = output,
        reasoningTokens = reasoning,
        cachedTokens = 12_000,
        cost = Money(amount = Decimal.of(value = (input + output) * 0.000_003), currency = "USD"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Context(usage = usage)
        Button(onClick = { output += 12_000 }, variant = ButtonVariant.Outline) { Text("Add a long reply") }
    }
}
