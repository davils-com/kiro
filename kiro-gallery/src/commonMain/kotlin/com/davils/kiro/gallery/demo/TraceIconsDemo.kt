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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.trace.Trace
import com.davils.kiro.ui.components.trace.TraceDescription
import com.davils.kiro.ui.components.trace.TraceIcon
import com.davils.kiro.ui.components.trace.TraceLine
import com.davils.kiro.ui.components.trace.TraceStatus
import com.davils.kiro.ui.components.trace.TraceTitle
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import com.davils.kiro.ui.icons.lucide.Terminal

@Composable
internal fun TraceIconsDemo() {
    Trace(modifier = Modifier.width(420.dp)) {
        TraceLine {
            TraceIcon { Icon(icon = Lucide.Search, contentDescription = null) }
            TraceTitle(text = "Searched the knowledge base")
            TraceDescription(text = "12 results")
        }
        TraceLine {
            TraceIcon { Icon(icon = Lucide.FileText, contentDescription = null) }
            TraceTitle(text = "Read firewall-rules.md")
        }
        TraceLine(status = TraceStatus.Running) {
            TraceIcon { Icon(icon = Lucide.Terminal, contentDescription = null) }
            TraceTitle(text = "Scanning the ports of core-01")
        }
    }
}
