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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.inlinecitation.InlineCitation
import com.davils.kiro.ui.ai.sources.Source
import com.davils.kiro.ui.components.text.Text

private val coroutineSources: List<Source> = listOf(
    Source(
        title = "Coroutines basics",
        address = "https://kotlinlang.org/docs/coroutines-basics.html",
        description = "How to start a coroutine and wait for it.",
    ),
    Source(
        title = "Structured concurrency",
        address = "https://kotlinlang.org/docs/coroutines-basics.html#structured-concurrency",
        quote = "An outer scope cannot complete until all its children complete.",
    ),
)
private val flowSources: List<Source> = listOf(
    Source(
        title = "Asynchronous Flow",
        address = "https://kotlinlang.org/docs/flow.html",
        description = "Cold streams of values computed one after the other.",
    ),
    Source(title = "StateFlow and SharedFlow", address = "https://developer.android.com/kotlin/flow/stateflow"),
    Source(title = "kotlinx.coroutines on GitHub", address = "https://github.com/Kotlin/kotlinx.coroutines"),
)

@Composable
internal fun InlineCitationDemo() {
    val gap = Arrangement.spacedBy(6.dp)
    Column(modifier = Modifier.width(520.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = gap, itemVerticalAlignment = Alignment.CenterVertically) {
            Text("A coroutine finishes only after all the coroutines it started.")
            InlineCitation(sources = coroutineSources)
        }
        FlowRow(horizontalArrangement = gap, itemVerticalAlignment = Alignment.CenterVertically) {
            Text("A flow runs its code each time it is collected.")
            InlineCitation(sources = flowSources)
        }
    }
}
