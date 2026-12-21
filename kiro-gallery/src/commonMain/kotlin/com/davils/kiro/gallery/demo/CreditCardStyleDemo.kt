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

import androidx.compose.runtime.Composable
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.creditcard.CreditCard
import com.davils.kiro.ui.components.creditcard.creditCardStyle
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun CreditCardStyleDemo() {
    val accent = theme.colors.accent
    val branded = creditCardStyle().copy(
        container = accent.solid,
        border = creditCardStyle().border.copy(color = accent.solid),
        contentColor = accent.onSolid,
        labelColor = accent.onSolid,
        chipColor = accent.soft,
        chipBorder = creditCardStyle().chipBorder.copy(color = accent.onSolid),
        stripeColor = accent.pressed,
    )
    CreditCard(
        number = "•••• •••• •••• 1881",
        holder = "Katherine Johnson",
        expiry = "03/30",
        securityCode = "•••",
        style = branded,
    ) { Text("Kiro Pay") }
}
