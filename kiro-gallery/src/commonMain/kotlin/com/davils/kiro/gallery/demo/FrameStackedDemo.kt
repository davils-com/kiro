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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.media.frame.Frame
import com.davils.kiro.ui.media.frame.FrameFooter
import com.davils.kiro.ui.media.frame.FrameHeader
import com.davils.kiro.ui.media.frame.FramePanel
import com.davils.kiro.ui.media.frame.FrameVariant

@Composable
internal fun FrameStackedDemo() {
    Frame(modifier = Modifier.width(420.dp), variant = FrameVariant.Stacked) {
        FrameHeader(
            title = "Backup report",
            description = "Nightly run of the storage cluster",
            action = { Badge { Text(text = "Passed") } },
        )
        FramePanel {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "214 volumes copied")
                Text(text = "1.8 TB written in 42 minutes", color = theme.colors.content.subtle)
            }
        }
        FramePanel {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Checksums verified")
                Text(text = "No differences found", color = theme.colors.content.subtle)
            }
        }
        FrameFooter { Text(text = "Next run tonight at 02:00") }
    }
}
