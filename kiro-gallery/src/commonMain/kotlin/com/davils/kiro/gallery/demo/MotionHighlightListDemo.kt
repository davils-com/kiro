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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.motionhighlight.MotionHighlight
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.CreditCard
import com.davils.kiro.ui.icons.lucide.KeyRound
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User

@Composable
internal fun MotionHighlightListDemo() {
    val sections = listOf(
        Lucide.User to "Profile",
        Lucide.Bell to "Notifications",
        Lucide.KeyRound to "Security",
        Lucide.CreditCard to "Payment methods",
    )
    var selected by remember { mutableIntStateOf(0) }
    MotionHighlight(modifier = Modifier.width(240.dp), selectedIndex = selected) {
        Column {
            sections.forEachIndexed { index, (icon, label) ->
                val tab = Modifier.selectable(
                    selected = index == selected,
                    interactionSource = null,
                    indication = null,
                    role = Role.Tab,
                    onClick = { selected = index },
                )
                Row(
                    modifier = Modifier.highlightItem(index).then(tab).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon = icon, contentDescription = null)
                    Text(text = label)
                }
            }
        }
    }
}
