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
package com.davils.kiro.ui.components.docking.panel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.docking.DockScene

@Composable
internal fun ViewActions(view: String, scene: DockScene) {
    val item = scene.item(view)
    val style = scene.style.panels
    item.actions?.let { actions ->
        Row(
            modifier = Modifier.panelHead(style).padding(horizontal = style.headerPadding),
            horizontalArrangement = Arrangement.spacedBy(space = style.headerGap, alignment = Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) { actions() }
    }
}
