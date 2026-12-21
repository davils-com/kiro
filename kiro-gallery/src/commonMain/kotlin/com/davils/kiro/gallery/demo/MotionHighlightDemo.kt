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

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.motionhighlight.MotionHighlight

@Composable
internal fun MotionHighlightDemo() {
    val links = listOf("Overview", "Projects", "Team", "Billing", "Settings")
    var selected by remember { mutableIntStateOf(0) }
    MotionHighlight(selectedIndex = selected) {
        Row {
            links.forEachIndexed { index, link ->
                val tab = Modifier.selectable(
                    selected = index == selected,
                    interactionSource = null,
                    indication = null,
                    role = Role.Tab,
                    onClick = { selected = index },
                )
                Text(
                    text = link,
                    modifier = Modifier.highlightItem(index).then(tab).padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}
