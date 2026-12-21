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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.data.typetable.TypeEntry
import com.davils.kiro.ui.data.typetable.TypeTable
import com.davils.kiro.ui.data.typetable.TypeTableSize

private val retryApi: List<TypeEntry> = listOf(
    TypeEntry(name = "attempts", type = "Int", description = "How often a call is tried.", defaultValue = "3"),
    TypeEntry(
        name = "delay",
        type = "Duration",
        description = "The wait before the second attempt; it doubles with every further one.",
        defaultValue = "200.milliseconds",
    ),
    TypeEntry(name = "retryOn", type = "(Throwable) -> Boolean", description = "Which failures are tried again."),
)

@Composable
internal fun TypeTableCompactDemo() {
    var open by remember { mutableStateOf(emptySet<String>()) }
    TypeTable(
        entries = retryApi,
        expanded = open,
        onExpandedChange = { names -> open = names },
        modifier = Modifier.width(400.dp),
        size = TypeTableSize.Compact,
    )
}
