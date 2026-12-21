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
import com.davils.kiro.ui.ai.plan.Plan
import com.davils.kiro.ui.ai.plan.PlanOutline
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun PlanDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    var isApproved by remember { mutableStateOf(false) }
    Plan(
        plan = PlanOutline(
            title = "Add dark mode to the settings page",
            description = "Four steps, about two hours",
            steps = listOf(
                "Read the colour tokens from the theme instead of fixed values",
                "Add a switch for the appearance to the settings",
                "Store the choice in the user profile",
                "Check the contrast of every text in both modes",
            ),
        ),
        expanded = isExpanded,
        onExpandedChange = { open -> isExpanded = open },
        modifier = Modifier.width(460.dp),
        footer = {
            Button(onClick = { isApproved = false }, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                Text("Revise")
            }
            Button(onClick = { isApproved = true }, size = ButtonSize.Sm) {
                Text("Approved".takeIf { isApproved } ?: "Build it")
            }
        },
    )
}
