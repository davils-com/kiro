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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.effects.marquee.Marquee

@Composable
internal fun MarqueeVerticalDemo() {
    val releases = listOf(
        "4.2 · Faster exports" to "Reports with a million rows now export in seconds.",
        "4.1 · Shared views" to "Save a filter once and share it with your team.",
        "4.0 · New editor" to "Tables, mentions and comments in every document.",
    )
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        listOf(false, true).forEach { isReversed ->
            Marquee(
                modifier = Modifier.height(260.dp),
                orientation = Orientation.Vertical,
                isReversed = isReversed,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    releases.forEach { (title, description) ->
                        Card(modifier = Modifier.width(260.dp)) {
                            CardHeader {
                                CardTitle(text = title)
                                CardDescription(text = description)
                            }
                        }
                    }
                }
            }
        }
    }
}
