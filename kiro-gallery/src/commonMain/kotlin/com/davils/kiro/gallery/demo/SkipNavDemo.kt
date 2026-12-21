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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.skipnav.SkipNavLink
import com.davils.kiro.ui.components.skipnav.rememberSkipNavState
import com.davils.kiro.ui.components.skipnav.skipNavTarget
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SkipNavDemo() {
    val skip = rememberSkipNavState()
    Box {
        SkipNavLink(state = skip)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("Home", "Guides", "Reference", "Changelog").forEach { page ->
                    Button(onClick = {}, variant = ButtonVariant.Ghost) { Text(page) }
                }
            }
            Column(
                modifier = Modifier.skipNavTarget(skip),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Press Tab once to show the link, then Enter to skip the four pages of the menu.")
                Button(onClick = {}) { Text("Start reading") }
            }
        }
    }
}
