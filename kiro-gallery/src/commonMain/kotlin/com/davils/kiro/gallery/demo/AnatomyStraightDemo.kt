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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.anatomy.Anatomy
import com.davils.kiro.ui.components.anatomy.AnatomyPart
import com.davils.kiro.ui.components.anatomy.AnatomyVariant
import com.davils.kiro.ui.components.anatomy.anatomyPart
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.text.Text

private val parts: List<AnatomyPart> = listOf(
    AnatomyPart(key = "title", label = "Title"),
    AnatomyPart(key = "description", label = "Description"),
    AnatomyPart(key = "content", label = "Content"),
)

@Composable
internal fun AnatomyStraightDemo() {
    Anatomy(parts = parts, variant = AnatomyVariant.Straight) {
        Card(modifier = Modifier.width(280.dp)) {
            CardHeader {
                CardTitle(
                    text = "Storage",
                    modifier = Modifier.anatomyPart(key = "title", anchor = Alignment.CenterEnd),
                )
                CardDescription(
                    text = "12 of 50 GB are used.",
                    modifier = Modifier.anatomyPart(key = "description", anchor = Alignment.CenterEnd),
                )
            }
            CardContent {
                Text(
                    text = "Photos take most of the space.",
                    modifier = Modifier.anatomyPart(key = "content", anchor = Alignment.CenterEnd),
                )
            }
        }
    }
}
