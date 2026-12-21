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
import com.davils.kiro.ui.components.bubble.Bubble
import com.davils.kiro.ui.components.bubble.BubbleContent
import com.davils.kiro.ui.components.bubble.BubbleGroup
import com.davils.kiro.ui.components.bubble.BubbleVariant
import com.davils.kiro.ui.components.text.Text

private val variants: List<Pair<String, BubbleVariant>> = listOf(
    "Default" to BubbleVariant.Default,
    "Secondary" to BubbleVariant.Secondary,
    "Muted" to BubbleVariant.Muted,
    "Tinted" to BubbleVariant.Tinted,
    "Outline" to BubbleVariant.Outline,
    "Ghost" to BubbleVariant.Ghost,
    "Destructive" to BubbleVariant.Destructive,
)

@Composable
internal fun BubbleVariantsDemo() {
    BubbleGroup(modifier = Modifier.width(420.dp)) {
        variants.forEach { (name, variant) -> Bubble(variant = variant) { BubbleContent { Text(name) } } }
    }
}
