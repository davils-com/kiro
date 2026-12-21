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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.guides.GuideGutter
import com.davils.kiro.ui.components.guides.GuideMark
import com.davils.kiro.ui.components.guides.Guides
import com.davils.kiro.ui.components.guides.guidesStyle
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun GuidesRowsDemo() {
    val grid = guidesStyle().copy(
        columns = 4,
        rows = 3,
        columnGap = 24.dp,
        rowGap = 24.dp,
        gutter = GuideGutter.Dotted,
        gutterSpacing = 8.dp,
        gutterStroke = 2.dp,
        mark = GuideMark.Square,
        markSize = 8.dp,
    )
    Guides(style = grid) {
        Box(modifier = Modifier.size(width = 420.dp, height = 240.dp), contentAlignment = Alignment.Center) {
            Text("Four columns and three rows")
        }
    }
}
