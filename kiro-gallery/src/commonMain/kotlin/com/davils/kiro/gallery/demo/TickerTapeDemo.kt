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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.effects.marquee.Marquee
import com.davils.kiro.ui.effects.ticker.Ticker

@Composable
internal fun TickerTapeDemo() {
    val tape = listOf(
        Triple(first = "NWND", second = 128.4, third = 0.0125),
        Triple(first = "CUMU", second = 54.07, third = -0.0082),
        Triple(first = "HIVE", second = 1_932.0, third = 0.0031),
        Triple(first = "ORBT", second = 17.66, third = -0.0214),
        Triple(first = "BSTN", second = 402.9, third = 0.0),
    )
    Marquee(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            tape.forEach { (symbol, price, change) -> Ticker(symbol = symbol, price = price, change = change) }
        }
    }
}
