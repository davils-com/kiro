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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.sources.Source
import com.davils.kiro.ui.ai.sources.Sources
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SourcesAnswerDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    val sources = listOf(
        Source(title = "RFC 9110: HTTP Semantics", address = "rfc-editor.org/rfc/rfc9110"),
        Source(title = "Caching in HTTP", address = "developer.mozilla.org/docs/Web/HTTP/Caching"),
    )
    Column(modifier = Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "A response marked with Cache-Control: no-store must not be kept by any cache. " +
                "Use no-cache when a stored copy may be kept but has to be revalidated first.",
        )
        Sources(
            sources = sources,
            expanded = isExpanded,
            onExpandedChange = { open -> isExpanded = open },
            onSourceClick = {},
        )
    }
}
