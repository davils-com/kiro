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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun AlertWideActionDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        MaintenanceAlert(width = 480.dp)
        MaintenanceAlert(width = 280.dp)
    }
}

@Composable
private fun MaintenanceAlert(width: Dp) {
    Alert(
        modifier = Modifier.width(width),
        action = {
            Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Show the schedule") }
        },
    ) {
        AlertTitle(text = "Maintenance on Sunday")
        AlertDescription(text = "The registry is read-only from 02:00 to 04:00.")
    }
}
