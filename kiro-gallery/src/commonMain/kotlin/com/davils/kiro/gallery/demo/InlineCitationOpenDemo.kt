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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.inlinecitation.InlineCitation
import com.davils.kiro.ui.ai.sources.Source
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun InlineCitationOpenDemo() {
    var opened by remember { mutableStateOf("Press the citation to open its source.") }
    Column(modifier = Modifier.width(520.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Gradle 9 needs Java 17 or newer to run.")
            InlineCitation(
                sources = listOf(
                    Source(
                        title = "Compatibility matrix",
                        address = "https://docs.gradle.org/current/userguide/compatibility.html",
                        description = "Which Java and Kotlin versions each Gradle version supports.",
                    ),
                ),
                onSourceClick = { source -> opened = "Would open ${source.address}" },
            )
        }
        Text(opened)
    }
}
