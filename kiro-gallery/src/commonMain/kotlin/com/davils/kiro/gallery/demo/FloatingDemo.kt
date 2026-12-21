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
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.floating.FloatPlacement
import com.davils.kiro.ui.components.floating.Floating
import com.davils.kiro.ui.components.floating.floatingStyle
import com.davils.kiro.ui.components.status.Status
import com.davils.kiro.ui.components.status.StatusTone
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun FloatingDemo() {
    val onCircle = floatingStyle().copy(offsetX = 6.dp, offsetY = 6.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
        Floating(floating = { Badge { Text("3") } }) {
            Avatar(size = AvatarSize.Lg) { Text("AL") }
        }
        Floating(
            floating = { Status(tone = StatusTone.Success) },
            placement = FloatPlacement.BottomEnd,
            style = onCircle,
        ) { Avatar(size = AvatarSize.Lg) { Text("GH") } }
    }
}
