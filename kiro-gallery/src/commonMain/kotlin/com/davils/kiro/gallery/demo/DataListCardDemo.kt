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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.datalist.DataList
import com.davils.kiro.ui.data.datalist.dataListStyle

@Composable
internal fun DataListCardDemo() {
    val theme = Theme.current
    val lined = dataListStyle().copy(divider = Border(width = theme.borders.thin, color = theme.colors.stroke.default))
    Card(modifier = Modifier.width(420.dp)) {
        CardHeader {
            CardTitle(text = "Deployment 4f2a91c")
            CardDescription(text = "Released to production by the pipeline.")
        }
        CardContent {
            DataList(style = lined) {
                item(label = "Status") { Badge(variant = BadgeVariant.Secondary) { Text("Healthy") } }
                item(label = "Environment", value = "production-eu-central")
                item(label = "Duration", value = "2 min 41 s")
                item(label = "Rollback") { Kbd { Text("R") } }
            }
        }
    }
}
