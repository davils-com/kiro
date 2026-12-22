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

package com.davils.kiro.ui.components.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

internal class HighlightKeeper(private val controller: MenuController) {
    private var subject: Any? = null

    private var labels: List<String> = emptyList()

    fun follow(subject: Any, entries: List<MenuEntry.Interactive>, start: Int?) {
        val held = controller.highlighted?.let(labels::getOrNull)?.takeIf { subject == this.subject }
        val kept = entries.indexOfFirst { entry -> entry.isEnabled && entry.label == held }
        this.subject = subject
        labels = entries.map { entry -> entry.label }
        controller.highlighted = kept.takeIf { index -> index >= 0 } ?: start
    }
}

@Composable
internal fun HighlightKeeping(
    controller: MenuController,
    entries: List<MenuEntry.Interactive>,
    subject: Any,
    start: Int?,
) {
    val keeper = remember(controller) { HighlightKeeper(controller) }
    val offered = entries.map { entry -> entry.label to entry.isEnabled }
    LaunchedEffect(key1 = subject, key2 = offered) {
        keeper.follow(subject = subject, entries = entries, start = start)
    }
}
