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

package com.davils.kiro.ui.components.field

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.primitive.slot.Slot

@Stable
internal class FieldBond {
    var given: String? by mutableStateOf(null)
    val labels: Slot<String> = Slot()
    val titles: Slot<String> = Slot()
    val descriptions: Slot<String> = Slot()
    val problems: Slot<List<String>> = Slot()
    val controls: Slot<() -> Unit> = Slot()

    val name: String? get() = labels.current ?: given ?: titles.current

    val errors: List<String> get() = problems.all.flatten().distinct()

    override fun toString(): String = "FieldBond(isBound=${controls.isTaken})"
}
