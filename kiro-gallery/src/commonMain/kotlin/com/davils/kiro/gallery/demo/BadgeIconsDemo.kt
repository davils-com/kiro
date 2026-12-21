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
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.ArrowUpRight
import com.davils.kiro.ui.icons.lucide.BadgeCheck
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.GitBranch
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun BadgeIconsDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Badge {
            Icon(icon = Lucide.BadgeCheck, placement = IconPlacement.Leading)
            Text("Verified")
        }
        Badge(variant = BadgeVariant.Secondary) {
            Icon(icon = Lucide.GitBranch, placement = IconPlacement.Leading)
            Text("main")
        }
        Badge(variant = BadgeVariant.Destructive) {
            Icon(icon = Lucide.CircleX, placement = IconPlacement.Leading)
            Text("Failed")
        }
        Badge(variant = BadgeVariant.Outline) {
            Text("Changelog")
            Icon(icon = Lucide.ArrowUpRight, placement = IconPlacement.Trailing)
        }
    }
}
