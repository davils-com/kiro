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
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.avatar.avatarStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus

@Composable
internal fun AvatarBadgeDemo() {
    val online = avatarStyle(AvatarSize.Default).copy(badgeContainer = theme.colors.status.success.solid)
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(badge = {}) { Text("AL") }
        Avatar(style = online, badge = {}) { Text("GH") }
        Avatar(badge = { Icon(icon = Lucide.Check, contentDescription = "Verified") }) { Text("AT") }
        Avatar(
            size = AvatarSize.Lg,
            badge = { Icon(icon = Lucide.Plus, contentDescription = "New") },
        ) { Text("KJ") }
    }
}
