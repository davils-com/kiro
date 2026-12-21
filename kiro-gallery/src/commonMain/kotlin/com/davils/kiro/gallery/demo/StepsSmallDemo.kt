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
import com.davils.kiro.ui.components.steps.StepStatus
import com.davils.kiro.ui.components.steps.Steps
import com.davils.kiro.ui.components.steps.StepsIndicator
import com.davils.kiro.ui.components.steps.StepsSize
import com.davils.kiro.ui.components.steps.stepsStyle
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Truck

@Composable
internal fun StepsSmallDemo() {
    val style = stepsStyle(StepsSize.Sm)
    Steps(
        current = 2,
        modifier = Modifier.width(480.dp),
        style = style,
        indicator = { index, status ->
            if (status == StepStatus.Current) Icon(icon = Lucide.Truck, contentDescription = null)
            if (status != StepStatus.Current) StepsIndicator(index = index, status = status, style = style)
        },
    ) {
        step(title = "Ordered")
        step(title = "Packed")
        step(title = "Shipped")
        step(title = "Delivered")
    }
}
