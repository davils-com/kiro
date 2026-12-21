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

package com.davils.kiro.ui.code.primitive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.color.StatusColor

@Composable
internal fun ToneBadge(text: String, tone: StatusColor, style: BadgeStyle, modifier: Modifier = Modifier) {
    val toned = remember(style, tone) { style.toned(tone) }
    Badge(modifier = modifier, style = toned) { Text(text = text) }
}
