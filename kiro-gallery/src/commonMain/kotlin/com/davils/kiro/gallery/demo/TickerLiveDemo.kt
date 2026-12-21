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
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.ticker.Ticker

@Composable
internal fun TickerLiveDemo() {
    val quotes = listOf(128.4, 129.15, 127.92, 131.06, 130.48)
    var tick by remember { mutableIntStateOf(1) }
    val price = quotes[tick % quotes.size]
    val previous = quotes[(tick - 1) % quotes.size]
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Ticker(symbol = "NWND", price = price, change = price / previous - 1.0)
        Button(onClick = { tick += 1 }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text("Next quote")
        }
    }
}
