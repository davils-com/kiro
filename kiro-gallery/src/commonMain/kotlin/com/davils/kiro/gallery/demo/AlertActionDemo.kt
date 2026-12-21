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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.TriangleExclamationPoint
import com.davils.kiro.ui.icons.lucide.X

@Composable
internal fun AlertActionDemo() {
    var isDismissed by remember { mutableStateOf(false) }
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Alert(variant = AlertVariant.Warning, icon = Lucide.TriangleExclamationPoint) {
            AlertTitle(text = "Certificate expires soon.")
            AlertDescription(text = "The TLS certificate of core-01 expires in 12 days.")
            Button(
                onClick = {},
                modifier = Modifier.padding(top = 8.dp),
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
            ) { Text("Renew now") }
        }
        if (!isDismissed) {
            Alert(icon = Lucide.Info, action = { DismissButton(onClick = { isDismissed = true }) }) {
                AlertTitle(text = "A new version is available.")
                AlertDescription(text = "Restart the application to install version 1.4.")
            }
        }
        if (isDismissed) {
            Button(onClick = { isDismissed = false }, variant = ButtonVariant.Outline) { Text("Show the alert again") }
        }
    }
}

@Composable
private fun DismissButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = "Dismiss" },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
    ) { Icon(icon = Lucide.X, placement = IconPlacement.Inline) }
}
