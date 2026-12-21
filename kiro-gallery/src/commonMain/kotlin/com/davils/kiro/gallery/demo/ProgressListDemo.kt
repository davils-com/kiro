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
import com.davils.kiro.ui.components.progress.Progress

private val volumes: List<Pair<String, Float>> = listOf("System" to 0.82f, "Backups" to 0.46f, "Media" to 0.13f)

@Composable
internal fun ProgressListDemo() {
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        volumes.forEach { (name, used) -> Progress(value = used, label = name, isValueShown = true) }
    }
}
