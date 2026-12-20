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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

/**
 * Names a control for a screen reader without showing a label, for a control whose surroundings say what it is to those
 * who see them, such as a slider next to a loudspeaker.
 *
 * Prefer a label that everyone can read: a [Field] or a [LabelledControl].
 *
 * @param name the name of the control.
 * @param control the control.
 * @since 1.0.0
 */
@Composable
public fun NamedControl(name: String, control: @Composable () -> Unit) {
    val bond = remember { FieldBond() }
    bond.label = name
    CompositionLocalProvider(LocalField provides FieldState(bond = bond), content = control)
}
