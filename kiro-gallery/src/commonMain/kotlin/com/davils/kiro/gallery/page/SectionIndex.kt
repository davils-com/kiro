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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun SectionIndex(
    sections: List<DemoSection>,
    active: Int,
    onOpen: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = theme.typography
    val label = TextStyle(fontSize = typography.scale.xs.fontSize, fontWeight = FontWeight.Medium)
    Column(
        modifier = modifier.width(224.dp).padding(top = 48.dp, end = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = GalleryTexts.page.contents.text(),
            modifier = Modifier.padding(start = 10.dp, bottom = 8.dp).semantics { heading() },
            color = theme.colors.content.subtle,
            style = label,
        )
        sections.forEachIndexed { index, section ->
            val variant = ButtonVariant.Secondary.takeIf { index == active } ?: ButtonVariant.Ghost
            Button(
                onClick = { onOpen(index) },
                modifier = Modifier.fillMaxWidth(),
                variant = variant,
                size = ButtonSize.Sm,
            ) {
                Text(text = section.title, modifier = Modifier.weight(1f))
            }
        }
    }
}

internal fun activeSectionOf(scroll: Int, offsets: Map<Int, Int>): Int {
    val reached = offsets.filterValues { offset -> offset <= scroll + 1 }
    return reached.keys.maxOrNull() ?: 0
}
