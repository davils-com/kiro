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
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.announcement.Announcement
import com.davils.kiro.ui.components.announcement.AnnouncementVariant
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ArrowUpRight
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun AnnouncementVariantsDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Announcement(title = "Join the community call on Thursday", tag = "Live", onClick = {})
        Announcement(
            title = "The documentation moved to a new address",
            tag = "Docs",
            variant = AnnouncementVariant.Outline,
            onClick = {},
            icon = { Icon(icon = Lucide.ArrowUpRight, contentDescription = null) },
        )
    }
}
