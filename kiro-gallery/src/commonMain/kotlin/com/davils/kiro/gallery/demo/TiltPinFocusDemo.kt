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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardFooter
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.tiltpin.TiltPin

@Composable
internal fun TiltPinFocusDemo() {
    val offices = listOf(
        "Berlin" to "Twelve people, mostly engineering.",
        "Osaka" to "Support for the Asia Pacific region.",
    )
    Row(modifier = Modifier.padding(top = 120.dp), horizontalArrangement = Arrangement.spacedBy(48.dp)) {
        offices.forEach { (city, summary) ->
            TiltPin(label = "$city office") {
                Card(modifier = Modifier.width(220.dp)) {
                    CardHeader {
                        CardTitle(city)
                        CardDescription(summary)
                    }
                    CardFooter {
                        Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                            Text("Directions")
                        }
                    }
                }
            }
        }
    }
}
