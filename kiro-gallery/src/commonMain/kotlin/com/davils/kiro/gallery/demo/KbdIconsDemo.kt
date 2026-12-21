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
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.kbd.KbdGroup
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ArrowDown
import com.davils.kiro.ui.icons.lucide.ArrowUp
import com.davils.kiro.ui.icons.lucide.Command
import com.davils.kiro.ui.icons.lucide.CornerDownLeft
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun KbdIconsDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        KbdGroup {
            Kbd { Icon(icon = Lucide.Command, contentDescription = "Command") }
            Kbd { Text("K") }
        }
        KbdGroup {
            Kbd { Icon(icon = Lucide.ArrowUp, contentDescription = "Arrow up") }
            Kbd { Icon(icon = Lucide.ArrowDown, contentDescription = "Arrow down") }
        }
        Kbd { Icon(icon = Lucide.CornerDownLeft, contentDescription = "Enter") }
    }
}
