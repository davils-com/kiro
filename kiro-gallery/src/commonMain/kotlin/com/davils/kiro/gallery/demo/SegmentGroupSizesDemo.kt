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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.segmentgroup.SegmentGroupSize
import com.davils.kiro.ui.components.segmentgroup.segmentGroupStyle
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SegmentGroupSizesDemo() {
    var plan by remember { mutableStateOf("monthly") }
    val sizes = listOf(SegmentGroupSize.Sm, SegmentGroupSize.Default, SegmentGroupSize.Lg)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        sizes.forEach { size ->
            SegmentGroup(
                selected = plan,
                onSelectedChange = { chosen -> plan = chosen },
                modifier = Modifier.width(320.dp),
                style = segmentGroupStyle(size = size),
            ) {
                segment(value = "monthly") { Text("Monthly") }
                segment(value = "yearly") { Text("Yearly") }
            }
        }
    }
}
