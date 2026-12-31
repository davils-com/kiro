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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.menubar.Menubar
import com.davils.kiro.ui.components.menubar.MenubarCollapse
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarScope
import com.davils.kiro.ui.components.menubar.menubarKeys
import com.davils.kiro.ui.components.menubar.rememberMenubarState

@Composable
internal fun MenubarCollapseDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Bar(width = 320.dp)
        Bar(width = 120.dp)
    }
}

@Composable
private fun Bar(width: Dp) {
    val state = rememberMenubarState()
    Box(modifier = Modifier.width(width).menubarKeys(state)) {
        Menubar(state = state, options = MenubarOptions(collapse = MenubarCollapse.WhenNarrow)) { menus() }
    }
}

private fun MenubarScope.menus() {
    menu(label = "File") { item(label = "New window", onClick = {}) }
    menu(label = "Format") { item(label = "Bold", onClick = {}) }
    menu(label = "View") { item(label = "Reload", onClick = {}) }
}
