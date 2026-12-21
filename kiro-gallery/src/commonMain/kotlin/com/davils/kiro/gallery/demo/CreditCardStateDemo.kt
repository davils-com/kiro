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
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.creditcard.CreditCard
import com.davils.kiro.ui.components.creditcard.rememberCreditCardState
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun CreditCardStateDemo() {
    val side = rememberCreditCardState(isFlipped = true)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CreditCard(
            number = "•••• •••• •••• 0005",
            holder = "Grace Hopper",
            expiry = "11/27",
            securityCode = "•••",
            state = side,
        ) { Text("Northwind") }
        Button(onClick = side::flip, variant = ButtonVariant.Outline) {
            Text("Show the front".takeIf { side.isFlipped } ?: "Show the back")
        }
    }
}
