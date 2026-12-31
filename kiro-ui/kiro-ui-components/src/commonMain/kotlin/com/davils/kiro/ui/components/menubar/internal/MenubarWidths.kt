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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import com.davils.kiro.ui.components.menubar.MenubarStyle

private const val SIDES: Int = 2

@Composable
internal fun menubarWidthOf(menus: List<MenubarMenu>, style: MenubarStyle): Int {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val density = LocalDensity.current
    val labels = menus.map { menu -> menu.label }
    return remember(labels, style, density, measurer) {
        val texts = labels.sumOf { label ->
            val measured = measurer.measure(text = label, style = style.triggerTextStyle, maxLines = 1)
            measured.size.width
        }
        with(density) {
            val gaps = style.gap.roundToPx() * (labels.size - 1).coerceAtLeast(0)
            val paddings = style.triggerHorizontalPadding.roundToPx() * labels.size + style.padding.roundToPx()
            texts + gaps + paddings * SIDES
        }
    }
}
