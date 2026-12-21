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
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun AlertMinimalDemo() {
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Alert(variant = AlertVariant.Success, icon = Lucide.CircleCheck) {
            AlertTitle(text = "Your changes have been saved.")
        }
        Alert { AlertDescription(text = "This workspace is read-only while the migration runs.") }
        Alert(variant = AlertVariant.Destructive) {
            AlertTitle(text = "The deployment failed.")
            AlertDescription(text = "Two of 24 switches rejected the configuration.")
        }
    }
}
