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

package com.davils.kiro.ui.components.menubar.fixture

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarState

private val wide: Dp = 400.dp

internal class BarStage(options: MenubarOptions = MenubarOptions()) {
    val state: MenubarState = MenubarState()

    val log: MutableList<String> = mutableListOf()

    var width: Dp by mutableStateOf(wide)

    var options: MenubarOptions by mutableStateOf(options)
}
