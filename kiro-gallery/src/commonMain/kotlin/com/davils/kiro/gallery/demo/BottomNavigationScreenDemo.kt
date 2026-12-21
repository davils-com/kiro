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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.bottomnavigation.BottomNavigation
import com.davils.kiro.ui.components.label.Label
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ArrowLeftRight
import com.davils.kiro.ui.icons.lucide.ChartPie
import com.davils.kiro.ui.icons.lucide.CreditCard
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Wallet

private val screens: Map<String, String> = mapOf(
    "Accounts" to "Checking 4,210.56 EUR, savings 18,400.00 EUR",
    "Transfers" to "Two standing orders run on the first of the month",
    "Cards" to "Debit card ending in 4821, active",
    "Budget" to "62 percent of the December budget is spent",
)

private val icons: List<IconGraphic> = listOf(Lucide.Wallet, Lucide.ArrowLeftRight, Lucide.CreditCard, Lucide.ChartPie)

@Composable
internal fun BottomNavigationScreenDemo() {
    var screen by remember { mutableStateOf(screens.keys.first()) }
    val frame = Modifier
        .widthIn(min = 360.dp)
        .surface(
            shape = RoundedCornerShape(12.dp),
            color = theme.colors.surface.canvas,
            border = Border(width = 1.dp, color = theme.colors.stroke.default),
        )
    Column(modifier = frame) {
        Column(
            modifier = Modifier.heightIn(min = 200.dp).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Label(text = screen)
            Text(screens.getValue(screen), color = theme.colors.content.subtle)
        }
        BottomNavigation(
            selected = screen,
            onSelectedChange = { chosen -> screen = chosen },
            modifier = Modifier.fillMaxWidth(),
        ) {
            screens.keys.zip(icons).forEach { (name, icon) ->
                item(value = name, label = name) { Icon(icon = icon, contentDescription = null) }
            }
        }
    }
}
