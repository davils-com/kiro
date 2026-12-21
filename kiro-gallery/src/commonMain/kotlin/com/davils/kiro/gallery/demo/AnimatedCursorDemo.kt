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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.animatedcursor.AnimatedCursor
import com.davils.kiro.ui.effects.animatedcursor.CursorStop

@Composable
internal fun AnimatedCursorDemo() {
    val tour = listOf(
        CursorStop(x = 0.2f, y = 0.75f, label = "Pick a region"),
        CursorStop(x = 0.45f, y = 0.75f, isClick = true, label = "Filter"),
        CursorStop(x = 0.75f, y = 0.75f, isClick = true, label = "Export as CSV"),
    )
    Box(modifier = Modifier.width(420.dp)) {
        Card {
            CardHeader {
                CardTitle(text = "Quarterly revenue")
                CardDescription(text = "Filter the report and export it in two clicks.")
            }
            CardContent {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Europe") }
                    Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Filter") }
                    Button(onClick = {}, size = ButtonSize.Sm) { Text("Export") }
                }
            }
        }
        AnimatedCursor(stops = tour, modifier = Modifier.matchParentSize())
    }
}
