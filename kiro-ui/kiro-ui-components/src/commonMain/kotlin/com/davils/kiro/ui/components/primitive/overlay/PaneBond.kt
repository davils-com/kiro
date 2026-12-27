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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kiro.ui.components.primitive.slot.Held
import com.davils.kiro.ui.components.primitive.slot.Slot

internal val LocalPane = staticCompositionLocalOf<PaneBond?> { null }

@Stable
internal class PaneBond {
    val titles: Slot<String> = Slot()
    val descriptions: Slot<String> = Slot()

    val title: String? get() = titles.current

    val description: String? get() = descriptions.current

    override fun toString(): String = "PaneBond(isTitled=${titles.isTaken})"
}

@Composable
internal fun PaneTitle(text: String) {
    Held(slot = LocalPane.current?.titles, value = text)
}

@Composable
internal fun PaneDescription(text: String) {
    Held(slot = LocalPane.current?.descriptions, value = text)
}
