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

package com.davils.kiro.application.addon.navigation.shell.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.application.addon.navigation.shell.ShellStyle
import com.davils.kiro.ui.core.focus.focusRegion

@Composable
internal fun Toolbar(style: ShellStyle, content: @Composable RowScope.() -> Unit) {
    val divider = style.divider
    val line = Modifier.drawBehind {
        val width = divider.width.toPx()
        val y = size.height - width / 2
        drawLine(color = divider.color, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = width)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .focusRegion()
            .then(line)
            .padding(style.toolbarPadding),
        horizontalArrangement = Arrangement.spacedBy(style.toolbarGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
