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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.buttongroup.ButtonGroup
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.Plus

private const val ZOOM_STEP: Int = 25

@Composable
internal fun ButtonGroupVerticalDemo() {
    var zoom by remember { mutableIntStateOf(100) }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ButtonGroup(orientation = Orientation.Vertical) {
            item {
                Button(
                    onClick = { zoom += ZOOM_STEP },
                    modifier = Modifier.semantics { contentDescription = "Zoom in" },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Icon,
                ) { Icon(icon = Lucide.Plus, placement = IconPlacement.Inline) }
            }
            item {
                Button(
                    onClick = { zoom -= ZOOM_STEP },
                    modifier = Modifier.semantics { contentDescription = "Zoom out" },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Icon,
                    enabled = zoom > ZOOM_STEP,
                ) { Icon(icon = Lucide.Minus, placement = IconPlacement.Inline) }
            }
        }
        Text("$zoom %")
    }
}
