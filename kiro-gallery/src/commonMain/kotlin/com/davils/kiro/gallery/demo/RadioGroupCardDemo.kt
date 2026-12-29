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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupCard
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Monitor
import com.davils.kiro.ui.icons.lucide.Moon
import com.davils.kiro.ui.icons.lucide.Sun

private val looks = listOf(
    Triple(first = "System", second = "Follows your operating system.", third = Lucide.Monitor),
    Triple(first = "Light", second = "Dark text on a bright surface.", third = Lucide.Sun),
    Triple(first = "Dark", second = "Bright text on a dark surface.", third = Lucide.Moon),
)

@Composable
internal fun RadioGroupCardDemo() {
    var look by remember { mutableStateOf("System") }
    RadioGroup(
        selected = look,
        onSelectedChange = { chosen -> look = chosen },
        modifier = Modifier.widthIn(max = 560.dp),
        orientation = Orientation.Horizontal,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            looks.forEach { [name, description, icon] ->
                RadioGroupCard(
                    value = name,
                    title = name,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    description = description,
                ) { Icon(icon = icon, contentDescription = null) }
            }
        }
    }
}
