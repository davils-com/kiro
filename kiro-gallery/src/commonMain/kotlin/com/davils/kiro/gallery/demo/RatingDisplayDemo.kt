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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.rating.RatingDisplay
import com.davils.kiro.ui.components.rating.RatingSize
import com.davils.kiro.ui.components.rating.ratingStyle
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun RatingDisplayDemo() {
    val reviews = listOf("Noise-cancelling headphones" to 4.6f, "Travel case" to 3.2f, "Replacement cable" to 1.5f)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        reviews.forEach { (product, average) ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                RatingDisplay(value = average, style = ratingStyle(RatingSize.Sm))
                Text("$product · $average")
            }
        }
    }
}
