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

package com.davils.kiro.gallery.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.text.Text
import kotlin.math.roundToInt

@Composable
internal fun DemoPage(demo: GalleryDemo, onPlaced: (index: Int, offset: Int) -> Unit = { _, _ -> }) {
    val typography = theme.typography
    val title = TextStyle(
        fontFamily = typography.families.heading,
        fontSize = typography.scale.xl3.fontSize,
        fontWeight = FontWeight.SemiBold,
    )
    val isTitled = demo.sections.size > 1
    Column(modifier = Modifier.widthIn(max = 960.dp), verticalArrangement = Arrangement.spacedBy(32.dp)) {
        Text(text = demo.name, modifier = Modifier.semantics { heading() }, style = title)
        demo.sections.forEachIndexed { index, section ->
            key(section) {
                val placed = Modifier.onGloballyPositioned { coordinates ->
                    val position = coordinates.positionInParent()
                    onPlaced(index, position.y.roundToInt())
                }
                DemoSectionView(section = section, isTitled = isTitled, modifier = placed)
            }
        }
    }
}

@Composable
private fun DemoSectionView(section: DemoSection, isTitled: Boolean, modifier: Modifier) {
    val typography = theme.typography
    val heading = TextStyle(
        fontFamily = typography.families.heading,
        fontSize = typography.scale.lg.fontSize,
        fontWeight = FontWeight.SemiBold,
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isTitled) {
            Text(text = section.title, modifier = Modifier.semantics { heading() }, style = heading)
        }
        DemoCard(section = section)
    }
}
