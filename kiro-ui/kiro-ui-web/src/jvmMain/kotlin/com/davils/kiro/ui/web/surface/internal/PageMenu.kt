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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewMenu
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.menu.MenuScope
import kotlin.math.roundToInt

@Composable
internal fun PageMenu(menu: ViewMenu?, onChoose: (Int?) -> Unit, onClosed: () -> Unit) {
    var last by remember { mutableStateOf<ViewMenu?>(null) }
    LaunchedEffect(menu) {
        val isClosed = menu == null && last != null
        last = menu ?: last
        if (isClosed) onClosed()
    }
    val shown = menu ?: last ?: return
    DropdownMenu(
        expanded = menu != null,
        onExpandedChange = { isOpen -> if (!isOpen) onChoose(null) },
        trigger = { Spacer(Modifier.covering(shown.bounds)) },
        modifier = Modifier.offset { startOf(shown.bounds) },
    ) {
        offer(menu = shown, onChoose = onChoose)
    }
}

private fun MenuScope.offer(menu: ViewMenu, onChoose: (Int) -> Unit) {
    val selected = menu.options.indexOfFirst { option -> option.isSelected && !option.isTitle }
    menu.options.forEachIndexed { index, option ->
        if (option.isTitle) return@forEachIndexed label(option.label)
        radio(
            label = option.label,
            value = index,
            selected = selected,
            onSelect = onChoose,
            enabled = option.isEnabled,
        )
    }
}

@Composable
private fun Modifier.covering(bounds: ViewBounds): Modifier = with(LocalDensity.current) {
    size(width = bounds.width.toFloat().toDp(), height = bounds.height.toFloat().toDp())
}

private fun startOf(bounds: ViewBounds): IntOffset {
    val left = bounds.left.roundToInt()
    return IntOffset(x = left, y = bounds.top.roundToInt())
}
