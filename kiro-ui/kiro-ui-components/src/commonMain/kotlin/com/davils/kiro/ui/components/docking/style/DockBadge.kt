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
package com.davils.kiro.ui.components.docking.style

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText

@Composable
internal fun DockBadge(text: String, style: DockBadgeStyle, modifier: Modifier = Modifier) {
    val least = style.height.scaledWithText()
    val face = Modifier
        .heightIn(min = least)
        .widthIn(min = least)
        .background(color = style.container, shape = style.shape)
        .padding(horizontal = style.horizontalPadding)
    Box(modifier = modifier.then(face), contentAlignment = Alignment.Center) {
        Text(text = text, color = style.content, style = style.textStyle, maxLines = 1)
    }
}
